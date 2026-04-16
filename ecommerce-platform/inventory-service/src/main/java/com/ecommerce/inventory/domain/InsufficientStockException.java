package com.ecommerce.inventory.domain;

/**
 * Exception thrown when insufficient stock is available.
 */
public class InsufficientStockException extends RuntimeException {
    
    public InsufficientStockException(String message) {
        super(message);
    }
}
