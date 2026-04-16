package com.ecommerce.payment.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for refund response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundResponse {

    private String id;
    private String paymentId;
    private String orderId;
    private String orderNumber;
    private BigDecimal amount;
    private String currency;
    private Boolean isFullRefund;
    private String status;
    private String reason;
    private String reasonCode;
    private String refundMethod;
    private String providerRefundId;
    private String requestedBy;
    private String approvedBy;
    private String processedBy;
    private Instant requestedAt;
    private Instant approvedAt;
    private Instant processedAt;
    private Instant completedAt;
}
