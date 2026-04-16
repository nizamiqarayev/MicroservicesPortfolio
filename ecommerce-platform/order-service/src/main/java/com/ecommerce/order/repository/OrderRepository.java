package com.ecommerce.order.repository;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for Order aggregate.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /**
     * Find order by order number
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * Find orders by customer ID
     */
    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);

    /**
     * Find orders by status
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Find orders by customer and status
     */
    Page<Order> findByCustomerIdAndStatus(UUID customerId, OrderStatus status, Pageable pageable);

    /**
     * Find pending orders
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' ORDER BY o.orderedAt ASC")
    List<Order> findPendingOrders();

    /**
     * Find orders by date range
     */
    @Query("SELECT o FROM Order o WHERE o.orderedAt BETWEEN :startDate AND :endDate")
    Page<Order> findByDateRange(@Param("startDate") Instant startDate, 
                                @Param("endDate") Instant endDate, 
                                Pageable pageable);

    /**
     * Find orders by customer and date range
     */
    @Query("SELECT o FROM Order o WHERE o.customerId = :customerId AND o.orderedAt BETWEEN :startDate AND :endDate")
    List<Order> findByCustomerAndDateRange(@Param("customerId") UUID customerId,
                                           @Param("startDate") Instant startDate,
                                           @Param("endDate") Instant endDate);

    /**
     * Count orders by status
     */
    long countByStatus(OrderStatus status);

    /**
     * Check if order number exists
     */
    boolean existsByOrderNumber(String orderNumber);

    /**
     * Find orders with failed payment
     */
    @Query("SELECT o FROM Order o WHERE o.paymentStatus = 'FAILED'")
    List<Order> findOrdersWithFailedPayment();

    /**
     * Find orders ready to ship (confirmed and paid)
     */
    @Query("SELECT o FROM Order o WHERE o.status = 'CONFIRMED' AND o.paymentStatus = 'COMPLETED'")
    List<Order> findOrdersReadyToShip();
}
