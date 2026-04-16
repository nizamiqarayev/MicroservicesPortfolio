package com.ecommerce.inventory.dto;

import lombok.*;

import java.time.Instant;

/**
 * DTO for Inventory response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryResponse {

    private String id;
    private String productId;
    private String productName;
    private String productSku;
    private Integer quantityAvailable;
    private Integer quantityReserved;
    private Integer quantityTotal;
    private Integer lowStockThreshold;
    private Integer reorderPoint;
    private String warehouseLocation;
    private Instant lastRestockedAt;
    private boolean isLowStock;
    private boolean isOutOfStock;
    private Instant createdAt;
}
