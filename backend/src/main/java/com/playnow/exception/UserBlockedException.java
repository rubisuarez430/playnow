package com.playnow.exception;

/**
 * 403 - the user is blocked.
 */
public class UserBlockedException extends RuntimeException {

    public UserBlockedException(String message) {
        super(message);
    }
}
