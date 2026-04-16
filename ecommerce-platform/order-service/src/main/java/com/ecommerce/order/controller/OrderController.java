package com.ecommerce.order.controller;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * REST Controller for Order operations.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());
        OrderResponse response = orderService.createOrder(request);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Get order by ID
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String id) {
        log.debug("Getting order by ID: {}", id);
        return orderService.getOrderById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get order by order number
     * GET /api/orders/number/{orderNumber}
     */
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByOrderNumber(@PathVariable String orderNumber) {
        log.debug("Getting order by number: {}", orderNumber);
        return orderService.getOrderByOrderNumber(orderNumber)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get orders by customer ID
     * GET /api/orders/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<OrderResponse>> getOrdersByCustomerId(
            @PathVariable String customerId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting orders for customer: {}", customerId);
        return ResponseEntity.ok(orderService.getOrdersByCustomerId(customerId, pageable));
    }

    /**
     * Get all orders
     * GET /api/orders?page=0&size=20
     */
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting all orders with pagination: {}", pageable);
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    /**
     * Get orders by status
     * GET /api/orders/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<OrderResponse>> getOrdersByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting orders with status: {}", status);
        return ResponseEntity.ok(orderService.getOrdersByStatus(status, pageable));
    }

    /**
     * Confirm order
     * POST /api/orders/{id}/confirm
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<OrderResponse> confirmOrder(@PathVariable String id) {
        log.info("Confirming order: {}", id);
        return ResponseEntity.ok(orderService.confirmOrder(id));
    }

    /**
     * Process order
     * POST /api/orders/{id}/process
     */
    @PostMapping("/{id}/process")
    public ResponseEntity<OrderResponse> processOrder(@PathVariable String id) {
        log.info("Processing order: {}", id);
        return ResponseEntity.ok(orderService.processOrder(id));
    }

    /**
     * Ship order
     * POST /api/orders/{id}/ship
     */
    @PostMapping("/{id}/ship")
    public ResponseEntity<OrderResponse> shipOrder(@PathVariable String id) {
        log.info("Shipping order: {}", id);
        return ResponseEntity.ok(orderService.shipOrder(id));
    }

    /**
     * Deliver order
     * POST /api/orders/{id}/deliver
     */
    @PostMapping("/{id}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable String id) {
        log.info("Delivering order: {}", id);
        return ResponseEntity.ok(orderService.deliverOrder(id));
    }

    /**
     * Cancel order
     * POST /api/orders/{id}/cancel?reason=Customer%20request
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable String id,
            @RequestParam(defaultValue = "No reason provided") String reason) {
        log.info("Cancelling order: {} with reason: {}", id, reason);
        return ResponseEntity.ok(orderService.cancelOrder(id, reason));
    }

    /**
     * Get pending orders
     * GET /api/orders/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<Page<OrderResponse>> getPendingOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting pending orders");
        return ResponseEntity.ok(orderService.getPendingOrders(pageable));
    }

    /**
     * Get orders ready to ship
     * GET /api/orders/ready-to-ship
     */
    @GetMapping("/ready-to-ship")
    public ResponseEntity<Page<OrderResponse>> getOrdersReadyToShip(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting orders ready to ship");
        return ResponseEntity.ok(orderService.getOrdersReadyToShip(pageable));
    }
}
