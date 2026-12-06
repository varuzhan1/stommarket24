package com.stommarket24.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class ApiErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiErrorHandler.class);

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Map<String, Object>> api(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(e.getBody());
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    ResponseEntity<Map<String, Object>> tooLarge() {
        return ResponseEntity.status(413).body(Map.of("error", "file_too_large"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> badJson(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "bad_request"));
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    ResponseEntity<Map<String, Object>> conflict(org.springframework.dao.DataIntegrityViolationException e) {
        // The database is the last line against duplicates that slip past the service checks in a race.
        String msg = String.valueOf(e.getMostSpecificCause() == null ? e.getMessage() : e.getMostSpecificCause().getMessage()).toLowerCase();
        if (msg.contains("ux_app_user_phone")) return ResponseEntity.status(409).body(Map.of("error", "phone_taken", "suggest", "login"));
        if (msg.contains("app_user") && msg.contains("email")) return ResponseEntity.status(409).body(Map.of("error", "email_taken", "suggest", "login"));
        return ResponseEntity.badRequest().body(Map.of("error", "duplicate_or_invalid"));
    }
}
