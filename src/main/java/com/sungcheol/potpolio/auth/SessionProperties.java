package com.sungcheol.potpolio.auth;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.session")
public record SessionProperties(@DefaultValue("30m") Duration idleTimeout,
                                @DefaultValue("12h") Duration absoluteTimeout,
                                @DefaultValue("Auto") String sameSite, Boolean secure) {
    public SessionProperties {
        if (idleTimeout.compareTo(Duration.ofMinutes(2)) < 0 || idleTimeout.compareTo(Duration.ofDays(7)) > 0
                || absoluteTimeout.compareTo(idleTimeout) < 0 || absoluteTimeout.compareTo(Duration.ofDays(30)) > 0) {
            throw new IllegalArgumentException("Session idle timeout must be 2m–7d and absolute timeout must be >= idle timeout and <= 30d");
        }
        if (!java.util.Set.of("Auto", "Lax", "Strict", "None").contains(sameSite)) {
            throw new IllegalArgumentException("SESSION_COOKIE_SAME_SITE must be Auto, Lax, Strict or None");
        }
    }
}
