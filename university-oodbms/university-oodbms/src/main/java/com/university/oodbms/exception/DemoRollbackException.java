package com.university.oodbms.exception;

/** Deliberate failure used by the transaction demo to show rollback. */
public class DemoRollbackException extends RuntimeException {
    public DemoRollbackException(String message) {
        super(message);
    }
}
