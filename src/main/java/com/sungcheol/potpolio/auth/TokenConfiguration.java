package com.sungcheol.potpolio.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Configuration
public class TokenConfiguration {
    public static final String AUDIENCE = "potpolio-api";

    @Bean
    SecretKey signingKey(AuthProperties properties) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(properties.jwtSecret());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("JWT_SECRET must be Base64 encoded");
        }
        if (bytes.length < 32) throw new IllegalArgumentException("JWT_SECRET must contain at least 32 random bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    @Primary
    JwtDecoder accessTokenDecoder(SecretKey key, AuthProperties properties, LoginSessions sessions) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ZERO), new JwtIssuerValidator(properties.issuer()),
                claims -> valid(claims.getExpiresAt() != null && claims.getSubject() != null
                        && !claims.getSubject().isBlank() && claims.getAudience().contains(AUDIENCE)
                        && "access".equals(claims.getClaimAsString("token_use"))
                        && sessions.active(claims.getClaimAsString("sid"), claims.getSubject()))));
        return decoder;
    }

    @Bean("googleTokenDecoder")
    JwtDecoder googleTokenDecoder(AuthProperties properties) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(5000);
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .restOperations(new RestTemplate(requestFactory)).build();
        decoder.setJwtValidator(googleValidator(properties.googleClientId()));
        return decoder;
    }

    static OAuth2TokenValidator<Jwt> googleValidator(String clientId) {
        return new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(Duration.ofSeconds(30)),
                jwt -> valid(Set.of("accounts.google.com", "https://accounts.google.com")
                        .contains(jwt.getClaimAsString("iss") == null ? "" : jwt.getClaimAsString("iss"))),
                jwt -> valid(jwt.getAudience().contains(clientId)
                        && (jwt.getClaimAsString("azp") == null || clientId.equals(jwt.getClaimAsString("azp")))),
                jwt -> valid(jwt.getExpiresAt() != null && jwt.getIssuedAt() != null
                        && !jwt.getIssuedAt().isAfter(Instant.now().plusSeconds(30))
                        && jwt.getSubject() != null && !jwt.getSubject().isBlank()
                        && Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))
                        && jwt.getClaimAsString("email") != null && !jwt.getClaimAsString("email").isBlank()));
    }

    private static OAuth2TokenValidatorResult valid(boolean valid) {
        return valid ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token validation failed", null));
    }
}
