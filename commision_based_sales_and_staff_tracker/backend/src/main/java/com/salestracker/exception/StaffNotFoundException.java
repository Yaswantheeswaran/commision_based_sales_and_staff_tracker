package com.salestracker.exception;

/** Thrown when a referenced staff ID does not exist. */
public class StaffNotFoundException extends RuntimeException {
    public StaffNotFoundException(Long staffId) {
        super("Staff member not found with id: " + staffId);
    }
    public StaffNotFoundException(String message) {
        super(message);
    }
}
