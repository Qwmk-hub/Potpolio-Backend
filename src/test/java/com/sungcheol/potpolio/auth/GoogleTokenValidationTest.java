package com.sungcheol.potpolio.auth;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.*;
import static org.junit.jupiter.api.Assertions.*;

class GoogleTokenValidationTest {
    static final String CLIENT = "test.apps.googleusercontent.com";
    static KeyPair trustedKey;
    static NimbusJwtDecoder decoder;

    @BeforeAll static void setup() throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        trustedKey = generator.generateKeyPair();
        decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) trustedKey.getPublic()).build();
        decoder.setJwtValidator(TokenConfiguration.googleValidator(CLIENT));
    }

    @Test void acceptsVerifiedGoogleIdentityAndBothDocumentedIssuers() throws Exception {
        assertEquals("google-sub", decoder.decode(sign(claims(), trustedKey)).getSubject());
        assertEquals("google-sub", decoder.decode(sign(claims().issuer("accounts.google.com"), trustedKey)).getSubject());
    }

    @Test void rejectsUntrustedSignature() throws Exception {
        KeyPair wrongKey = KeyPairGenerator.getInstance("RSA").generateKeyPair();
        String token = sign(claims(), wrongKey);
        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test void rejectsWrongIssuerAudiencePresenterAndUnverifiedEmail() throws Exception {
        reject(claims().issuer("https://evil.example"));
        reject(claims().audience("different-client"));
        reject(claims().claim("azp", "different-client"));
        reject(claims().claim("email_verified", false));
        reject(claims().claim("email", null));
        reject(claims().subject(""));
    }

    @Test void rejectsExpiredMissingExpiryAndFutureIssuedTokens() throws Exception {
        reject(claims().expirationTime(Date.from(Instant.now().minusSeconds(120))));
        reject(claims().expirationTime(null));
        reject(claims().issueTime(Date.from(Instant.now().plusSeconds(600))));
        reject(claims().issueTime(null));
    }

    private void reject(JWTClaimsSet.Builder claims) throws Exception {
        String token = sign(claims, trustedKey);
        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    private static JWTClaimsSet.Builder claims() {
        return new JWTClaimsSet.Builder().issuer("https://accounts.google.com").subject("google-sub")
                .audience(CLIENT).issueTime(Date.from(Instant.now().minusSeconds(300)))
                .expirationTime(Date.from(Instant.now().plusSeconds(300)))
                .claim("email", "tester@example.com").claim("email_verified", true);
    }

    private static String sign(JWTClaimsSet.Builder claims, KeyPair key) throws Exception {
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims.build());
        token.sign(new RSASSASigner(key.getPrivate()));
        return token.serialize();
    }
}
