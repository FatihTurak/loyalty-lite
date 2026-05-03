package com.example.loyalty.config;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {

    private final HttpStatus status;
    private final ErrorCode code;

    public AppException(HttpStatus status, ErrorCode code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    // Convenience factories
    public static AppException notFound(ErrorCode code, String message) {
        return new AppException(HttpStatus.NOT_FOUND, code, message);
    }

    public static AppException badRequest(ErrorCode code, String message) {
        return new AppException(HttpStatus.BAD_REQUEST, code, message);
    }
}
