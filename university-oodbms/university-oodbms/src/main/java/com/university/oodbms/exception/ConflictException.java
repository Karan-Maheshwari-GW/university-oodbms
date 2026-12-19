package com.university.oodbms.exception;

/** Referential-integrity / uniqueness / optimistic-lock conflicts. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
