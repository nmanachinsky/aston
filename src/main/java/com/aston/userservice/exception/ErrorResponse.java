package com.aston.userservice.exception;

import java.time.LocalDateTime;

/**
 * Стандартный формат ответа при ошибках API.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp
) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message, LocalDateTime.now());
    }
}
