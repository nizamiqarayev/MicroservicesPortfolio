package com.ecommerce.catalog.service.impl;

import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.dto.CategoryDTO;
import com.ecommerce.catalog.exception.CategoryNotFoundException;
import com.ecommerce.catalog.mapper.CategoryMapper;
import com.ecommerce.catalog.repository.CategoryRepository;
import com.ecommerce.catalog.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of CategoryService.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        log.debug("Creating category: {}", categoryDTO.getName());

        if (categoryRepository.existsByName(categoryDTO.getName())) {
            throw new IllegalArgumentException("Category with name " + categoryDTO.getName() + " already exists");
        }

        Category category = categoryMapper.toEntity(categoryDTO);

        if (categoryDTO.getParentCategoryId() != null) {
            Category parent = categoryRepository.findById(UUID.fromString(categoryDTO.getParentCategoryId()))
                .orElseThrow(() -> new CategoryNotFoundException("Parent category not found"));
            category.setParentCategory(parent);
        }

        Category saved = categoryRepository.save(category);
        log.info("Created category with ID: {}", saved.getId());

        return categoryMapper.toDto(saved);
    }

    @Override
    public CategoryDTO updateCategory(String categoryId, CategoryDTO categoryDTO) {
        log.debug("Updating category: {}", categoryId);

        Category existing = categoryRepository.findById(UUID.fromString(categoryId))
            .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + categoryId));

        Category updated = categoryMapper.partialUpdate(existing, categoryDTO);
        Category saved = categoryRepository.save(updated);

        return categoryMapper.toDto(saved);
    }

    @Override
    public void deleteCategory(String categoryId) {
        log.debug("Deleting category: {}", categoryId);

        UUID id = UUID.fromString(categoryId);
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException("Category not found with ID: " + categoryId);
        }

        categoryRepository.deleteById(id);
        log.info("Deleted category with ID: {}", categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryDTO> getCategoryById(String categoryId) {
        return categoryRepository.findById(UUID.fromString(categoryId))
            .map(categoryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
            .map(categoryMapper::toDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getRootCategories() {
        return categoryRepository.findByParentCategoryIsNull().stream()
            .map(categoryMapper::toDto)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getSubCategories(String parentCategoryId) {
        return categoryRepository.findByParentCategoryId(UUID.fromString(parentCategoryId)).stream()
            .map(categoryMapper::toDto)
            .toList();
    }
}
