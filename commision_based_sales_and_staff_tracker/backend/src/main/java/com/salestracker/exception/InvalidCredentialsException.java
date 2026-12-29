package com.salestracker.exception;

/** Thrown when login fails - kept generic so we never reveal whether the username or password was wrong. */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Invalid login credentials.");
    }
}
