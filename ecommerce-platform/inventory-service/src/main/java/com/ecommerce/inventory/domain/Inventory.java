package com.ecommerce.inventory.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

/**
 * Inventory aggregate root.
 * 
 * Represents stock levels for a product.
 */
@Entity
@Table(name = "inventory")
@Getter
@Setter(AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private String id;

    @Column(name = "product_id", nullable = false, unique = true)
    private String productId;

    @Column(name = "product_name", nullable = false, length = 255)
    private String productName;

    @Column(name = "product_sku", nullable = false, length = 100)
    private String productSku;

    @Column(name = "quantity_available", nullable = false)
    @Builder.Default
    private Integer quantityAvailable = 0;

    @Column(name = "quantity_reserved", nullable = false)
    @Builder.Default
    private Integer quantityReserved = 0;

    @Column(name = "quantity_total", nullable = false)
    @Builder.Default
    private Integer quantityTotal = 0;

    @Column(name = "low_stock_threshold", nullable = false)
    @Builder.Default
    private Integer lowStockThreshold = 10;

    @Column(name = "reorder_point", nullable = false)
    @Builder.Default
    private Integer reorderPoint = 20;

    @Column(name = "warehouse_location", length = 100)
    private String warehouseLocation;

    @Column(name = "last_restocked_at")
    private Instant lastRestockedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    // Business logic methods

    public void restock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        this.quantityTotal += quantity;
        this.quantityAvailable += quantity;
        this.lastRestockedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Reservation quantity must be positive");
        }
        if (quantity > this.quantityAvailable) {
            throw new InsufficientStockException(
                "Insufficient stock. Available: " + this.quantityAvailable + 
                ", Requested: " + quantity
            );
        }
        this.quantityAvailable -= quantity;
        this.quantityReserved += quantity;
        this.updatedAt = Instant.now();
    }

    public void release(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Release quantity must be positive");
        }
        if (quantity > this.quantityReserved) {
            throw new IllegalStateException(
                "Cannot release more than reserved. Reserved: " + this.quantityReserved + 
                ", Requested: " + quantity
            );
        }
        this.quantityReserved -= quantity;
        this.quantityAvailable += quantity;
        this.updatedAt = Instant.now();
    }

    public void sell(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Sale quantity must be positive");
        }
        if (quantity > this.quantityReserved) {
            throw new IllegalStateException(
                "Cannot sell more than reserved. Reserved: " + this.quantityReserved + 
                ", Requested: " + quantity
            );
        }
        this.quantityReserved -= quantity;
        this.quantityTotal -= quantity;
        this.updatedAt = Instant.now();
    }

    public void adjust(int quantity, String reason) {
        int newTotal = this.quantityTotal + quantity;
        if (newTotal < 0) {
            throw new IllegalArgumentException("Adjustment would result in negative total");
        }
        this.quantityTotal = newTotal;
        if (quantity > 0) {
            this.quantityAvailable += quantity;
        } else {
            int availableReduction = Math.min(-quantity, this.quantityAvailable);
            this.quantityAvailable -= availableReduction;
            int reservedReduction = -quantity - availableReduction;
            this.quantityReserved = Math.max(0, this.quantityReserved - reservedReduction);
        }
        this.updatedAt = Instant.now();
    }

    public boolean isLowStock() {
        return this.quantityAvailable <= this.lowStockThreshold;
    }

    public boolean isOutOfStock() {
        return this.quantityAvailable == 0;
    }

    public boolean hasAvailableStock(int quantity) {
        return this.quantityAvailable >= quantity;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        if (this.quantityTotal == null) {
            this.quantityTotal = 0;
        }
        if (this.quantityAvailable == null) {
            this.quantityAvailable = 0;
        }
        if (this.quantityReserved == null) {
            this.quantityReserved = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
