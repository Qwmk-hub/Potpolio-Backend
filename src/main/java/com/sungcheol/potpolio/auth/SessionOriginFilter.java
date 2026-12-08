package com.sungcheol.potpolio.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.springframework.web.filter.OncePerRequestFilter;

// Cookie-setting/consuming endpoints require both an allowlisted Origin and a custom header.
// A cross-site HTML form cannot send this header; other origins cannot pass the CORS preflight.
public class SessionOriginFilter extends OncePerRequestFilter {
    private final List<String> allowedOrigins;
    private static final Set<String> PATHS = Set.of("/api/auth/google", "/api/auth/refresh", "/api/auth/logout");
    public SessionOriginFilter(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("POST".equals(request.getMethod()) && PATHS.contains(request.getRequestURI().substring(request.getContextPath().length()))
                && (request.getHeader("Origin") == null || !allowedOrigins.contains(request.getHeader("Origin")) || !"true".equals(request.getHeader("X-Session-Request")))) {
            response.setStatus(403);
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":\"FORBIDDEN\",\"message\":\"Session origin validation failed\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
