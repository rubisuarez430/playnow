package com.playnow.exception;

/**
 * 429 - too many failed attempts in a short time.
 */
public class TooManyRequestsException extends RuntimeException {

    public TooManyRequestsException(String message) {
        super(message);
    }
}
