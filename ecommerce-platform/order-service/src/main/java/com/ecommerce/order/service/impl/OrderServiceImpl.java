package com.ecommerce.order.service.impl;

import com.ecommerce.order.domain.*;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderItemRequest;
import com.ecommerce.order.dto.OrderItemResponse;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.exception.InvalidOrderStatusException;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.OrderStatusHistoryRepository;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.event.OrderEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of OrderService.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final OrderMapper orderMapper;
    private final OrderEventPublisher eventPublisher;

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        // Create order
        Order order = Order.builder()
            .customerId(request.getCustomerId())
            .customerEmail(request.getCustomerEmail())
            .customerName(request.getCustomerName())
            .shippingAddressLine1(request.getShippingAddressLine1())
            .shippingAddressLine2(request.getShippingAddressLine2())
            .shippingCity(request.getShippingCity())
            .shippingState(request.getShippingState())
            .shippingPostalCode(request.getShippingPostalCode())
            .shippingCountry(request.getShippingCountry())
            .billingAddressLine1(request.getBillingAddressLine1())
            .billingCity(request.getBillingCity())
            .billingState(request.getBillingState())
            .billingPostalCode(request.getBillingPostalCode())
            .billingCountry(request.getBillingCountry())
            .paymentMethod(request.getPaymentMethod())
            .notes(request.getNotes())
            .shippingAmount(request.getShippingAmount() != null ? request.getShippingAmount() : java.math.BigDecimal.ZERO)
            .discountAmount(request.getDiscountAmount() != null ? request.getDiscountAmount() : java.math.BigDecimal.ZERO)
            .build();

        // Add items
        for (OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = OrderItem.builder()
                .productId(itemRequest.getProductId())
                .productName(itemRequest.getProductName())
                .productSku(itemRequest.getProductSku())
                .quantity(itemRequest.getQuantity())
                .unitPrice(itemRequest.getUnitPrice())
                .taxRate(itemRequest.getTaxRate() != null ? itemRequest.getTaxRate() : java.math.BigDecimal.ZERO)
                .discountAmount(itemRequest.getDiscountAmount() != null ? itemRequest.getDiscountAmount() : java.math.BigDecimal.ZERO)
                .build();
            order.addItem(item);
        }

        Order savedOrder = orderRepository.save(order);
        log.info("Created order with number: {}", savedOrder.getOrderNumber());

        // Publish event
        eventPublisher.publishOrderCreated(savedOrder);

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderResponse> getOrderById(String orderId) {
        return orderRepository.findById(UUID.fromString(orderId))
            .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderResponse> getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
            .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByCustomerId(String customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(UUID.fromString(customerId), pageable)
            .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
            .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByStatus(String status, Pageable pageable) {
        OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
        return orderRepository.findByStatus(orderStatus, pageable)
            .map(orderMapper::toResponse);
    }

    @Override
    public OrderResponse confirmOrder(String orderId) {
        log.info("Confirming order: {}", orderId);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        order.confirm();
        Order savedOrder = orderRepository.save(order);

        // Record status change
        recordStatusChange(order, OrderStatus.PENDING, OrderStatus.CONFIRMED, "Order confirmed", "SYSTEM");

        // Publish event
        eventPublisher.publishOrderConfirmed(savedOrder);

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse processOrder(String orderId) {
        log.info("Processing order: {}", orderId);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        order.process();
        Order savedOrder = orderRepository.save(order);

        recordStatusChange(order, OrderStatus.CONFIRMED, OrderStatus.PROCESSING, "Order processing", "SYSTEM");

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse shipOrder(String orderId) {
        log.info("Shipping order: {}", orderId);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        order.ship();
        Order savedOrder = orderRepository.save(order);

        recordStatusChange(order, OrderStatus.PROCESSING, OrderStatus.SHIPPED, "Order shipped", "SYSTEM");

        // Publish event
        eventPublisher.publishOrderShipped(savedOrder);

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse deliverOrder(String orderId) {
        log.info("Delivering order: {}", orderId);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        order.deliver();
        Order savedOrder = orderRepository.save(order);

        recordStatusChange(order, OrderStatus.SHIPPED, OrderStatus.DELIVERED, "Order delivered", "SYSTEM");

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse cancelOrder(String orderId, String reason) {
        log.info("Cancelling order: {} with reason: {}", orderId, reason);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        OrderStatus previousStatus = order.getStatus();
        order.cancel(reason);
        Order savedOrder = orderRepository.save(order);

        recordStatusChange(order, previousStatus, OrderStatus.CANCELLED, "Cancelled: " + reason, "SYSTEM");

        // Publish event
        eventPublisher.publishOrderCancelled(savedOrder, reason);

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse updatePaymentStatus(String orderId, String paymentStatus, String transactionId) {
        log.info("Updating payment status for order {}: {}", orderId, paymentStatus);
        
        Order order = orderRepository.findById(UUID.fromString(orderId))
            .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        if ("COMPLETED".equalsIgnoreCase(paymentStatus)) {
            order.markPaymentCompleted(transactionId);
        } else if ("FAILED".equalsIgnoreCase(paymentStatus)) {
            order.markPaymentFailed();
        } else if ("REFUNDED".equalsIgnoreCase(paymentStatus)) {
            order.refund();
        }

        Order savedOrder = orderRepository.save(order);
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getPendingOrders(Pageable pageable) {
        List<Order> pendingOrders = orderRepository.findPendingOrders();
        return new org.springframework.data.domain.PageImpl<>(pendingOrders, pageable, pendingOrders.size())
            .map(orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersReadyToShip(Pageable pageable) {
        List<Order> readyOrders = orderRepository.findOrdersReadyToShip();
        return new org.springframework.data.domain.PageImpl<>(readyOrders, pageable, readyOrders.size())
            .map(orderMapper::toResponse);
    }

    private void recordStatusChange(Order order, OrderStatus oldStatus, OrderStatus newStatus, String reason, String changedBy) {
        OrderStatusHistory history = OrderStatusHistory.builder()
            .order(order)
            .oldStatus(oldStatus)
            .newStatus(newStatus)
            .reason(reason)
            .changedBy(changedBy)
            .build();
        historyRepository.save(history);
    }
}
