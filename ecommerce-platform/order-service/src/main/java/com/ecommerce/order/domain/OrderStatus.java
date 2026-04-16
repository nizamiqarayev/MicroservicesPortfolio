package com.ecommerce.order.domain;

/**
 * Order status enumeration.
 * 
 * Represents the lifecycle states of an order.
 */
public enum OrderStatus {
    /**
     * Order created but not yet confirmed
     */
    PENDING,
    
    /**
     * Order confirmed and being processed
     */
    CONFIRMED,
    
    /**
     * Order is being prepared/picked
     */
    PROCESSING,
    
    /**
     * Order shipped to customer
     */
    SHIPPED,
    
    /**
     * Order delivered to customer
     */
    DELIVERED,
    
    /**
     * Order cancelled
     */
    CANCELLED,
    
    /**
     * Order refunded
     */
    REFUNDED
}
