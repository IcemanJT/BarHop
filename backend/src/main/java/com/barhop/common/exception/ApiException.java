package com.barhop.common.exception;

/**
 * Base class for all application-level business exceptions.
 * Subclasses map to specific HTTP status codes via {@link GlobalExceptionHandler}.
 */
public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }
}
