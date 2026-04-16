package com.ecommerce.inventory.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

/**
 * Inventory Reservation entity.
 * 
 * Tracks temporary stock reservations for orders.
 */
@Entity
@Table(name = "inventory_reservations")
@Getter
@Setter(AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReservation {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "order_number", nullable = false, length = 50)
    private String orderNumber;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    // Business logic methods

    public void confirm() {
        if (!"ACTIVE".equals(this.status)) {
            throw new IllegalStateException("Only active reservations can be confirmed");
        }
        this.status = "CONFIRMED";
        this.updatedAt = Instant.now();
    }

    public void cancel() {
        if (!"ACTIVE".equals(this.status)) {
            throw new IllegalStateException("Only active reservations can be cancelled");
        }
        this.status = "CANCELLED";
        this.updatedAt = Instant.now();
    }

    public boolean isActive() {
        return "ACTIVE".equals(this.status);
    }

    public boolean isExpired() {
        return Instant.now().isAfter(this.expiresAt);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        if (this.expiresAt == null) {
            // Default expiration: 24 hours
            this.expiresAt = Instant.now().plusSeconds(86400);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
