package com.ecommerce.catalog.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.util.List;

/**
 * Data Transfer Object for Category.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDTO {

    private String id;

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must be less than 100 characters")
    private String name;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

    private String parentCategoryId;

    private List<CategoryDTO> subCategories;

    private Integer productCount;
}
