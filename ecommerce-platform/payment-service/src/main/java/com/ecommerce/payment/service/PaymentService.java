package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Payment operations.
 */
public interface PaymentService {

    /**
     * Create a new payment
     */
    PaymentResponse createPayment(CreatePaymentRequest request);

    /**
     * Get payment by ID
     */
    Optional<PaymentResponse> getPaymentById(String paymentId);

    /**
     * Get payment by order ID
     */
    Optional<PaymentResponse> getPaymentByOrderId(String orderId);

    /**
     * Process payment
     */
    PaymentResponse processPayment(String paymentId, ProcessPaymentRequest request);

    /**
     * Cancel payment
     */
    PaymentResponse cancelPayment(String paymentId);

    /**
     * Refund payment
     */
    PaymentResponse refundPayment(String paymentId, RefundRequest request);

    /**
     * Get payments by customer
     */
    Page<PaymentResponse> getPaymentsByCustomer(String customerId, Pageable pageable);

    /**
     * Get payments by status
     */
    Page<PaymentResponse> getPaymentsByStatus(String status, Pageable pageable);

    /**
     * Get pending refunds
     */
    List<RefundResponse> getPendingRefunds();

    /**
     * Process refund
     */
    RefundResponse processRefund(String refundId);

    /**
     * Get payment statistics
     */
    PaymentStatistics getPaymentStatistics();
}
