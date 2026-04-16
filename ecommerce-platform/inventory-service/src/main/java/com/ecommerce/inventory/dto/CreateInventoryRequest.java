package com.ecommerce.inventory.dto;

import lombok.*;

import jakarta.validation.constraints.*;

/**
 * DTO for creating inventory.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInventoryRequest {

    @NotNull(message = "Product ID is required")
    private String productId;

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotBlank(message = "Product SKU is required")
    private String productSku;

    @Min(value = 0, message = "Initial quantity must be non-negative")
    @Builder.Default
    private Integer quantityAvailable = 0;

    @Min(value = 0, message = "Low stock threshold must be non-negative")
    @Builder.Default
    private Integer lowStockThreshold = 10;

    @Min(value = 0, message = "Reorder point must be non-negative")
    @Builder.Default
    private Integer reorderPoint = 20;

    private String warehouseLocation;
}
