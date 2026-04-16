package com.ecommerce.payment.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Refund entity.
 * 
 * Represents a refund for a payment.
 */
@Entity
@Table(name = "refunds")
@Getter
@Setter(AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Refund {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(name = "order_id", nullable = false)
    private String orderId;

    @Column(name = "order_number", nullable = false, length = 50)
    private String orderNumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(length = 3, nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "is_full_refund")
    @Builder.Default
    private Boolean isFullRefund = false;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "refund_method", length = 50)
    private String refundMethod;

    @Column(name = "provider_refund_id", length = 100)
    private String providerRefundId;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "reason_code", length = 50)
    private String reasonCode;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "requested_by", length = 100)
    private String requestedBy;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "processed_by", length = 100)
    private String processedBy;

    @Column(name = "gateway_response_code", length = 20)
    private String gatewayResponseCode;

    @Column(name = "gateway_response_message", length = 255)
    private String gatewayResponseMessage;

    @Column(name = "requested_at")
    private Instant requestedAt;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    // Business logic methods

    public void approve(String approvedBy) {
        if (!"PENDING".equals(this.status)) {
            throw new IllegalStateException("Only pending refunds can be approved");
        }
        this.status = "APPROVED";
        this.approvedBy = approvedBy;
        this.approvedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void reject(String rejectedBy) {
        if (!"PENDING".equals(this.status)) {
            throw new IllegalStateException("Only pending refunds can be rejected");
        }
        this.status = "REJECTED";
        this.updatedAt = Instant.now();
    }

    public void process(String processedBy, String providerRefundId) {
        if (!"APPROVED".equals(this.status)) {
            throw new IllegalStateException("Only approved refunds can be processed");
        }
        this.status = "PROCESSING";
        this.processedBy = processedBy;
        this.providerRefundId = providerRefundId;
        this.processedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (!"PROCESSING".equals(this.status)) {
            throw new IllegalStateException("Only processing refunds can be completed");
        }
        this.status = "COMPLETED";
        this.completedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.requestedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
