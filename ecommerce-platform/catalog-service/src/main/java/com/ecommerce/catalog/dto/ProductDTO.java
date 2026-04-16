package com.ecommerce.catalog.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Set;

/**
 * Data Transfer Object for Product.
 * 
 * Used for API requests and responses.
 * Follows DTO pattern to decouple internal domain from external API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    private String id;

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must be less than 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;

    @NotBlank(message = "SKU is required")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "SKU must contain only uppercase letters, numbers, and hyphens")
    private String sku;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Price must be a valid decimal number")
    private BigDecimal price;

    private String currency;

    private String categoryId;

    @Min(value = 0, message = "Stock quantity cannot be negative")
    private Integer stockQuantity;

    private Boolean isActive;

    @Url(message = "Image URL must be a valid URL")
    private String imageUrl;

    private Set<String> tags;
}
