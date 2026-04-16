package com.ecommerce.catalog.repository;

import com.ecommerce.catalog.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for Category aggregate.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Find category by name
     */
    Optional<Category> findByName(String name);

    /**
     * Find all root categories (no parent)
     */
    List<Category> findByParentCategoryIsNull();

    /**
     * Find subcategories by parent
     */
    List<Category> findByParentCategoryId(UUID parentId);

    /**
     * Find all categories with product count
     */
    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.products")
    List<Category> findAllWithProducts();

    /**
     * Check if category name exists
     */
    boolean existsByName(String name);
}
