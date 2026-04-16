package com.ecommerce.payment.controller;

import com.ecommerce.payment.dto.*;
import com.ecommerce.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST Controller for Payment operations.
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Create a new payment
     * POST /api/payments
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody CreatePaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderNumber());
        PaymentResponse response = paymentService.createPayment(request);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.getId())
            .toUri();
        
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Get payment by ID
     * GET /api/payments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable String id) {
        log.debug("Getting payment by ID: {}", id);
        return paymentService.getPaymentById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get payment by order ID
     * GET /api/payments/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrderId(@PathVariable String orderId) {
        log.debug("Getting payment by order ID: {}", orderId);
        return paymentService.getPaymentByOrderId(orderId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Process payment
     * POST /api/payments/{id}/process
     */
    @PostMapping("/{id}/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @PathVariable String id,
            @Valid @RequestBody ProcessPaymentRequest request) {
        log.info("Processing payment: {}", id);
        return ResponseEntity.ok(paymentService.processPayment(id, request));
    }

    /**
     * Cancel payment
     * POST /api/payments/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<PaymentResponse> cancelPayment(@PathVariable String id) {
        log.info("Cancelling payment: {}", id);
        return ResponseEntity.ok(paymentService.cancelPayment(id));
    }

    /**
     * Refund payment
     * POST /api/payments/{id}/refund
     */
    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable String id,
            @Valid @RequestBody RefundRequest request) {
        log.info("Refunding payment: {}", id);
        return ResponseEntity.ok(paymentService.refundPayment(id, request));
    }

    /**
     * Get payments by customer
     * GET /api/payments/customer/{customerId}
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<PaymentResponse>> getPaymentsByCustomer(
            @PathVariable String customerId,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting payments for customer: {}", customerId);
        return ResponseEntity.ok(paymentService.getPaymentsByCustomer(customerId, pageable));
    }

    /**
     * Get payments by status
     * GET /api/payments/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<PaymentResponse>> getPaymentsByStatus(
            @PathVariable String status,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Getting payments with status: {}", status);
        return ResponseEntity.ok(paymentService.getPaymentsByStatus(status, pageable));
    }

    /**
     * Get pending refunds
     * GET /api/payments/refunds/pending
     */
    @GetMapping("/refunds/pending")
    public ResponseEntity<List<RefundResponse>> getPendingRefunds() {
        log.debug("Getting pending refunds");
        return ResponseEntity.ok(paymentService.getPendingRefunds());
    }

    /**
     * Get payment statistics
     * GET /api/payments/statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<PaymentStatistics> getPaymentStatistics() {
        log.debug("Getting payment statistics");
        return ResponseEntity.ok(paymentService.getPaymentStatistics());
    }
}
