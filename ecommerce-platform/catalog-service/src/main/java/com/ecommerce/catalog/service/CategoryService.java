package com.ecommerce.catalog.service;

import com.ecommerce.catalog.dto.CategoryDTO;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Category operations.
 */
public interface CategoryService {

    CategoryDTO createCategory(CategoryDTO categoryDTO);

    CategoryDTO updateCategory(String categoryId, CategoryDTO categoryDTO);

    void deleteCategory(String categoryId);

    Optional<CategoryDTO> getCategoryById(String categoryId);

    List<CategoryDTO> getAllCategories();

    List<CategoryDTO> getRootCategories();

    List<CategoryDTO> getSubCategories(String parentCategoryId);
}
