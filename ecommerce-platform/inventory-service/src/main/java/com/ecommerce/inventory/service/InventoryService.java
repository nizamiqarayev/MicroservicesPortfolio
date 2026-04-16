package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Inventory operations.
 */
public interface InventoryService {

    /**
     * Create inventory for a product
     */
    InventoryResponse createInventory(CreateInventoryRequest request);

    /**
     * Get inventory by product ID
     */
    Optional<InventoryResponse> getInventoryByProductId(String productId);

    /**
     * Get inventory by SKU
     */
    Optional<InventoryResponse> getInventoryBySku(String sku);

    /**
     * Get all inventory with pagination
     */
    Page<InventoryResponse> getAllInventory(Pageable pageable);

    /**
     * Restock product
     */
    InventoryResponse restockProduct(String productId, RestockRequest request);

    /**
     * Reserve stock for order
     */
    InventoryResponse reserveStock(String productId, ReserveStockRequest request);

    /**
     * Release reserved stock
     */
    InventoryResponse releaseStock(String productId, String orderId);

    /**
     * Confirm reservation and sell
     */
    InventoryResponse confirmReservation(String productId, String orderId);

    /**
     * Adjust inventory manually
     */
    InventoryResponse adjustInventory(String productId, int quantity, String reason, String performedBy);

    /**
     * Get low stock items
     */
    List<InventoryResponse> getLowStockItems();

    /**
     * Get out of stock items
     */
    List<InventoryResponse> getOutOfStockItems();

    /**
     * Check if product has available stock
     */
    boolean hasAvailableStock(String productId, int quantity);

    /**
     * Get stock movements history
     */
    Page<StockMovementDTO> getStockMovements(String productId, Pageable pageable);
}
