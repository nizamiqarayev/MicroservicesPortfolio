package com.ecommerce.payment.dto;

import com.ecommerce.payment.domain.PaymentMethod;
import com.ecommerce.payment.domain.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for payment response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private String id;
    private String orderId;
    private String orderNumber;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String paymentProvider;
    private String providerTransactionId;
    private String cardLastFour;
    private String cardBrand;
    private String customerEmail;
    private String customerName;
    private String gatewayResponseCode;
    private String gatewayResponseMessage;
    private Integer riskScore;
    private String riskLevel;
    private Instant initiatedAt;
    private Instant processedAt;
    private Instant completedAt;
    private Instant createdAt;
}
