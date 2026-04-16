package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Inventory operations.
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Create inventory for a product
     * POST /api/inventory
     */
    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(@Valid @RequestBody CreateInventoryRequest request) {
        log.info("Creating inventory for product: {}", request.getProductId());
        InventoryResponse response = inventoryService.createInventory(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get inventory by product ID
     * GET /api/inventory/product/{productId}
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(@PathVariable String productId) {
        log.debug("Getting inventory for product: {}", productId);
        return inventoryService.getInventoryByProductId(productId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get inventory by SKU
     * GET /api/inventory/sku/{sku}
     */
    @GetMapping("/sku/{sku}")
    public ResponseEntity<InventoryResponse> getInventoryBySku(@PathVariable String sku) {
        log.debug("Getting inventory for SKU: {}", sku);
        return inventoryService.getInventoryBySku(sku)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all inventory with pagination
     * GET /api/inventory?page=0&size=20
     */
    @GetMapping
    public ResponseEntity<Page<InventoryResponse>> getAllInventory(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting all inventory with pagination: {}", pageable);
        return ResponseEntity.ok(inventoryService.getAllInventory(pageable));
    }

    /**
     * Restock product
     * POST /api/inventory/{productId}/restock
     */
    @PostMapping("/{productId}/restock")
    public ResponseEntity<InventoryResponse> restockProduct(
            @PathVariable String productId,
            @Valid @RequestBody RestockRequest request) {
        log.info("Restocking product {}: quantity={}", productId, request.getQuantity());
        return ResponseEntity.ok(inventoryService.restockProduct(productId, request));
    }

    /**
     * Reserve stock for order
     * POST /api/inventory/{productId}/reserve
     */
    @PostMapping("/{productId}/reserve")
    public ResponseEntity<InventoryResponse> reserveStock(
            @PathVariable String productId,
            @Valid @RequestBody ReserveStockRequest request) {
        log.info("Reserving stock for order {}: product={}", request.getOrderId(), productId);
        return ResponseEntity.ok(inventoryService.reserveStock(productId, request));
    }

    /**
     * Release reserved stock
     * POST /api/inventory/{productId}/release/{orderId}
     */
    @PostMapping("/{productId}/release/{orderId}")
    public ResponseEntity<InventoryResponse> releaseStock(
            @PathVariable String productId,
            @PathVariable String orderId) {
        log.info("Releasing reserved stock for order {}: product={}", orderId, productId);
        return ResponseEntity.ok(inventoryService.releaseStock(productId, orderId));
    }

    /**
     * Confirm reservation and sell
     * POST /api/inventory/{productId}/confirm/{orderId}
     */
    @PostMapping("/{productId}/confirm/{orderId}")
    public ResponseEntity<InventoryResponse> confirmReservation(
            @PathVariable String productId,
            @PathVariable String orderId) {
        log.info("Confirming reservation for order {}: product={}", orderId, productId);
        return ResponseEntity.ok(inventoryService.confirmReservation(productId, orderId));
    }

    /**
     * Adjust inventory manually
     * POST /api/inventory/{productId}/adjust?quantity=10&reason=Damaged
     */
    @PostMapping("/{productId}/adjust")
    public ResponseEntity<InventoryResponse> adjustInventory(
            @PathVariable String productId,
            @RequestParam int quantity,
            @RequestParam(defaultValue = "Manual adjustment") String reason,
            @RequestParam(defaultValue = "SYSTEM") String performedBy) {
        log.info("Adjusting inventory for product {}: quantity={}", productId, quantity);
        return ResponseEntity.ok(inventoryService.adjustInventory(productId, quantity, reason, performedBy));
    }

    /**
     * Get low stock items
     * GET /api/inventory/alerts/low-stock
     */
    @GetMapping("/alerts/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStockItems() {
        log.debug("Getting low stock items");
        return ResponseEntity.ok(inventoryService.getLowStockItems());
    }

    /**
     * Get out of stock items
     * GET /api/inventory/alerts/out-of-stock
     */
    @GetMapping("/alerts/out-of-stock")
    public ResponseEntity<List<InventoryResponse>> getOutOfStockItems() {
        log.debug("Getting out of stock items");
        return ResponseEntity.ok(inventoryService.getOutOfStockItems());
    }

    /**
     * Check stock availability
     * GET /api/inventory/{productId}/check?quantity=5
     */
    @GetMapping("/{productId}/check")
    public ResponseEntity<Boolean> checkStockAvailability(
            @PathVariable String productId,
            @RequestParam(defaultValue = "1") int quantity) {
        log.debug("Checking stock availability for product {}: quantity={}", productId, quantity);
        return ResponseEntity.ok(inventoryService.hasAvailableStock(productId, quantity));
    }

    /**
     * Get stock movements history
     * GET /api/inventory/{productId}/movements?page=0&size=20
     */
    @GetMapping("/{productId}/movements")
    public ResponseEntity<Page<StockMovementDTO>> getStockMovements(
            @PathVariable String productId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting stock movements for product: {}", productId);
        return ResponseEntity.ok(inventoryService.getStockMovements(productId, pageable));
    }
}
