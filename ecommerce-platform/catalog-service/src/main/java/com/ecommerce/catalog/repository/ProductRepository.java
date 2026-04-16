package com.ecommerce.catalog.repository;

import com.ecommerce.catalog.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for Product aggregate.
 * 
 * Provides CRUD operations and custom query methods.
 * Follows repository pattern with clean separation of concerns.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Find product by SKU
     */
    Optional<Product> findBySku(String sku);

    /**
     * Find all active products
     */
    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Find products by category
     */
    Page<Product> findByCategoryId(UUID categoryId, Pageable pageable);

    /**
     * Find products by price range
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                   @Param("maxPrice") BigDecimal maxPrice, 
                                   Pageable pageable);

    /**
     * Search products by name or description
     */
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Product> searchByNameOrDescription(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find products by tag
     */
    @Query("SELECT p FROM Product p JOIN p.tags t WHERE t = :tag AND p.isActive = true")
    Page<Product> findByTag(@Param("tag") String tag, Pageable pageable);

    /**
     * Find all active products with stock
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true AND p.stockQuantity > 0")
    List<Product> findInStockProducts();

    /**
     * Count products by category
     */
    long countByCategoryId(UUID categoryId);

    /**
     * Check if SKU exists
     */
    boolean existsBySku(String sku);

    /**
     * Delete product by SKU
     */
    void deleteBySku(String sku);
}
