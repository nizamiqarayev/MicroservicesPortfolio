package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.domain.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Repository for Stock Movement history.
 */
@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    /**
     * Find movements by inventory ID
     */
    Page<StockMovement> findByInventoryId(UUID inventoryId, Pageable pageable);

    /**
     * Find movements by reference (order, etc.)
     */
    List<StockMovement> findByReferenceIdAndReferenceType(String referenceId, String referenceType);

    /**
     * Find movements by date range
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.createdAt BETWEEN :startDate AND :endDate")
    Page<StockMovement> findByDateRange(@Param("startDate") Instant startDate, 
                                       @Param("endDate") Instant endDate, 
                                       Pageable pageable);

    /**
     * Find movements by type
     */
    Page<StockMovement> findByMovementType(String movementType, Pageable pageable);

    /**
     * Delete movements by inventory ID
     */
    void deleteByInventoryId(UUID inventoryId);
}
