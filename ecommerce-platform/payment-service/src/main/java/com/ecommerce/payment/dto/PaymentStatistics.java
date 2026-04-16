package com.ecommerce.payment.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * DTO for payment statistics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentStatistics {

    @Builder.Default
    private Long totalTransactions = 0L;

    @Builder.Default
    private Long successfulTransactions = 0L;

    @Builder.Default
    private Long failedTransactions = 0L;

    @Builder.Default
    private Long pendingTransactions = 0L;

    @Builder.Default
    private Long refundedTransactions = 0L;

    @Builder.Default
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal totalRefunds = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal averageTransactionValue = BigDecimal.ZERO;

    @Builder.Default
    private Double successRate = 0.0;
}
