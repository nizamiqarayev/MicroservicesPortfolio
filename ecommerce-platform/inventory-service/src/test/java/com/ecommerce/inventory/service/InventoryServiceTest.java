package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.Inventory;
import com.ecommerce.inventory.dto.CreateInventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.dto.ReserveStockRequest;
import com.ecommerce.inventory.dto.RestockRequest;
import com.ecommerce.inventory.exception.InventoryNotFoundException;
import com.ecommerce.inventory.mapper.InventoryMapper;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.InventoryReservationRepository;
import com.ecommerce.inventory.repository.StockMovementRepository;
import com.ecommerce.inventory.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InventoryServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryService Unit Tests")
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryReservationRepository reservationRepository;

    @Mock
    private StockMovementRepository movementRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryServiceImpl(
            inventoryRepository,
            reservationRepository,
            movementRepository,
            inventoryMapper
        );
    }

    @Test
    @DisplayName("Should create inventory successfully")
    void testCreateInventory_Success() {
        // Given
        CreateInventoryRequest request = CreateInventoryRequest.builder()
            .productId(UUID.randomUUID().toString())
            .productName("Test Product")
            .productSku("TEST-001")
            .quantityAvailable(100)
            .lowStockThreshold(10)
            .reorderPoint(20)
            .build();

        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(request.getProductId())
            .productName("Test Product")
            .productSku("TEST-001")
            .quantityAvailable(100)
            .quantityTotal(100)
            .quantityReserved(0)
            .build();

        InventoryResponse response = InventoryResponse.builder()
            .productId(request.getProductId())
            .quantityAvailable(100)
            .build();

        when(inventoryRepository.existsByProductId(any())).thenReturn(false);
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);
        when(inventoryMapper.toResponse(inventory)).thenReturn(response);

        // When
        InventoryResponse result = inventoryService.createInventory(request);

        // Then
        assertNotNull(result);
        assertEquals(100, result.getQuantityAvailable());
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    @DisplayName("Should throw exception when creating duplicate inventory")
    void testCreateInventory_Duplicate() {
        // Given
        CreateInventoryRequest request = CreateInventoryRequest.builder()
            .productId(UUID.randomUUID().toString())
            .productName("Test Product")
            .productSku("TEST-001")
            .build();

        when(inventoryRepository.existsByProductId(any())).thenReturn(true);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            inventoryService.createInventory(request);
        });
    }

    @Test
    @DisplayName("Should get inventory by product ID successfully")
    void testGetInventoryByProductId_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(productId)
            .productName("Test Product")
            .productSku("TEST-001")
            .quantityAvailable(50)
            .build();

        InventoryResponse response = InventoryResponse.builder()
            .productId(productId)
            .quantityAvailable(50)
            .build();

        when(inventoryRepository.findByProductId(UUID.fromString(productId)))
            .thenReturn(Optional.of(inventory));
        when(inventoryMapper.toResponse(inventory)).thenReturn(response);

        // When
        Optional<InventoryResponse> result = inventoryService.getInventoryByProductId(productId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(50, result.get().getQuantityAvailable());
    }

    @Test
    @DisplayName("Should return empty when inventory not found")
    void testGetInventoryByProductId_NotFound() {
        // Given
        String productId = UUID.randomUUID().toString();
        when(inventoryRepository.findByProductId(any())).thenReturn(Optional.empty());

        // When
        Optional<InventoryResponse> result = inventoryService.getInventoryByProductId(productId);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should restock product successfully")
    void testRestockProduct_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        RestockRequest request = RestockRequest.builder()
            .quantity(50)
            .reason("Regular restock")
            .performedBy("admin")
            .build();

        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(productId)
            .quantityAvailable(100)
            .quantityTotal(100)
            .quantityReserved(0)
            .build();

        Inventory restockedInventory = Inventory.builder()
            .id(inventory.getId())
            .productId(productId)
            .quantityAvailable(150)
            .quantityTotal(150)
            .quantityReserved(0)
            .build();

        InventoryResponse response = InventoryResponse.builder()
            .productId(productId)
            .quantityAvailable(150)
            .build();

        when(inventoryRepository.findByProductId(UUID.fromString(productId)))
            .thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(inventory)).thenReturn(restockedInventory);
        when(inventoryMapper.toResponse(restockedInventory)).thenReturn(response);

        // When
        InventoryResponse result = inventoryService.restockProduct(productId, request);

        // Then
        assertNotNull(result);
        assertEquals(150, result.getQuantityAvailable());
        verify(movementRepository).save(any());
    }

    @Test
    @DisplayName("Should reserve stock successfully")
    void testReserveStock_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        ReserveStockRequest request = ReserveStockRequest.builder()
            .orderId(UUID.randomUUID().toString())
            .orderNumber("ORD-123")
            .quantity(10)
            .build();

        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(productId)
            .quantityAvailable(100)
            .quantityTotal(100)
            .quantityReserved(0)
            .build();

        Inventory reservedInventory = Inventory.builder()
            .id(inventory.getId())
            .productId(productId)
            .quantityAvailable(90)
            .quantityTotal(100)
            .quantityReserved(10)
            .build();

        InventoryResponse response = InventoryResponse.builder()
            .productId(productId)
            .quantityAvailable(90)
            .quantityReserved(10)
            .build();

        when(inventoryRepository.findByProductId(UUID.fromString(productId)))
            .thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(inventory)).thenReturn(reservedInventory);
        when(inventoryMapper.toResponse(reservedInventory)).thenReturn(response);

        // When
        InventoryResponse result = inventoryService.reserveStock(productId, request);

        // Then
        assertNotNull(result);
        assertEquals(90, result.getQuantityAvailable());
        assertEquals(10, result.getQuantityReserved());
        verify(reservationRepository).save(any());
        verify(movementRepository).save(any());
    }

    @Test
    @DisplayName("Should throw exception when reserving more than available")
    void testReserveStock_InsufficientStock() {
        // Given
        String productId = UUID.randomUUID().toString();
        ReserveStockRequest request = ReserveStockRequest.builder()
            .orderId(UUID.randomUUID().toString())
            .orderNumber("ORD-123")
            .quantity(200)
            .build();

        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(productId)
            .quantityAvailable(100)
            .quantityTotal(100)
            .quantityReserved(0)
            .build();

        when(inventoryRepository.findByProductId(UUID.fromString(productId)))
            .thenReturn(Optional.of(inventory));

        // When & Then
        assertThrows(com.ecommerce.inventory.domain.InsufficientStockException.class, () -> {
            inventoryService.reserveStock(productId, request);
        });
    }

    @Test
    @DisplayName("Should check stock availability correctly")
    void testHasAvailableStock_Success() {
        // Given
        String productId = UUID.randomUUID().toString();
        Inventory inventory = Inventory.builder()
            .id(UUID.randomUUID().toString())
            .productId(productId)
            .quantityAvailable(50)
            .build();

        when(inventoryRepository.findByProductId(UUID.fromString(productId)))
            .thenReturn(Optional.of(inventory));

        // When & Then
        assertTrue(inventoryService.hasAvailableStock(productId, 50));
        assertTrue(inventoryService.hasAvailableStock(productId, 40));
        assertFalse(inventoryService.hasAvailableStock(productId, 51));
    }

    @Test
    @DisplayName("Should throw exception when restocking non-existent product")
    void testRestockProduct_NotFound() {
        // Given
        String productId = UUID.randomUUID().toString();
        RestockRequest request = RestockRequest.builder()
            .quantity(50)
            .build();

        when(inventoryRepository.findByProductId(any())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(InventoryNotFoundException.class, () -> {
            inventoryService.restockProduct(productId, request);
        });
    }
}
