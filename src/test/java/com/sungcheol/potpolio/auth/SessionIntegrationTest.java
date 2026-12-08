package com.sungcheol.potpolio.auth;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test") @SpringBootTest @Transactional
class SessionIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired AuthProperties authProperties;
    @Autowired SessionProperties sessionProperties;
    @MockitoBean(name = "googleTokenDecoder") JwtDecoder googleDecoder;
    MockMvc mvc;
    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        when(googleDecoder.decode("google-token")).thenReturn(Jwt.withTokenValue("google").header("alg", "RS256")
                .subject("google-session-user").claim("email", "test@example.com").claim("name", "Tester").build());
    }
    MockHttpServletRequestBuilder sessionPost(String path) {
        return post(path).header("Origin", "http://localhost:5173").header("X-Session-Request", "true");
    }
    MvcResult login() throws Exception {
        return mvc.perform(sessionPost("/api/auth/google").contentType(MediaType.APPLICATION_JSON)
                .content("{\"credential\":\"google-token\"}")).andExpect(status().isOk()).andReturn();
    }
    Cookie sessionCookie(MvcResult result) { return result.getResponse().getCookie(LoginSessions.COOKIE); }
    String access(MvcResult result) throws Exception { return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken"); }

    @Test void loginStoresOnlyHashAndRefreshRestoresIdentityWithSlidingExpiry() throws Exception {
        var login = login(); var cookie = sessionCookie(login);
        assertNotNull(cookie); assertTrue(cookie.isHttpOnly()); assertFalse(cookie.getSecure());
        assertEquals("/api/auth", cookie.getPath()); assertEquals("Lax", cookie.getAttribute("SameSite"));
        assertTrue(cookie.getMaxAge() > 1700 && cookie.getMaxAge() <= 1800);
        assertFalse(login.getResponse().getContentAsString().contains(cookie.getValue()));
        var stored = jdbc.queryForMap("SELECT * FROM portfolio.login_sessions WHERE subject = 'google-session-user'");
        assertEquals(64, stored.get("token_hash").toString().length());
        assertNotEquals(cookie.getValue(), stored.get("token_hash"));
        jdbc.update("UPDATE portfolio.login_sessions SET idle_expires_at = ? WHERE subject = 'google-session-user'",
                Timestamp.from(Instant.now().plusSeconds(60)));
        var renewed = mvc.perform(sessionPost("/api/auth/refresh").cookie(cookie))
                .andExpect(status().isOk()).andExpect(jsonPath("$.user.name").value("Tester"))
                .andExpect(jsonPath("$.idleTimeoutSeconds").value(1800)).andExpect(header().string("Cache-Control", "no-store")).andReturn();
        Instant expiry = Instant.parse(JsonPath.read(renewed.getResponse().getContentAsString(), "$.sessionExpiresAt"));
        assertTrue(expiry.isAfter(Instant.now().plusSeconds(1700)));
        assertEquals(JsonPath.<String>read(login.getResponse().getContentAsString(), "$.sessionAbsoluteExpiresAt"),
                JsonPath.<String>read(renewed.getResponse().getContentAsString(), "$.sessionAbsoluteExpiresAt"));
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access(renewed))).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").cookie(cookie)).andExpect(status().isUnauthorized());
    }

    @Test void nanosecondClockPreservesExpiryExactlyAcrossDatabaseRoundTrips() {
        // Linux can supply nanoseconds, while PostgreSQL and H2 store microseconds.
        // Use both rounding directions so this also reproduces reliably on macOS.
        for (String value : List.of("2026-12-08T10:42:10.160223829Z", "2026-12-08T10:42:10.160223123Z")) {
            Instant now = Instant.parse(value);
            var sessions = new LoginSessions(jdbc, sessionProperties, authProperties, Clock.fixed(now, ZoneOffset.UTC));
            var issued = sessions.create(new AuthController.User("precision-user", "test@example.com", "Test", "VISITOR"), null);
            var stored = jdbc.queryForMap("SELECT idle_expires_at, absolute_expires_at FROM portfolio.login_sessions WHERE id = ?", issued.state().id());
            assertEquals(issued.state().idleExpiresAt(), ((java.time.OffsetDateTime) stored.get("idle_expires_at")).toInstant());
            assertEquals(issued.state().absoluteExpiresAt(), ((java.time.OffsetDateTime) stored.get("absolute_expires_at")).toInstant());

            var later = new LoginSessions(jdbc, sessionProperties, authProperties, Clock.fixed(now.plusSeconds(60), ZoneOffset.UTC));
            var renewed = later.renew(issued.token()).orElseThrow();
            assertEquals(issued.state().absoluteExpiresAt(), renewed.absoluteExpiresAt());
            var persisted = jdbc.queryForObject("SELECT idle_expires_at FROM portfolio.login_sessions WHERE id = ?", java.time.OffsetDateTime.class, renewed.id());
            assertEquals(renewed.idleExpiresAt(), persisted.toInstant());
            assertTrue(renewed.idleExpiresAt().isAfter(issued.state().idleExpiresAt()));
        }
    }

    @Test void logoutRevokesCookieAndAlreadyIssuedAccessTokens() throws Exception {
        var login = login(); var cookie = sessionCookie(login);
        mvc.perform(sessionPost("/api/auth/logout").cookie(cookie)).andExpect(status().isOk())
                .andExpect(cookie().maxAge(LoginSessions.COOKIE, 0));
        mvc.perform(sessionPost("/api/auth/refresh").cookie(cookie)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access(login))).andExpect(status().isUnauthorized());
        mvc.perform(sessionPost("/api/auth/logout")).andExpect(status().isOk());
    }

    @Test void expiredIdleOrAbsoluteSessionCannotBeRenewedOrUsed() throws Exception {
        for (String column : List.of("idle_expires_at", "absolute_expires_at")) {
            var login = login(); var cookie = sessionCookie(login);
            jdbc.update("UPDATE portfolio.login_sessions SET " + column + " = ? WHERE subject = 'google-session-user'",
                    Timestamp.from(Instant.now().minusSeconds(1)));
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + access(login))).andExpect(status().isUnauthorized());
            mvc.perform(sessionPost("/api/auth/refresh").cookie(cookie)).andExpect(status().isUnauthorized())
                    .andExpect(cookie().maxAge(LoginSessions.COOKIE, 0));
        }
    }

    @Test void renewalNeverExtendsBeyondAbsoluteExpiry() throws Exception {
        var cookie = sessionCookie(login()); Instant absolute = Instant.now().plusSeconds(60);
        jdbc.update("UPDATE portfolio.login_sessions SET absolute_expires_at = ? WHERE subject = 'google-session-user'", Timestamp.from(absolute));
        var result = mvc.perform(sessionPost("/api/auth/refresh").cookie(cookie)).andExpect(status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        assertEquals(JsonPath.<String>read(body, "$.sessionAbsoluteExpiresAt"), JsonPath.<String>read(body, "$.sessionExpiresAt"));
        assertEquals(JsonPath.<String>read(body, "$.sessionAbsoluteExpiresAt"), JsonPath.<String>read(body, "$.expiresAt"));
    }

    @Test void missingForgedCookiesAndCrossSiteRequestsAreRejected() throws Exception {
        mvc.perform(sessionPost("/api/auth/refresh")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SESSION_COOKIE_MISSING"))
                .andExpect(header().doesNotExist("Set-Cookie"));
        mvc.perform(sessionPost("/api/auth/refresh").cookie(new Cookie(LoginSessions.COOKIE, "x".repeat(43)))).andExpect(status().isUnauthorized());
        for (String path : List.of("/api/auth/google", "/api/auth/refresh", "/api/auth/logout")) {
            mvc.perform(post(path).header("Origin", "https://evil.example").header("X-Session-Request", "true")).andExpect(status().isForbidden());
            mvc.perform(post(path).header("X-Session-Request", "true")).andExpect(status().isForbidden());
            mvc.perform(post(path).header("Origin", "http://localhost:5173")).andExpect(status().isForbidden());
        }
    }

    @Test void productionCookiesAreSecureHostOnlyAndCrossSiteModeRequiresSecure() {
        var auth = new AuthProperties("test.apps.googleusercontent.com", "unused", "test", Duration.ofMinutes(15), List.of("https://portfolio.example"));
        var properties = new SessionProperties(Duration.ofMinutes(30), Duration.ofHours(12), "None", null);
        String cookie = new LoginSessions(jdbc, properties, auth).cookie("test", Instant.now().plusSeconds(1800));
        assertTrue(cookie.contains("Secure")); assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("SameSite=None")); assertFalse(cookie.contains("Domain="));
        assertTrue(cookie.contains("Partitioned"));
        assertThrows(IllegalArgumentException.class, () -> new LoginSessions(jdbc,
                new SessionProperties(Duration.ofMinutes(30), Duration.ofHours(12), "None", false), auth));
    }

    @Test void defaultCookiePolicySupportsSeparateProductionSitesAndLocalHttp() {
        var properties = new SessionProperties(Duration.ofMinutes(30), Duration.ofHours(12), "Auto", null);
        var production = new AuthProperties("test.apps.googleusercontent.com", "unused", "test", Duration.ofMinutes(15), List.of("https://sungcheol.com"));
        var productionSessions = new LoginSessions(jdbc, properties, production);
        for (String cookie : List.of(productionSessions.cookie("test", Instant.now().plusSeconds(1800)), productionSessions.clearCookie())) {
            assertTrue(cookie.contains("SameSite=None")); assertTrue(cookie.contains("Secure"));
            assertTrue(cookie.contains("HttpOnly")); assertTrue(cookie.contains("Partitioned"));
            assertFalse(cookie.contains("Domain="));
        }
        var local = new AuthProperties("test.apps.googleusercontent.com", "unused", "test", Duration.ofMinutes(15), List.of("http://localhost:5173"));
        String localCookie = new LoginSessions(jdbc, properties, local).cookie("test", Instant.now().plusSeconds(1800));
        assertTrue(localCookie.contains("SameSite=Lax")); assertFalse(localCookie.contains("Secure"));
        assertFalse(localCookie.contains("Partitioned"));
    }

    @Test void allowsCredentialedSessionPreflightOnlyFromConfiguredOrigin() throws Exception {
        mvc.perform(options("/api/auth/refresh").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "X-Session-Request"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(header().string("Access-Control-Allow-Headers", "X-Session-Request"));
    }
}
