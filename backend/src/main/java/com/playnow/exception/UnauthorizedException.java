package com.playnow.exception;

/**
 * 401 - the request needs a valid session token.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
