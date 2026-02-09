package com.intihalapp.exception;

import java.time.Instant;

public class ErrorResponse {
    private final String errorCode;
    private final String message;
    private final Instant timestamp;
    private final String path;

    public ErrorResponse(String errorCode, String message, Instant timestamp, String path) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = timestamp;
        this.path = path;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getPath() {
        return path;
    }
}
