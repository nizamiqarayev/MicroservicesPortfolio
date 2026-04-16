package com.ecommerce.order.domain;

/**
 * Payment status enumeration.
 * 
 * Represents the payment states for an order.
 */
public enum PaymentStatus {
    /**
     * Payment pending
     */
    PENDING,
    
    /**
     * Payment completed successfully
     */
    COMPLETED,
    
    /**
     * Payment failed
     */
    FAILED,
    
    /**
     * Payment refunded
     */
    REFUNDED
}
