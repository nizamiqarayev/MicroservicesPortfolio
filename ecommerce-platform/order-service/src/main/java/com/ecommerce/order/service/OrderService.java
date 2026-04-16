package com.ecommerce.order.service;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Service interface for Order operations.
 */
public interface OrderService {

    /**
     * Create a new order
     */
    OrderResponse createOrder(CreateOrderRequest request);

    /**
     * Get order by ID
     */
    Optional<OrderResponse> getOrderById(String orderId);

    /**
     * Get order by order number
     */
    Optional<OrderResponse> getOrderByOrderNumber(String orderNumber);

    /**
     * Get orders by customer ID
     */
    Page<OrderResponse> getOrdersByCustomerId(String customerId, Pageable pageable);

    /**
     * Get all orders with pagination
     */
    Page<OrderResponse> getAllOrders(Pageable pageable);

    /**
     * Get orders by status
     */
    Page<OrderResponse> getOrdersByStatus(String status, Pageable pageable);

    /**
     * Confirm an order
     */
    OrderResponse confirmOrder(String orderId);

    /**
     * Process an order
     */
    OrderResponse processOrder(String orderId);

    /**
     * Ship an order
     */
    OrderResponse shipOrder(String orderId);

    /**
     * Deliver an order
     */
    OrderResponse deliverOrder(String orderId);

    /**
     * Cancel an order
     */
    OrderResponse cancelOrder(String orderId, String reason);

    /**
     * Update payment status
     */
    OrderResponse updatePaymentStatus(String orderId, String paymentStatus, String transactionId);

    /**
     * Get pending orders
     */
    Page<OrderResponse> getPendingOrders(Pageable pageable);

    /**
     * Get orders ready to ship
     */
    Page<OrderResponse> getOrdersReadyToShip(Pageable pageable);
}
