package com.sungcheol.potpolio.content;

import java.util.Map;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class ContentExceptionHandler {
    @ExceptionHandler(ContentException.class)
    ResponseEntity<Map<String,String>> content(ContentException exception) {
        return ResponseEntity.status(exception.status).body(Map.of("code",exception.code,"message",exception.getMessage()));
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String,String>> size() { return ResponseEntity.status(413).body(Map.of("code","FILE_TOO_LARGE","message","첨부 파일은 비어 있지 않은 5MB 이하 파일을 선택해 주세요.")); }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<Map<String,String>> invalid() { return ResponseEntity.badRequest().body(Map.of("code","INVALID_REQUEST","message","요청 값을 확인해 주세요.")); }
    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Map<String,String>> database() { return ResponseEntity.status(503).body(Map.of("code","DATABASE_UNAVAILABLE","message","저장소에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요.")); }
}
