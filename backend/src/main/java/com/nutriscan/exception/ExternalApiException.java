package com.nutriscan.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when an external integration (e.g. Open Food Facts API)
 * times out or is unavailable.
 */
public class ExternalApiException extends RuntimeException {

    private final HttpStatus status;

    public ExternalApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public ExternalApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
