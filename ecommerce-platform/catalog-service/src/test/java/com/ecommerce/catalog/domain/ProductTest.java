package com.ecommerce.catalog.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Product domain entity.
 * 
 * Testing business logic encapsulated in the domain model.
 * Following DDD principles - rich domain model with behavior.
 */
@DisplayName("Product Domain Tests")
class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .stockQuantity(10)
            .isActive(true)
            .build();
    }

    @Test
    @DisplayName("Should update price successfully")
    void testUpdatePrice_Success() {
        // Given
        BigDecimal newPrice = new BigDecimal("149.99");

        // When
        product.updatePrice(newPrice);

        // Then
        assertEquals(newPrice, product.getPrice());
        assertNotNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception when updating price with negative value")
    void testUpdatePrice_NegativePrice() {
        // Given
        BigDecimal negativePrice = new BigDecimal("-10.00");

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.updatePrice(negativePrice)
        );
        assertEquals("Price cannot be negative", exception.getMessage());
    }

    @Test
    @DisplayName("Should update stock quantity successfully")
    void testUpdateStockQuantity_Success() {
        // Given
        int newQuantity = 25;

        // When
        product.updateStockQuantity(newQuantity);

        // Then
        assertEquals(newQuantity, product.getStockQuantity());
        assertNotNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception when updating stock with negative value")
    void testUpdateStockQuantity_NegativeQuantity() {
        // Given
        int negativeQuantity = -5;

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.updateStockQuantity(negativeQuantity)
        );
        assertEquals("Stock quantity cannot be negative", exception.getMessage());
    }

    @Test
    @DisplayName("Should activate product")
    void testActivate_Success() {
        // Given
        product.deactivate();
        assertFalse(product.getIsActive());

        // When
        product.activate();

        // Then
        assertTrue(product.getIsActive());
        assertNotNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should deactivate product")
    void testDeactivate_Success() {
        // When
        product.deactivate();

        // Then
        assertFalse(product.getIsActive());
        assertNotNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should return true when product is in stock")
    void testIsInStock_WhenStockAvailable() {
        // Given
        product.updateStockQuantity(10);

        // When & Then
        assertTrue(product.isInStock());
    }

    @Test
    @DisplayName("Should return false when product is out of stock")
    void testIsInStock_WhenNoStock() {
        // Given
        product.updateStockQuantity(0);

        // When & Then
        assertFalse(product.isInStock());
    }

    @Test
    @DisplayName("Should add tag successfully")
    void testAddTag_Success() {
        // Given
        String tag = "Electronics";

        // When
        product.addTag(tag);

        // Then
        assertTrue(product.getTags().contains("electronics"));
        assertNotNull(product.getUpdatedAt());
    }

    @Test
    @DisplayName("Should normalize tag to lowercase")
    void testAddTag_NormalizeToLowercase() {
        // Given
        String tag = "ELECTRONICS";

        // When
        product.addTag(tag);

        // Then
        assertTrue(product.getTags().contains("electronics"));
        assertFalse(product.getTags().contains("ELECTRONICS"));
    }

    @Test
    @DisplayName("Should remove tag successfully")
    void testRemoveTag_Success() {
        // Given
        product.addTag("Electronics");
        product.addTag("Sale");
        assertTrue(product.getTags().contains("electronics"));

        // When
        product.removeTag("Electronics");

        // Then
        assertFalse(product.getTags().contains("electronics"));
        assertTrue(product.getTags().contains("sale"));
    }

    @Test
    @DisplayName("Should handle duplicate tags")
    void testAddTag_DuplicateTags() {
        // Given
        product.addTag("Electronics");
        int initialSize = product.getTags().size();

        // When
        product.addTag("Electronics");

        // Then
        assertEquals(initialSize, product.getTags().size());
    }

    @Test
    @DisplayName("Should initialize default values on persist")
    void testPrePersist_Initialization() {
        // Given
        Product newProduct = Product.builder()
            .name("New Product")
            .sku("NEW-001")
            .price(new BigDecimal("49.99"))
            .build();

        // When - simulate JPA persist
        newProduct.onCreate();

        // Then
        assertNotNull(newProduct.getCreatedAt());
        assertNotNull(newProduct.getUpdatedAt());
        assertEquals("USD", newProduct.getCurrency());
        assertTrue(newProduct.getIsActive());
        assertEquals(0, newProduct.getStockQuantity());
    }

    @Test
    @DisplayName("Should update timestamp on update")
    void testPreUpdate_Timestamp() {
        // Given
        var beforeUpdate = product.getUpdatedAt();

        // When - simulate JPA update
        try {
            Thread.sleep(10); // Ensure time difference
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        product.onUpdate();

        // Then
        assertNotNull(product.getUpdatedAt());
        assertTrue(product.getUpdatedAt().isAfter(beforeUpdate));
    }
}
