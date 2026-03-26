package com.pos.kassa.exception;

/**
 * Thrown when a request conflicts with existing state (HTTP 409).
 * Examples: duplicate phone, deleting a payment method that is in use.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
