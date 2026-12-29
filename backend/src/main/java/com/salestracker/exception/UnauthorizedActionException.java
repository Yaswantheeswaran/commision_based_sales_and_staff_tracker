package com.salestracker.exception;

/** Thrown for RBAC violations - e.g. sales staff trying to reach a manager-only endpoint. */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
