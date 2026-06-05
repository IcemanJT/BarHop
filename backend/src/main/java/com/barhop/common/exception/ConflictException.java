package com.barhop.common.exception;

/** Thrown when a request conflicts with the current state (e.g. duplicate join). Maps to HTTP 409. */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(message);
    }
}
