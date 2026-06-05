package com.barhop.common.exception;

/** Thrown when a requested resource does not exist. Maps to HTTP 404. */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(message);
    }
}
