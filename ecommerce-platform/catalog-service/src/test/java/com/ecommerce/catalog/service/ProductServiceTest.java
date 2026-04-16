package com.ecommerce.catalog.service;

import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.dto.ProductDTO;
import com.ecommerce.catalog.exception.DuplicateProductException;
import com.ecommerce.catalog.exception.ProductNotFoundException;
import com.ecommerce.catalog.mapper.ProductMapper;
import com.ecommerce.catalog.mapper.CategoryMapper;
import com.ecommerce.catalog.repository.ProductRepository;
import com.ecommerce.catalog.repository.CategoryRepository;
import com.ecommerce.catalog.service.impl.ProductServiceImpl;
import com.ecommerce.catalog.event.ProductEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProductServiceImpl.
 * 
 * Following TDD principles - tests drive the implementation.
 * Focus on testing business logic in isolation.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ProductEventPublisher eventPublisher;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(
            productRepository,
            categoryRepository,
            productMapper,
            categoryMapper,
            eventPublisher
        );
    }

    @Test
    @DisplayName("Should create product successfully")
    void testCreateProduct_Success() {
        // Given
        ProductDTO productDTO = ProductDTO.builder()
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        Product product = Product.builder()
            .id(UUID.randomUUID().toString())
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        when(productRepository.existsBySku("TEST-001")).thenReturn(false);
        when(productMapper.toEntity(productDTO)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(productDTO);

        // When
        ProductDTO result = productService.createProduct(productDTO);

        // Then
        assertNotNull(result);
        assertEquals("Test Product", result.getName());
        assertEquals("TEST-001", result.getSku());
        verify(productRepository).save(product);
        verify(eventPublisher).publishProductCreated(product);
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate product")
    void testCreateProduct_DuplicateSku() {
        // Given
        ProductDTO productDTO = ProductDTO.builder()
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        when(productRepository.existsBySku("TEST-001")).thenReturn(true);

        // When & Then
        assertThrows(DuplicateProductException.class, () -> {
            productService.createProduct(productDTO);
        });
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update product successfully")
    void testUpdateProduct_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        ProductDTO productDTO = ProductDTO.builder()
            .name("Updated Product")
            .sku("TEST-001")
            .price(new BigDecimal("149.99"))
            .build();

        Product existingProduct = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        Product updatedProduct = Product.builder()
            .id(productId)
            .name("Updated Product")
            .sku("TEST-001")
            .price(new BigDecimal("149.99"))
            .build();

        when(productRepository.findById(UUID.fromString(productId))).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsBySku("TEST-001")).thenReturn(false);
        when(productMapper.partialUpdate(eq(existingProduct), eq(productDTO))).thenReturn(updatedProduct);
        when(productRepository.save(updatedProduct)).thenReturn(updatedProduct);
        when(productMapper.toDto(updatedProduct)).thenReturn(productDTO);

        // When
        ProductDTO result = productService.updateProduct(productId, productDTO);

        // Then
        assertNotNull(result);
        assertEquals("Updated Product", result.getName());
        assertEquals(new BigDecimal("149.99"), result.getPrice());
        verify(productRepository).save(updatedProduct);
        verify(eventPublisher).publishProductUpdated(updatedProduct);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent product")
    void testUpdateProduct_NotFound() {
        // Given
        String productId = UUID.randomUUID().toString();
        ProductDTO productDTO = ProductDTO.builder()
            .name("Updated Product")
            .sku("TEST-001")
            .price(new BigDecimal("149.99"))
            .build();

        when(productRepository.findById(any())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.updateProduct(productId, productDTO);
        });
    }

    @Test
    @DisplayName("Should get product by ID successfully")
    void testGetProductById_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        Product product = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        ProductDTO productDTO = ProductDTO.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        when(productRepository.findById(UUID.fromString(productId))).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(productDTO);

        // When
        Optional<ProductDTO> result = productService.getProductById(productId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(productId, result.get().getId());
        assertEquals("Test Product", result.get().getName());
    }

    @Test
    @DisplayName("Should return empty when product not found by ID")
    void testGetProductById_NotFound() {
        // Given
        String productId = UUID.randomUUID().toString();
        when(productRepository.findById(any())).thenReturn(Optional.empty());

        // When
        Optional<ProductDTO> result = productService.getProductById(productId);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should get all products with pagination")
    void testGetAllProducts_Success() {
        // Given
        List<Product> products = List.of(
            Product.builder().id(UUID.randomUUID().toString()).name("Product 1").sku("TEST-001").price(new BigDecimal("99.99")).build(),
            Product.builder().id(UUID.randomUUID().toString()).name("Product 2").sku("TEST-002").price(new BigDecimal("149.99")).build()
        );

        Page<Product> productPage = new PageImpl<>(products, PageRequest.of(0, 20), products.size());

        List<ProductDTO> productDTOs = products.stream()
            .map(p -> ProductDTO.builder().id(p.getId()).name(p.getName()).sku(p.getSku()).price(p.getPrice()).build())
            .toList();

        Page<ProductDTO> expectedPage = new PageImpl<>(productDTOs, PageRequest.of(0, 20), products.size());

        when(productRepository.findAll(any())).thenReturn(productPage);
        when(productMapper.toDto(products.get(0))).thenReturn(productDTOs.get(0));
        when(productMapper.toDto(products.get(1))).thenReturn(productDTOs.get(1));

        // When
        Page<ProductDTO> result = productService.getAllProducts(PageRequest.of(0, 20));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Product 1", result.getContent().get(0).getName());
    }

    @Test
    @DisplayName("Should update product price successfully")
    void testUpdatePrice_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        BigDecimal newPrice = new BigDecimal("199.99");

        Product product = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        Product updatedProduct = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(newPrice)
            .build();

        ProductDTO productDTO = ProductDTO.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(newPrice)
            .build();

        when(productRepository.findById(UUID.fromString(productId))).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(updatedProduct);
        when(productMapper.toDto(updatedProduct)).thenReturn(productDTO);

        // When
        ProductDTO result = productService.updatePrice(productId, newPrice);

        // Then
        assertNotNull(result);
        assertEquals(newPrice, result.getPrice());
        verify(eventPublisher).publishPriceChanged(updatedProduct);
    }

    @Test
    @DisplayName("Should throw exception when updating price with negative value")
    void testUpdatePrice_NegativePrice() {
        // Given
        String productId = UUID.randomUUID().toString();
        BigDecimal negativePrice = new BigDecimal("-10.00");

        Product product = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        when(productRepository.findById(UUID.fromString(productId))).thenReturn(Optional.of(product));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            productService.updatePrice(productId, negativePrice);
        });
    }

    @Test
    @DisplayName("Should activate product successfully")
    void testActivateProduct_Success() {
        // Given
        String productId = UUID.randomUUID().toString();

        Product product = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .isActive(false)
            .build();

        Product activatedProduct = Product.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .isActive(true)
            .build();

        ProductDTO productDTO = ProductDTO.builder()
            .id(productId)
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .isActive(true)
            .build();

        when(productRepository.findById(UUID.fromString(productId))).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(activatedProduct);
        when(productMapper.toDto(activatedProduct)).thenReturn(productDTO);

        // When
        ProductDTO result = productService.activateProduct(productId);

        // Then
        assertNotNull(result);
        assertTrue(result.getIsActive());
    }

    @Test
    @DisplayName("Should get in-stock products")
    void testGetInStockProducts_Success() {
        // Given
        List<Product> inStockProducts = List.of(
            Product.builder().id(UUID.randomUUID().toString()).name("Product 1").sku("TEST-001").price(new BigDecimal("99.99")).stockQuantity(10).build(),
            Product.builder().id(UUID.randomUUID().toString()).name("Product 2").sku("TEST-002").price(new BigDecimal("149.99")).stockQuantity(5).build()
        );

        List<ProductDTO> productDTOs = inStockProducts.stream()
            .map(p -> ProductDTO.builder().id(p.getId()).name(p.getName()).sku(p.getSku()).price(p.getPrice()).stockQuantity(p.getStockQuantity()).build())
            .toList();

        when(productRepository.findInStockProducts()).thenReturn(inStockProducts);
        when(productMapper.toDto(inStockProducts.get(0))).thenReturn(productDTOs.get(0));
        when(productMapper.toDto(inStockProducts.get(1))).thenReturn(productDTOs.get(1));

        // When
        List<ProductDTO> result = productService.getInStockProducts();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getStockQuantity() > 0));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void testDeleteProduct_Success() {
        // Given
        String productId = UUID.randomUUID().toString();

        when(productRepository.existsById(UUID.fromString(productId))).thenReturn(true);
        doNothing().when(productRepository).deleteById(UUID.fromString(productId));

        // When
        productService.deleteProduct(productId);

        // Then
        verify(productRepository).deleteById(UUID.fromString(productId));
        verify(eventPublisher).publishProductDeleted(productId);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent product")
    void testDeleteProduct_NotFound() {
        // Given
        String productId = UUID.randomUUID().toString();
        when(productRepository.existsById(UUID.fromString(productId))).thenReturn(false);

        // When & Then
        assertThrows(ProductNotFoundException.class, () -> {
            productService.deleteProduct(productId);
        });
    }
}
