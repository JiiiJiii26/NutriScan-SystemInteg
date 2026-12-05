package com.nutriscan.exception;

/**
 * Exception thrown when a requested resource cannot be found (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
