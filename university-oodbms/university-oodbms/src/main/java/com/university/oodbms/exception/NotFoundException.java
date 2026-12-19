package com.university.oodbms.exception;

/** Thrown when an object with the given OID does not exist. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String type, String oid) {
        super(type + " object not found for OID " + oid);
    }
}
