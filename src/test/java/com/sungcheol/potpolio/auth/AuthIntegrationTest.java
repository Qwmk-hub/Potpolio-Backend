package com.sungcheol.potpolio.auth;

import java.time.Instant;
import java.util.List;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.test.context.ActiveProfiles("test")
@SpringBootTest(properties = {
    "springdoc.api-docs.enabled=true",
    "springdoc.swagger-ui.enabled=true",
    "app.auth.google-client-id=test.apps.googleusercontent.com",
    "app.auth.jwt-secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
    "app.auth.issuer=potpolio-test",
    "app.auth.access-token-ttl=15m",
    "app.auth.allowed-origins=http://localhost:5173"
})
class AuthIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired JwtEncoder encoder;
    @MockitoBean(name = "googleTokenDecoder") JwtDecoder googleDecoder;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test void exchangesGoogleCredentialAndAuthenticatesWithOwnJwt() throws Exception {
        when(googleDecoder.decode("valid-google-token")).thenReturn(Jwt.withTokenValue("google")
                .header("alg", "RS256").subject("google-user-123")
                .claim("email", "tester@example.com").claim("name", "Tester").build());
        var response = mvc.perform(post("/api/auth/google").header("Origin", "http://localhost:5173").header("X-Session-Request", "true").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"valid-google-token\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.id").value("google-user-123"))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(cookie().doesNotExist("JSESSIONID")).andReturn();
        String token = JsonPath.read(response.getResponse().getContentAsString(), "$.accessToken");
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("tester@example.com"))
                .andExpect(jsonPath("$.name").value("Tester"));
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test void rejectsMissingMalformedAndGoogleBearerTokens() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").param("access_token", signedToken("potpolio-test", "potpolio-api", Instant.now().plusSeconds(60))))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/private")).andExpect(status().isUnauthorized());
    }

    @Test void rejectsExpiredWrongIssuerAndWrongAudienceTokens() throws Exception {
        for (String token : List.of(
                signedToken("potpolio-test", "potpolio-api", Instant.now().minusSeconds(120)),
                signedToken("wrong-issuer", "potpolio-api", Instant.now().plusSeconds(60)),
                signedToken("potpolio-test", "wrong-audience", Instant.now().plusSeconds(60)))) {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test void rejectsInvalidGoogleTokenWithoutLeakingDetails() throws Exception {
        when(googleDecoder.decode("bad-token")).thenThrow(new BadJwtException("private verification details"));
        mvc.perform(post("/api/auth/google").header("Origin", "http://localhost:5173").header("X-Session-Request", "true").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"credential\":\"bad-token\"}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_GOOGLE_TOKEN"))
                .andExpect(jsonPath("$.message").value("Google authentication failed"));
    }

    @Test void rejectsMissingBlankOversizedAndMalformedCredential() throws Exception {
        for (String body : List.of("{}", "{\"credential\":\" \"}", "{", "{\"credential\":\"" + "x".repeat(8193) + "\"}")) {
            mvc.perform(post("/api/auth/google").header("Origin", "http://localhost:5173").header("X-Session-Request", "true").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(googleDecoder);
    }

    @Test void allowsOnlyConfiguredCorsOrigin() throws Exception {
        mvc.perform(options("/api/auth/google").header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        mvc.perform(options("/api/auth/google").header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
        mvc.perform(options("/api/auth/me").header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET").header("Access-Control-Request-Headers", "authorization"))
                .andExpect(status().isOk());
    }

    @Test void healthIsPublic() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void swaggerDocumentsArePublicAndDescribeBearerAuthentication() throws Exception {
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/swagger-ui/index.html"));
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.url").value("/v3/api-docs"));
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/me'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/me'].get.parameters").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/google'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/health'].get.security").doesNotExist());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    private String signedToken(String issuer, String audience, Instant expiry) {
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().issuer(issuer).subject("user").audience(List.of(audience))
                        .issuedAt(Instant.now().minusSeconds(600)).expiresAt(expiry)
                        .claim("token_use", "access").build())).getTokenValue();
    }
}
