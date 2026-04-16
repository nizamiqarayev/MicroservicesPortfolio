package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.domain.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Inventory Reservations.
 */
@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {

    /**
     * Find reservation by order ID
     */
    Optional<InventoryReservation> findByOrderId(String orderId);

    /**
     * Find active reservations by inventory ID
     */
    List<InventoryReservation> findByInventoryIdAndStatus(UUID inventoryId, String status);

    /**
     * Find expired active reservations
     */
    @Query("SELECT r FROM InventoryReservation r WHERE r.status = 'ACTIVE' AND r.expiresAt < :now")
    List<InventoryReservation> findExpiredReservations(@Param("now") Instant now);

    /**
     * Count active reservations
     */
    long countByStatus(String status);

    /**
     * Delete reservations by order ID
     */
    void deleteByOrderId(String orderId);
}
