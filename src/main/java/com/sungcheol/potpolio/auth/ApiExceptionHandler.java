package com.sungcheol.potpolio.auth;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(JwtException.class)
    ResponseEntity<Map<String, String>> invalidGoogleToken() {
        return ResponseEntity.status(401).body(Map.of("code", "INVALID_GOOGLE_TOKEN", "message", "Google authentication failed"));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<Map<String, String>> invalidRequest() {
        return ResponseEntity.badRequest().body(Map.of("code", "INVALID_REQUEST", "message", "필수 항목과 입력 길이, 날짜 형식을 확인해 주세요."));
    }
}
