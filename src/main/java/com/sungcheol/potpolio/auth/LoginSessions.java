package com.sungcheol.potpolio.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginSessions {
    public static final String COOKIE = "potpolio_session";
    private final JdbcTemplate jdbc;
    private final SessionProperties properties;
    private final boolean secure;
    private final String sameSite;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    @Autowired
    public LoginSessions(JdbcTemplate jdbc, SessionProperties properties, AuthProperties auth) {
        this(jdbc, properties, auth, Clock.systemUTC());
    }

    LoginSessions(JdbcTemplate jdbc, SessionProperties properties, AuthProperties auth, Clock clock) {
        this.jdbc = jdbc;
        this.properties = properties;
        this.clock = clock;
        boolean localOnly = auth.allowedOrigins().stream().allMatch(origin ->
                origin.startsWith("http://localhost:") || origin.startsWith("http://127.0.0.1:"));
        this.secure = properties.secure() == null ? !localOnly : properties.secure();
        // GitHub Pages/custom frontend domains and Railway are different sites.
        // Local HTTP still requires Lax; production uses a secure partitioned cookie.
        this.sameSite = properties.sameSite().equals("Auto") ? (secure ? "None" : "Lax") : properties.sameSite();
        if ((!localOnly || properties.sameSite().equals("None")) && !secure) {
            throw new IllegalArgumentException("Production and SameSite=None session cookies require Secure");
        }
    }

    @Transactional
    public Issued create(AuthController.User user, String previousToken) {
        revoke(previousToken);
        Instant now = clock.instant();
        jdbc.update("DELETE FROM portfolio.login_sessions WHERE idle_expires_at <= ? OR absolute_expires_at <= ?",
                Timestamp.from(now), Timestamp.from(now));
        byte[] bytes = new byte[32]; random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        // Match TIMESTAMP's microsecond precision before both persistence and the API response.
        var state = new State(UUID.randomUUID(), user.id(), user.email(), user.name(),
                now.plus(properties.idleTimeout()).truncatedTo(ChronoUnit.MICROS),
                now.plus(properties.absoluteTimeout()).truncatedTo(ChronoUnit.MICROS));
        jdbc.update("INSERT INTO portfolio.login_sessions(id, token_hash, subject, email, display_name, idle_expires_at, absolute_expires_at) VALUES(?,?,?,?,?,?,?)",
                state.id(), hash(token), state.subject(), state.email(), state.name(),
                Timestamp.from(state.idleExpiresAt()), Timestamp.from(state.absoluteExpiresAt()));
        return new Issued(token, state);
    }

    @Transactional
    public Optional<State> renew(String token) {
        if (!validToken(token)) return Optional.empty();
        var rows = jdbc.query("SELECT * FROM portfolio.login_sessions WHERE token_hash = ? FOR UPDATE",
                (rs, row) -> new State(rs.getObject("id", UUID.class), rs.getString("subject"),
                        rs.getString("email"), rs.getString("display_name"),
                        rs.getTimestamp("idle_expires_at").toInstant(), rs.getTimestamp("absolute_expires_at").toInstant()), hash(token));
        if (rows.isEmpty()) return Optional.empty();
        State old = rows.getFirst();
        Instant now = clock.instant();
        if (!old.idleExpiresAt().isAfter(now) || !old.absoluteExpiresAt().isAfter(now)) {
            revoke(token); return Optional.empty();
        }
        Instant idle = now.plus(properties.idleTimeout()).truncatedTo(ChronoUnit.MICROS);
        if (idle.isAfter(old.absoluteExpiresAt())) idle = old.absoluteExpiresAt();
        jdbc.update("UPDATE portfolio.login_sessions SET idle_expires_at = ? WHERE id = ?", Timestamp.from(idle), old.id());
        return Optional.of(new State(old.id(), old.subject(), old.email(), old.name(), idle, old.absoluteExpiresAt()));
    }

    public boolean active(String id, String subject) {
        if (id == null || subject == null) return false;
        UUID uuid;
        try { uuid = UUID.fromString(id); } catch (IllegalArgumentException invalid) { return false; }
        Instant now = clock.instant();
        return !jdbc.queryForList("SELECT id FROM portfolio.login_sessions WHERE id = ? AND subject = ? AND idle_expires_at > ? AND absolute_expires_at > ?",
                uuid, subject, Timestamp.from(now), Timestamp.from(now)).isEmpty();
    }

    public void revoke(String token) {
        if (validToken(token)) jdbc.update("DELETE FROM portfolio.login_sessions WHERE token_hash = ?", hash(token));
    }

    public String cookie(String token, Instant expiry) {
        return ResponseCookie.from(COOKIE, token).httpOnly(true).secure(secure).sameSite(sameSite)
                .partitioned(sameSite.equals("None"))
                .path("/api/auth").maxAge(Duration.ofSeconds(Math.max(0, Duration.between(clock.instant(), expiry).toSeconds()))).build().toString();
    }

    public String clearCookie() { return cookie("", Instant.EPOCH); }
    public long idleTimeoutSeconds() { return properties.idleTimeout().toSeconds(); }
    private boolean validToken(String token) { return token != null && token.matches("[A-Za-z0-9_-]{43}"); }
    private String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
    public record State(UUID id, String subject, String email, String name, Instant idleExpiresAt, Instant absoluteExpiresAt) {}
    public record Issued(String token, State state) {
        @Override public String toString() { return "Issued[token=REDACTED]"; }
    }
}
