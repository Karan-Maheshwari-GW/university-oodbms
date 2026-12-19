package com.university.oodbms.exception;

/** Thrown by domain objects when one of their own invariants is violated (encapsulated behaviour). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
