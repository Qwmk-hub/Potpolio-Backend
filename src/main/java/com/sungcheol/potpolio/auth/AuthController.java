package com.sungcheol.potpolio.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final JwtDecoder googleDecoder;
    private final JwtEncoder encoder;
    private final AuthProperties properties;
    private final AdminPolicy adminPolicy;
    private final LoginSessions sessions;

    public AuthController(@Qualifier("googleTokenDecoder") JwtDecoder googleDecoder,
                          JwtEncoder encoder, AuthProperties properties, AdminPolicy adminPolicy, LoginSessions sessions) {
        this.googleDecoder = googleDecoder;
        this.encoder = encoder;
        this.properties = properties;
        this.adminPolicy = adminPolicy;
        this.sessions = sessions;
    }

    @Operation(summary = "Google 로그인", description = "Google Identity Services의 credential(ID 토큰)을 검증하고 자체 accessToken을 발급합니다.")
    @PostMapping("/auth/google")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody GoogleLoginRequest request,
            @CookieValue(name = LoginSessions.COOKIE, required = false) String previousToken) {
        Jwt google = googleDecoder.decode(request.credential());
        String email = google.getClaimAsString("email");
        String name = google.getClaimAsString("name");
        User user = new User(google.getSubject(), email, name == null || name.isBlank() ? email : name, adminPolicy.role(google.getSubject()));
        var issued = sessions.create(user, previousToken);
        return sessionResponse(issued.state(), issued.token());
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = LoginSessions.COOKIE, required = false) String token) {
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).cacheControl(CacheControl.noStore())
                    .body(Map.of("code", "SESSION_COOKIE_MISSING", "message", "Session cookie was not received"));
        }
        var state = sessions.renew(token);
        if (state.isEmpty()) return ResponseEntity.status(401).cacheControl(CacheControl.noStore())
                .header("Set-Cookie", sessions.clearCookie()).body(Map.of("code", "SESSION_EXPIRED", "message", "Session expired"));
        return sessionResponse(state.get(), token);
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Map<String, Boolean>> logout(@CookieValue(name = LoginSessions.COOKIE, required = false) String token) {
        sessions.revoke(token);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("Set-Cookie", sessions.clearCookie())
                .body(Map.of("loggedOut", true));
    }

    private ResponseEntity<LoginResponse> sessionResponse(LoginSessions.State state, String token) {
        User user = new User(state.subject(), state.email(), state.name(), adminPolicy.role(state.subject()));
        Instant now = Instant.now();
        Instant expires = now.plus(properties.accessTokenTtl());
        if (expires.isAfter(state.idleExpiresAt())) expires = state.idleExpiresAt();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(properties.issuer()).subject(user.id())
                .audience(List.of(TokenConfiguration.AUDIENCE)).issuedAt(now).notBefore(now).expiresAt(expires)
                .id(UUID.randomUUID().toString()).claim("token_use", "access").claim("sid", state.id().toString())
                .claim("email", user.email()).claim("name", user.name()).build();
        String accessToken = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).type("JWT").build(), claims)).getTokenValue();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("Set-Cookie", sessions.cookie(token, state.idleExpiresAt()))
                .body(new LoginResponse(accessToken, "Bearer", expires, user, state.idleExpiresAt(), state.absoluteExpiresAt(), sessions.idleTimeoutSeconds()));
    }

    @Operation(summary = "현재 로그인 사용자 조회", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/auth/me")
    public ResponseEntity<User> me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
                new User(jwt.getSubject(), jwt.getClaimAsString("email"), jwt.getClaimAsString("name"), adminPolicy.role(jwt.getSubject())));
    }

    @Operation(summary = "서버 상태 확인")
    @GetMapping("/health")
    public Map<String, String> health() { return Map.of("status", "UP"); }

    public record GoogleLoginRequest(@NotBlank @Size(max = 8192) String credential) {
        @Override public String toString() { return "GoogleLoginRequest[credential=REDACTED]"; }
    }
    public record User(String id, String email, String name, String role) {}
    public record LoginResponse(String accessToken, String tokenType, Instant expiresAt, User user,
                                Instant sessionExpiresAt, Instant sessionAbsoluteExpiresAt, long idleTimeoutSeconds) {
        @Override public String toString() { return "LoginResponse[accessToken=REDACTED]"; }
    }
}
