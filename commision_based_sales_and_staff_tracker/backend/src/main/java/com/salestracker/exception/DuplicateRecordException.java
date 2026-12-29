package com.salestracker.exception;

/** Thrown when attempting to create a record that would violate a uniqueness rule. */
public class DuplicateRecordException extends RuntimeException {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
