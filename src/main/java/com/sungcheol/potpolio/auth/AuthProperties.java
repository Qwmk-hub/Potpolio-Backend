package com.sungcheol.potpolio.auth;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.auth")
public record AuthProperties(String googleClientId, String jwtSecret, String issuer,
                             Duration accessTokenTtl, List<String> allowedOrigins) {
    public AuthProperties {
        if (googleClientId == null || !googleClientId.endsWith(".apps.googleusercontent.com")
                || googleClientId.startsWith("YOUR_")) {
            throw new IllegalArgumentException("Set GOOGLE_CLIENT_ID to a Google Web application client ID");
        }
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalArgumentException("JWT_SECRET is required (openssl rand -base64 32)");
        }
        if (issuer == null || issuer.isBlank()) throw new IllegalArgumentException("JWT_ISSUER is required");
        if (accessTokenTtl == null || accessTokenTtl.compareTo(Duration.ofMinutes(1)) < 0
                || accessTokenTtl.compareTo(Duration.ofHours(1)) > 0) {
            throw new IllegalArgumentException("JWT_ACCESS_TOKEN_TTL must be between 1m and 1h");
        }
        if (allowedOrigins == null || allowedOrigins.isEmpty()) throw new IllegalArgumentException("CORS_ALLOWED_ORIGINS is required");
        for (String origin : allowedOrigins) {
            URI uri = URI.create(origin);
            boolean local = "localhost".equals(uri.getHost()) || "127.0.0.1".equals(uri.getHost());
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null
                    || uri.getFragment() != null || (uri.getPath() != null && !uri.getPath().isEmpty())
                    || !("https".equals(uri.getScheme()) || (local && "http".equals(uri.getScheme())))) {
                throw new IllegalArgumentException("CORS origins must be HTTPS origins without paths (localhost HTTP is allowed)");
            }
        }
        allowedOrigins = List.copyOf(allowedOrigins);
    }
}
