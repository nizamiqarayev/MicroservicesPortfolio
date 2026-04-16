package com.ecommerce.catalog.service.impl;

import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.dto.ProductDTO;
import com.ecommerce.catalog.exception.ProductNotFoundException;
import com.ecommerce.catalog.exception.DuplicateProductException;
import com.ecommerce.catalog.mapper.ProductMapper;
import com.ecommerce.catalog.mapper.CategoryMapper;
import com.ecommerce.catalog.repository.ProductRepository;
import com.ecommerce.catalog.repository.CategoryRepository;
import com.ecommerce.catalog.service.ProductService;
import com.ecommerce.catalog.event.ProductEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of ProductService.
 * 
 * Contains all business logic for product operations.
 * Follows single responsibility principle and dependency inversion.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final ProductEventPublisher eventPublisher;

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        log.debug("Creating product with SKU: {}", productDTO.getSku());

        // Check for duplicate SKU
        if (productRepository.existsBySku(productDTO.getSku())) {
            throw new DuplicateProductException("Product with SKU " + productDTO.getSku() + " already exists");
        }

        // Map DTO to entity
        Product product = productMapper.toEntity(productDTO);

        // Set category if provided
        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(UUID.fromString(productDTO.getCategoryId()))
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            product.setCategory(category);
        }

        // Save product
        Product savedProduct = productRepository.save(product);
        log.info("Created product with ID: {}", savedProduct.getId());

        // Publish event
        eventPublisher.publishProductCreated(savedProduct);

        return productMapper.toDto(savedProduct);
    }

    @Override
    public ProductDTO updateProduct(String productId, ProductDTO productDTO) {
        log.debug("Updating product with ID: {}", productId);

        Product existingProduct = productRepository.findById(UUID.fromString(productId))
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));

        // Check for duplicate SKU if SKU is being changed
        if (!existingProduct.getSku().equals(productDTO.getSku()) && 
            productRepository.existsBySku(productDTO.getSku())) {
            throw new DuplicateProductException("Product with SKU " + productDTO.getSku() + " already exists");
        }

        // Partial update
        Product updatedProduct = productMapper.partialUpdate(existingProduct, productDTO);

        // Update category if changed
        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(UUID.fromString(productDTO.getCategoryId()))
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
            updatedProduct.setCategory(category);
        }

        Product savedProduct = productRepository.save(updatedProduct);
        log.info("Updated product with ID: {}", savedProduct.getId());

        // Publish event
        eventPublisher.publishProductUpdated(savedProduct);

        return productMapper.toDto(savedProduct);
    }

    @Override
    public void deleteProduct(String productId) {
        log.debug("Deleting product with ID: {}", productId);

        UUID id = UUID.fromString(productId);
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with ID: " + productId);
        }

        productRepository.deleteById(id);
        log.info("Deleted product with ID: {}", productId);

        // Publish event
        eventPublisher.publishProductDeleted(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductById(String productId) {
        return productRepository.findById(UUID.fromString(productId))
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDTO> getProductBySku(String sku) {
        return productRepository.findBySku(sku)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products with pagination: {}", pageable);
        return productRepository.findAll(pageable)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getActiveProducts(Pageable pageable) {
        log.debug("Fetching active products");
        return productRepository.findByIsActiveTrue(pageable)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByCategory(String categoryId, Pageable pageable) {
        log.debug("Fetching products for category: {}", categoryId);
        return productRepository.findByCategoryId(UUID.fromString(categoryId), pageable)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchByNameOrDescription(keyword, pageable)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        log.debug("Fetching products in price range: {} - {}", minPrice, maxPrice);
        return productRepository.findByPriceRange(minPrice, maxPrice, pageable)
            .map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByTag(String tag, Pageable pageable) {
        log.debug("Fetching products with tag: {}", tag);
        return productRepository.findByTag(tag.toLowerCase(), pageable)
            .map(productMapper::toDto);
    }

    @Override
    public ProductDTO updatePrice(String productId, BigDecimal newPrice) {
        log.debug("Updating price for product {}: {}", productId, newPrice);

        Product product = productRepository.findById(UUID.fromString(productId))
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));

        product.updatePrice(newPrice);
        Product updatedProduct = productRepository.save(product);

        // Publish price change event
        eventPublisher.publishPriceChanged(updatedProduct);

        return productMapper.toDto(updatedProduct);
    }

    @Override
    public ProductDTO updateStock(String productId, int quantity) {
        log.debug("Updating stock for product {}: {}", productId, quantity);

        Product product = productRepository.findById(UUID.fromString(productId))
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));

        product.updateStockQuantity(quantity);
        Product updatedProduct = productRepository.save(product);

        return productMapper.toDto(updatedProduct);
    }

    @Override
    public ProductDTO activateProduct(String productId) {
        log.debug("Activating product: {}", productId);

        Product product = productRepository.findById(UUID.fromString(productId))
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));

        product.activate();
        Product updatedProduct = productRepository.save(product);

        return productMapper.toDto(updatedProduct);
    }

    @Override
    public ProductDTO deactivateProduct(String productId) {
        log.debug("Deactivating product: {}", productId);

        Product product = productRepository.findById(UUID.fromString(productId))
            .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + productId));

        product.deactivate();
        Product updatedProduct = productRepository.save(product);

        return productMapper.toDto(updatedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getInStockProducts() {
        log.debug("Fetching in-stock products");
        return productRepository.findInStockProducts().stream()
            .map(productMapper::toDto)
            .toList();
    }
}
