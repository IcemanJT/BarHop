package com.barhop.common.exception;

/** Thrown when the caller lacks permission to perform an action. Maps to HTTP 403. */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(message);
    }
}
