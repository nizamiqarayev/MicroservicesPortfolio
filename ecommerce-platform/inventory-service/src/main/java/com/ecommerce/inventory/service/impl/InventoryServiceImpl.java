package com.ecommerce.inventory.service.impl;

import com.ecommerce.inventory.domain.*;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.exception.InventoryNotFoundException;
import com.ecommerce.inventory.mapper.InventoryMapper;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.InventoryReservationRepository;
import com.ecommerce.inventory.repository.StockMovementRepository;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of InventoryService.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final StockMovementRepository movementRepository;
    private final InventoryMapper inventoryMapper;

    @Override
    public InventoryResponse createInventory(CreateInventoryRequest request) {
        log.info("Creating inventory for product: {}", request.getProductId());

        UUID productId = UUID.fromString(request.getProductId());
        
        if (inventoryRepository.existsByProductId(productId)) {
            throw new IllegalArgumentException("Inventory already exists for product: " + productId);
        }

        Inventory inventory = Inventory.builder()
            .productId(request.getProductId())
            .productName(request.getProductName())
            .productSku(request.getProductSku())
            .quantityAvailable(request.getQuantityAvailable())
            .quantityTotal(request.getQuantityAvailable())
            .quantityReserved(0)
            .lowStockThreshold(request.getLowStockThreshold())
            .reorderPoint(request.getReorderPoint())
            .warehouseLocation(request.getWarehouseLocation())
            .build();

        Inventory saved = inventoryRepository.save(inventory);
        log.info("Created inventory for product {} with quantity: {}", saved.getProductSku(), saved.getQuantityAvailable());

        return inventoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InventoryResponse> getInventoryByProductId(String productId) {
        return inventoryRepository.findByProductId(UUID.fromString(productId))
            .map(inventoryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InventoryResponse> getInventoryBySku(String sku) {
        return inventoryRepository.findByProductSku(sku)
            .map(inventoryMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryResponse> getAllInventory(Pageable pageable) {
        return inventoryRepository.findAll(pageable)
            .map(inventoryMapper::toResponse);
    }

    @Override
    public InventoryResponse restockProduct(String productId, RestockRequest request) {
        log.info("Restocking product {}: quantity={}", productId, request.getQuantity());

        Inventory inventory = inventoryRepository.findByProductId(UUID.fromString(productId))
            .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        int quantityBefore = inventory.getQuantityTotal();
        inventory.restock(request.getQuantity());
        int quantityAfter = inventory.getQuantityTotal();

        Inventory saved = inventoryRepository.save(inventory);

        // Record movement
        recordMovement(saved, MovementType.RESTOCK, request.getQuantity(), 
            quantityBefore, quantityAfter, null, null, request.getReason(), request.getPerformedBy());

        return inventoryMapper.toResponse(saved);
    }

    @Override
    public InventoryResponse reserveStock(String productId, ReserveStockRequest request) {
        log.info("Reserving stock for order {}: product={}, quantity={}", 
            request.getOrderId(), productId, request.getQuantity());

        Inventory inventory = inventoryRepository.findByProductId(UUID.fromString(productId))
            .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        int quantityBefore = inventory.getQuantityAvailable();
        inventory.reserve(request.getQuantity());
        int quantityAfter = inventory.getQuantityAvailable();

        Inventory saved = inventoryRepository.save(inventory);

        // Create reservation
        InventoryReservation reservation = InventoryReservation.builder()
            .inventory(saved)
            .orderId(request.getOrderId())
            .orderNumber(request.getOrderNumber())
            .quantity(request.getQuantity())
            .status("ACTIVE")
            .expiresAt(Instant.now().plusSeconds(86400)) // 24 hours
            .build();
        reservationRepository.save(reservation);

        // Record movement
        recordMovement(saved, MovementType.RESERVATION, request.getQuantity(),
            quantityBefore, quantityAfter, request.getOrderId(), "ORDER", "Reserved for order");

        return inventoryMapper.toResponse(saved);
    }

    @Override
    public InventoryResponse releaseStock(String productId, String orderId) {
        log.info("Releasing reserved stock for order {}: product={}", orderId, productId);

        Inventory inventory = inventoryRepository.findByProductId(UUID.fromString(productId))
            .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        InventoryReservation reservation = reservationRepository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException("No reservation found for order: " + orderId));

        int quantityBefore = inventory.getQuantityAvailable();
        inventory.release(reservation.getQuantity());
        int quantityAfter = inventory.getQuantityAvailable();

        reservation.cancel();
        reservationRepository.save(reservation);

        Inventory saved = inventoryRepository.save(inventory);

        // Record movement
        recordMovement(saved, MovementType.RELEASE, reservation.getQuantity(),
            quantityBefore, quantityAfter, orderId, "ORDER", "Reservation cancelled");

        return inventoryMapper.toResponse(saved);
    }

    @Override
    public InventoryResponse confirmReservation(String productId, String orderId) {
        log.info("Confirming reservation for order {}: product={}", orderId, productId);

        Inventory inventory = inventoryRepository.findByProductId(UUID.fromString(productId))
            .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        InventoryReservation reservation = reservationRepository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalArgumentException("No reservation found for order: " + orderId));

        int quantityBefore = inventory.getQuantityTotal();
        inventory.sell(reservation.getQuantity());
        int quantityAfter = inventory.getQuantityTotal();

        reservation.confirm();
        reservationRepository.save(reservation);

        Inventory saved = inventoryRepository.save(inventory);

        // Record movement
        recordMovement(saved, MovementType.SALE, reservation.getQuantity(),
            quantityBefore, quantityAfter, orderId, "ORDER", "Order confirmed and sold");

        return inventoryMapper.toResponse(saved);
    }

    @Override
    public InventoryResponse adjustInventory(String productId, int quantity, String reason, String performedBy) {
        log.info("Adjusting inventory for product {}: quantity={}, reason={}", productId, quantity, reason);

        Inventory inventory = inventoryRepository.findByProductId(UUID.fromString(productId))
            .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        int quantityBefore = inventory.getQuantityTotal();
        inventory.adjust(quantity, reason);
        int quantityAfter = inventory.getQuantityTotal();

        Inventory saved = inventoryRepository.save(inventory);

        // Record movement
        recordMovement(saved, MovementType.ADJUSTMENT, quantity,
            quantityBefore, quantityAfter, null, null, reason, performedBy);

        return inventoryMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockItems() {
        return inventoryRepository.findLowStockItems().stream()
            .map(inventoryMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getOutOfStockItems() {
        return inventoryRepository.findOutOfStockItems().stream()
            .map(inventoryMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAvailableStock(String productId, int quantity) {
        return inventoryRepository.findByProductId(UUID.fromString(productId))
            .map(inventory -> inventory.hasAvailableStock(quantity))
            .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockMovementDTO> getStockMovements(String productId, Pageable pageable) {
        UUID id = UUID.fromString(productId);
        return inventoryRepository.findByProductId(id)
            .map(inventory -> {
                Page<StockMovement> movements = movementRepository.findByInventoryId(inventory.getId(), pageable);
                return new PageImpl<>(
                    movements.getContent().stream()
                        .map(this::toMovementDTO)
                        .toList(),
                    pageable,
                    movements.getTotalElements()
                );
            })
            .orElse(new PageImpl<>(List.of(), pageable, 0));
    }

    private void recordMovement(Inventory inventory, MovementType type, int quantity,
                               int before, int after, String referenceId, String referenceType,
                               String reason, String performedBy) {
        StockMovement movement = StockMovement.builder()
            .inventory(inventory)
            .movementType(type)
            .quantity(quantity)
            .quantityBefore(before)
            .quantityAfter(after)
            .referenceId(referenceId)
            .referenceType(referenceType)
            .reason(reason)
            .performedBy(performedBy)
            .build();
        movementRepository.save(movement);
    }

    private StockMovementDTO toMovementDTO(StockMovement movement) {
        return StockMovementDTO.builder()
            .id(movement.getId())
            .movementType(movement.getMovementType().name())
            .quantity(movement.getQuantity())
            .quantityBefore(movement.getQuantityBefore())
            .quantityAfter(movement.getQuantityAfter())
            .reason(movement.getReason())
            .createdAt(movement.getCreatedAt())
            .build();
    }
}
