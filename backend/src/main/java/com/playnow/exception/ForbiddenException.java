package com.playnow.exception;

/**
 * 403 - the user does not have permission for this operation.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
