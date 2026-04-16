package com.ecommerce.catalog.service;

import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.dto.ProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Product operations.
 * 
 * Defines the contract for product business logic.
 * Follows interface segregation principle.
 */
public interface ProductService {

    /**
     * Create a new product
     */
    ProductDTO createProduct(ProductDTO productDTO);

    /**
     * Update an existing product
     */
    ProductDTO updateProduct(String productId, ProductDTO productDTO);

    /**
     * Delete a product
     */
    void deleteProduct(String productId);

    /**
     * Get product by ID
     */
    Optional<ProductDTO> getProductById(String productId);

    /**
     * Get product by SKU
     */
    Optional<ProductDTO> getProductBySku(String sku);

    /**
     * Get all products with pagination
     */
    Page<ProductDTO> getAllProducts(Pageable pageable);

    /**
     * Get active products
     */
    Page<ProductDTO> getActiveProducts(Pageable pageable);

    /**
     * Get products by category
     */
    Page<ProductDTO> getProductsByCategory(String categoryId, Pageable pageable);

    /**
     * Search products by keyword
     */
    Page<ProductDTO> searchProducts(String keyword, Pageable pageable);

    /**
     * Get products by price range
     */
    Page<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * Get products by tag
     */
    Page<ProductDTO> getProductsByTag(String tag, Pageable pageable);

    /**
     * Update product price
     */
    ProductDTO updatePrice(String productId, BigDecimal newPrice);

    /**
     * Update product stock
     */
    ProductDTO updateStock(String productId, int quantity);

    /**
     * Activate product
     */
    ProductDTO activateProduct(String productId);

    /**
     * Deactivate product
     */
    ProductDTO deactivateProduct(String productId);

    /**
     * Get in-stock products
     */
    List<ProductDTO> getInStockProducts();
}
