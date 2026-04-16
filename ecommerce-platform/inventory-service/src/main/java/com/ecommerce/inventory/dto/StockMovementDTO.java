package com.ecommerce.inventory.dto;

import lombok.*;

import java.time.Instant;

/**
 * DTO for Stock Movement.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovementDTO {

    private String id;
    private String movementType;
    private Integer quantity;
    private Integer quantityBefore;
    private Integer quantityAfter;
    private String reason;
    private Instant createdAt;
}
