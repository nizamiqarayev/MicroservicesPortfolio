package com.ecommerce.inventory.dto;

import lombok.*;

import jakarta.validation.constraints.*;

/**
 * DTO for reserving stock.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReserveStockRequest {

    @NotNull(message = "Order ID is required")
    private String orderId;

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
