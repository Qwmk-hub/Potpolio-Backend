package com.sungcheol.potpolio.content;

import org.springframework.http.HttpStatus;

public class ContentException extends RuntimeException {
    public final HttpStatus status;
    public final String code;
    public ContentException(HttpStatus status, String code, String message) {
        super(message); this.status = status; this.code = code;
    }
    public static ContentException invalid(String message) { return new ContentException(HttpStatus.BAD_REQUEST, "INVALID_CONTENT", message); }
    public static ContentException missing() { return new ContentException(HttpStatus.NOT_FOUND, "NOT_FOUND", "글 또는 사진을 찾을 수 없습니다."); }
    public static ContentException conflict() { return new ContentException(HttpStatus.CONFLICT, "EDIT_CONFLICT", "다른 창에서 변경된 글입니다. 최신 내용을 다시 연 뒤 수정해 주세요."); }
}
