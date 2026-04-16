package com.ecommerce.inventory.domain;

/**
 * Movement type enumeration.
 * 
 * Represents different types of stock movements.
 */
public enum MovementType {
    /**
     * Stock received from supplier
     */
    RESTOCK,
    
    /**
     * Stock sold to customer
     */
    SALE,
    
    /**
     * Stock reserved for order
     */
    RESERVATION,
    
    /**
     * Reserved stock released back
     */
    RELEASE,
    
    /**
     * Manual inventory adjustment
     */
    ADJUSTMENT,
    
    /**
     * Stock returned by customer
     */
    RETURN,
    
    /**
     * Damaged stock removed
     */
    DAMAGED,
    
    /**
     * Stock transferred in
     */
    TRANSFER_IN,
    
    /**
     * Stock transferred out
     */
    TRANSFER_OUT
}
