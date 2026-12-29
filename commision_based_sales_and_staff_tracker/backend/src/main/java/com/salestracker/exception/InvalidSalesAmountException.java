package com.salestracker.exception;

/** Thrown when a sale amount fails validation (negative, zero, or absurdly large). */
public class InvalidSalesAmountException extends RuntimeException {
    public InvalidSalesAmountException(String message) {
        super(message);
    }
}
