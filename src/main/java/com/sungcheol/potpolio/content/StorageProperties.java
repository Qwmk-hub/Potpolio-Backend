package com.sungcheol.potpolio.content;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.storage")
public record StorageProperties(String url, String secretKey, String bucket) {
    public StorageProperties {
        if (url == null || !url.matches("https://[a-z0-9]{20}\\.supabase\\.co/?")) {
            throw new IllegalArgumentException("Set SUPABASE_URL to the project HTTPS URL");
        }
        if (secretKey == null || secretKey.isBlank()) throw new IllegalArgumentException("SUPABASE_SECRET_KEY is required");
        if (bucket == null || !bucket.matches("[a-zA-Z0-9_-]{1,100}")) throw new IllegalArgumentException("Set SUPABASE_STORAGE_BUCKET");
        url = url.replaceAll("/$", "");
    }
    @Override public String toString() { return "StorageProperties[credentials=REDACTED]"; }
}
