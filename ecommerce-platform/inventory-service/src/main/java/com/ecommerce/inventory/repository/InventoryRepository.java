package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.domain.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for Inventory.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    /**
     * Find inventory by product ID
     */
    Optional<Inventory> findByProductId(UUID productId);

    /**
     * Find inventory by SKU
     */
    Optional<Inventory> findByProductSku(String sku);

    /**
     * Find all low stock items
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityAvailable <= i.lowStockThreshold")
    List<Inventory> findLowStockItems();

    /**
     * Find all out of stock items
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityAvailable = 0")
    List<Inventory> findOutOfStockItems();

    /**
     * Find inventory with available stock
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantityAvailable >= :quantity")
    List<Inventory> findWithAvailableStock(@Param("quantity") int quantity);

    /**
     * Check if product exists in inventory
     */
    boolean existsByProductId(UUID productId);

    /**
     * Count low stock items
     */
    long countByQuantityAvailableLessThanEqual(int threshold);
}
