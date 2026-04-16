package com.ecommerce.inventory.dto;

import lombok.*;

import jakarta.validation.constraints.*;

/**
 * DTO for restocking inventory.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestockRequest {

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    private String reason;
    private String performedBy;
}
