package com.salestracker.exception;

/** Thrown when a referenced product ID does not exist. */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long productId) {
        super("Product not found with id: " + productId);
    }
}
