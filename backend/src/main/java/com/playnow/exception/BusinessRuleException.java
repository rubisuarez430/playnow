package com.playnow.exception;

/**
 * 400 - the operation breaks a business rule.
 * Carries the form field affected, or null for a general error.
 */
public class BusinessRuleException extends RuntimeException {

    private final String field;

    public BusinessRuleException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
