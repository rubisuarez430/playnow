package com.playnow.exception;

/**
 * 409 - the data already exists (e.g. an email already registered).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
