package com.fanduel.challenge.shared.exception;

import java.time.Instant;

/**
 * JSON shape for API error responses.
 */
public record ErrorResponse(
        String errorCode,
        String message,
        Instant timestamp,
        String path
) {
    public ErrorResponse(final String errorCode, final String message, final String path) {
        this(errorCode, message, Instant.now(), path);
    }
}
