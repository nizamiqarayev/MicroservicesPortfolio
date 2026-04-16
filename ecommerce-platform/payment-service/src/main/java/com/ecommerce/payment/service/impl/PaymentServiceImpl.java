package com.ecommerce.payment.service.impl;

import com.ecommerce.payment.domain.*;
import com.ecommerce.payment.dto.*;
import com.ecommerce.payment.exception.PaymentNotFoundException;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.payment.repository.RefundRepository;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.event.PaymentEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of PaymentService.
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentEventPublisher eventPublisher;

    @Override
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        log.info("Creating payment for order: {}", request.getOrderNumber());

        Payment payment = Payment.builder()
            .orderId(request.getOrderId())
            .orderNumber(request.getOrderNumber())
            .amount(request.getAmount())
            .currency(request.getCurrency())
            .paymentMethod(PaymentMethod.valueOf(request.getPaymentMethod()))
            .customerEmail(request.getCustomerEmail())
            .customerName(request.getCustomerName())
            .billingAddressLine1(request.getBillingAddressLine1())
            .billingCity(request.getBillingCity())
            .billingState(request.getBillingState())
            .billingPostalCode(request.getBillingPostalCode())
            .billingCountry(request.getBillingCountry())
            .idempotencyKey(request.getIdempotencyKey())
            .ipAddress(request.getIpAddress())
            .userAgent(request.getUserAgent())
            .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Created payment with ID: {}", saved.getId());

        return paymentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentResponse> getPaymentById(String paymentId) {
        return paymentRepository.findById(UUID.fromString(paymentId))
            .map(paymentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentResponse> getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(UUID.fromString(orderId))
            .map(paymentMapper::toResponse);
    }

    @Override
    public PaymentResponse processPayment(String paymentId, ProcessPaymentRequest request) {
        log.info("Processing payment: {}", paymentId);

        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
            .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        payment.initiate();

        // Simulate payment gateway processing
        if ("SUCCESS".equals(request.getGatewayResponseCode())) {
            payment.complete(request.getProviderTransactionId());
            payment.setGatewayResponseCode(request.getGatewayResponseCode());
            payment.setGatewayResponseMessage(request.getGatewayResponseMessage());
            payment.setFraudCheckPassed(request.getFraudCheckPassed());
            payment.setRiskScore(request.getRiskScore());

            Payment saved = paymentRepository.save(payment);
            log.info("Payment completed successfully: {}", saved.getId());

            // Publish event
            eventPublisher.publishPaymentCompleted(saved);

            return paymentMapper.toResponse(saved);
        } else {
            payment.fail(request.getGatewayResponseCode(), request.getGatewayResponseMessage());
            Payment saved = paymentRepository.save(payment);
            log.warn("Payment failed: {}", saved.getId());

            // Publish event
            eventPublisher.publishPaymentFailed(saved, request.getGatewayResponseMessage());

            return paymentMapper.toResponse(saved);
        }
    }

    @Override
    public PaymentResponse cancelPayment(String paymentId) {
        log.info("Cancelling payment: {}", paymentId);

        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
            .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        payment.cancel();
        Payment saved = paymentRepository.save(payment);

        return paymentMapper.toResponse(saved);
    }

    @Override
    public PaymentResponse refundPayment(String paymentId, RefundRequest request) {
        log.info("Processing refund for payment: {}", paymentId);

        Payment payment = paymentRepository.findById(UUID.fromString(paymentId))
            .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        // Create refund record
        Refund refund = Refund.builder()
            .payment(payment)
            .orderId(payment.getOrderId())
            .orderNumber(payment.getOrderNumber())
            .amount(request.getAmount())
            .reason(request.getReason())
            .reasonCode(request.getReasonCode())
            .notes(request.getNotes())
            .requestedBy(request.getRequestedBy())
            .isFullRefund(request.getAmount().compareTo(payment.getAmount()) >= 0)
            .build();

        refundRepository.save(refund);

        // Update payment
        payment.refund(request.getAmount());
        Payment savedPayment = paymentRepository.save(payment);

        log.info("Refund processed for payment: {}", paymentId);

        // Publish event
        eventPublisher.publishRefundProcessed(savedPayment, refund);

        return paymentMapper.toResponse(savedPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByCustomer(String customerId, Pageable pageable) {
        return paymentRepository.findByCustomerId(UUID.fromString(customerId), pageable)
            .map(paymentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentResponse> getPaymentsByStatus(String status, Pageable pageable) {
        PaymentStatus paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
        return paymentRepository.findByStatus(paymentStatus, pageable)
            .map(paymentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RefundResponse> getPendingRefunds() {
        return refundRepository.findPendingRefunds().stream()
            .map(paymentMapper::toRefundResponse)
            .toList();
    }

    @Override
    public RefundResponse processRefund(String refundId) {
        log.info("Processing refund: {}", refundId);

        Refund refund = refundRepository.findById(UUID.fromString(refundId))
            .orElseThrow(() -> new IllegalArgumentException("Refund not found with ID: " + refundId));

        refund.approve("SYSTEM");
        refund.process("SYSTEM", "REF-" + System.currentTimeMillis());
        refund.complete();

        Refund saved = refundRepository.save(refund);

        return paymentMapper.toRefundResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentStatistics getPaymentStatistics() {
        long total = paymentRepository.count();
        long completed = paymentRepository.countByStatus(PaymentStatus.COMPLETED);
        long failed = paymentRepository.countByStatus(PaymentStatus.FAILED);
        long pending = paymentRepository.countByStatus(PaymentStatus.PENDING);
        long refunded = paymentRepository.countByStatus(PaymentStatus.REFUNDED);

        return PaymentStatistics.builder()
            .totalTransactions(total)
            .successfulTransactions(completed)
            .failedTransactions(failed)
            .pendingTransactions(pending)
            .refundedTransactions(refunded)
            .successRate(total > 0 ? (double) completed / total * 100 : 0.0)
            .build();
    }
}
