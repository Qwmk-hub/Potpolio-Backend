package com.sungcheol.potpolio.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AdminPolicy {
    private final String subject;
    public AdminPolicy(@Value("${app.auth.admin-google-sub:}") String subject) {
        this.subject = subject.trim();
        if (!this.subject.isEmpty() && !this.subject.matches("[0-9]{10,30}")) {
            throw new IllegalArgumentException("ADMIN_GOOGLE_SUB must be the numeric Google account subject");
        }
    }
    public boolean isAdmin(String candidate) { return !subject.isEmpty() && subject.equals(candidate); }
    public String role(String candidate) { return isAdmin(candidate) ? "ADMIN" : "VISITOR"; }
}
