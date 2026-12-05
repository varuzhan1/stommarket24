package com.stommarket24.web;

import org.springframework.http.HttpStatus;
import java.util.Map;

public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final Map<String, Object> body;

    public ApiException(HttpStatus status, String error) { this(status, Map.of("error", error)); }
    public ApiException(HttpStatus status, Map<String, Object> body) {
        super(String.valueOf(body.get("error")));
        this.status = status; this.body = body;
    }
    public HttpStatus getStatus() { return status; }
    public Map<String, Object> getBody() { return body; }
}
