package com.ecommerce.catalog.controller;

import com.ecommerce.catalog.dto.ProductDTO;
import com.ecommerce.catalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

/**
 * REST Controller for Product operations.
 * 
 * Provides HTTP endpoints for product CRUD operations.
 * Follows RESTful conventions and uses proper HTTP status codes.
 */
@RestController
@RequestMapping("/api/catalog/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    /**
     * Create a new product
     * POST /api/catalog/products
     */
    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        log.info("Creating product: {}", productDTO.getSku());
        ProductDTO created = productService.createProduct(productDTO);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(created);
    }

    /**
     * Get product by ID
     * GET /api/catalog/products/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable String id) {
        log.debug("Getting product by ID: {}", id);
        return productService.getProductById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get product by SKU
     * GET /api/catalog/products/sku/{sku}
     */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDTO> getProductBySku(@PathVariable String sku) {
        log.debug("Getting product by SKU: {}", sku);
        return productService.getProductBySku(sku)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all products with pagination
     * GET /api/catalog/products?page=0&size=20&sort=name,asc
     */
    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getAllProducts(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting all products with pagination: {}", pageable);
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    /**
     * Get active products
     * GET /api/catalog/products/active
     */
    @GetMapping("/active")
    public ResponseEntity<Page<ProductDTO>> getActiveProducts(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting active products");
        return ResponseEntity.ok(productService.getActiveProducts(pageable));
    }

    /**
     * Get products by category
     * GET /api/catalog/products/category/{categoryId}
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductDTO>> getProductsByCategory(
            @PathVariable String categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting products for category: {}", categoryId);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }

    /**
     * Search products
     * GET /api/catalog/products/search?keyword=laptop
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ProductDTO>> searchProducts(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return ResponseEntity.ok(productService.searchProducts(keyword, pageable));
    }

    /**
     * Get products by price range
     * GET /api/catalog/products/price-range?min=100&max=500
     */
    @GetMapping("/price-range")
    public ResponseEntity<Page<ProductDTO>> getProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting products in price range: {} - {}", min, max);
        return ResponseEntity.ok(productService.getProductsByPriceRange(min, max, pageable));
    }

    /**
     * Get products by tag
     * GET /api/catalog/products/tag/{tag}
     */
    @GetMapping("/tag/{tag}")
    public ResponseEntity<Page<ProductDTO>> getProductsByTag(
            @PathVariable String tag,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting products with tag: {}", tag);
        return ResponseEntity.ok(productService.getProductsByTag(tag, pageable));
    }

    /**
     * Get in-stock products
     * GET /api/catalog/products/in-stock
     */
    @GetMapping("/in-stock")
    public ResponseEntity<List<ProductDTO>> getInStockProducts() {
        log.debug("Getting in-stock products");
        return ResponseEntity.ok(productService.getInStockProducts());
    }

    /**
     * Update product
     * PUT /api/catalog/products/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductDTO productDTO) {
        log.info("Updating product: {}", id);
        return ResponseEntity.ok(productService.updateProduct(id, productDTO));
    }

    /**
     * Update product price
     * PATCH /api/catalog/products/{id}/price
     */
    @PatchMapping("/{id}/price")
    public ResponseEntity<ProductDTO> updatePrice(
            @PathVariable String id,
            @RequestParam BigDecimal price) {
        log.info("Updating price for product {}: {}", id, price);
        return ResponseEntity.ok(productService.updatePrice(id, price));
    }

    /**
     * Update product stock
     * PATCH /api/catalog/products/{id}/stock
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductDTO> updateStock(
            @PathVariable String id,
            @RequestParam int quantity) {
        log.info("Updating stock for product {}: {}", id, quantity);
        return ResponseEntity.ok(productService.updateStock(id, quantity));
    }

    /**
     * Activate product
     * POST /api/catalog/products/{id}/activate
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<ProductDTO> activateProduct(@PathVariable String id) {
        log.info("Activating product: {}", id);
        return ResponseEntity.ok(productService.activateProduct(id));
    }

    /**
     * Deactivate product
     * POST /api/catalog/products/{id}/deactivate
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<ProductDTO> deactivateProduct(@PathVariable String id) {
        log.info("Deactivating product: {}", id);
        return ResponseEntity.ok(productService.deactivateProduct(id));
    }

    /**
     * Delete product
     * DELETE /api/catalog/products/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        log.info("Deleting product: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
