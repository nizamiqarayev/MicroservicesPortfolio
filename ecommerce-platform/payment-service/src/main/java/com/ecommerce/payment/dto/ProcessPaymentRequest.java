package com.ecommerce.payment.dto;

import lombok.*;

import jakarta.validation.constraints.*;

/**
 * DTO for processing a payment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessPaymentRequest {

    @NotBlank(message = "Payment ID is required")
    private String paymentId;

    @NotBlank(message = "Gateway response code is required")
    private String gatewayResponseCode;

    private String gatewayResponseMessage;
    private String providerTransactionId;
    private Boolean fraudCheckPassed;
    private Integer riskScore;
}
