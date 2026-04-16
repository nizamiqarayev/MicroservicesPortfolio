package com.ecommerce.order.dto;

import lombok.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating a new order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {

    @NotNull(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email must be valid")
    private String customerEmail;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @Valid
    @NotEmpty(message = "Order must have at least one item")
    private List<OrderItemRequest> items;

    // Shipping Address
    @NotBlank(message = "Shipping address line 1 is required")
    private String shippingAddressLine1;

    private String shippingAddressLine2;

    @NotBlank(message = "Shipping city is required")
    private String shippingCity;

    private String shippingState;

    @NotBlank(message = "Shipping postal code is required")
    private String shippingPostalCode;

    @NotBlank(message = "Shipping country is required")
    private String shippingCountry;

    // Billing Address (optional, defaults to shipping)
    private String billingAddressLine1;
    private String billingCity;
    private String billingState;
    private String billingPostalCode;
    private String billingCountry;

    // Optional fields
    private String paymentMethod;
    private String notes;
    private BigDecimal discountAmount;
    private BigDecimal shippingAmount;
}
