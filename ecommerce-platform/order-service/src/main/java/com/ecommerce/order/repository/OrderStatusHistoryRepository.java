package com.ecommerce.order.repository;

import com.ecommerce.order.domain.OrderStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Order Status History.
 */
@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, UUID> {

    /**
     * Find status history by order ID
     */
    Page<OrderStatusHistory> findByOrderId(UUID orderId, Pageable pageable);

    /**
     * Find all status changes for an order
     */
    List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(UUID orderId);

    /**
     * Delete history by order ID
     */
    void deleteByOrderId(UUID orderId);
}
