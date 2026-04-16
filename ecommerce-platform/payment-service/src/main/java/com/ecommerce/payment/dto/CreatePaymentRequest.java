package com.ecommerce.payment.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO for creating a payment.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentRequest {

    @NotNull(message = "Order ID is required")
    private String orderId;

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be 3-letter ISO code")
    @Builder.Default
    private String currency = "USD";

    @NotNull(message = "Payment method is required")
    private String paymentMethod;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email must be valid")
    private String customerEmail;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    // Card details (for card payments)
    private String cardNumber;
    private Integer cardExpMonth;
    private Integer cardExpYear;
    private String cardCvv;

    // Billing address
    private String billingAddressLine1;
    private String billingCity;
    private String billingState;
    private String billingPostalCode;
    private String billingCountry;

    // Optional
    private String idempotencyKey;
    private String ipAddress;
    private String userAgent;
}
