package com.ecommerce.payment.service;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentResponse;
import com.ecommerce.payment.dto.ProcessPaymentRequest;
import com.ecommerce.payment.exception.PaymentNotFoundException;
import com.ecommerce.payment.mapper.PaymentMapper;
import com.ecommerce.payment.repository.PaymentRepository;
import com.ecommerce.payment.repository.RefundRepository;
import com.ecommerce.payment.service.impl.PaymentServiceImpl;
import com.ecommerce.payment.event.PaymentEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PaymentServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Unit Tests")
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RefundRepository refundRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private PaymentEventPublisher eventPublisher;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(
            paymentRepository,
            refundRepository,
            paymentMapper,
            eventPublisher
        );
    }

    @Test
    @DisplayName("Should create payment successfully")
    void testCreatePayment_Success() {
        // Given
        CreatePaymentRequest request = CreatePaymentRequest.builder()
            .orderId(UUID.randomUUID().toString())
            .orderNumber("ORD-123")
            .amount(new BigDecimal("99.99"))
            .currency("USD")
            .paymentMethod("CREDIT_CARD")
            .customerEmail("customer@example.com")
            .customerName("John Doe")
            .build();

        Payment payment = Payment.builder()
            .id(UUID.randomUUID().toString())
            .orderId(request.getOrderId())
            .amount(new BigDecimal("99.99"))
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(payment.getId())
            .orderId(payment.getOrderId())
            .build();

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(paymentMapper.toResponse(payment)).thenReturn(response);

        // When
        PaymentResponse result = paymentService.createPayment(request);

        // Then
        assertNotNull(result);
        assertEquals(request.getOrderId(), result.getOrderId());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should get payment by ID successfully")
    void testGetPaymentById_Success() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        Payment payment = Payment.builder()
            .id(paymentId)
            .orderId(UUID.randomUUID().toString())
            .amount(new BigDecimal("99.99"))
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(paymentId)
            .amount(new BigDecimal("99.99"))
            .build();

        when(paymentRepository.findById(UUID.fromString(paymentId)))
            .thenReturn(Optional.of(payment));
        when(paymentMapper.toResponse(payment)).thenReturn(response);

        // When
        Optional<PaymentResponse> result = paymentService.getPaymentById(paymentId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(paymentId, result.get().getId());
    }

    @Test
    @DisplayName("Should return empty when payment not found")
    void testGetPaymentById_NotFound() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        when(paymentRepository.findById(any())).thenReturn(Optional.empty());

        // When
        Optional<PaymentResponse> result = paymentService.getPaymentById(paymentId);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should process payment successfully")
    void testProcessPayment_Success() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
            .paymentId(paymentId)
            .gatewayResponseCode("SUCCESS")
            .providerTransactionId("TXN-123")
            .fraudCheckPassed(true)
            .build();

        Payment payment = Payment.builder()
            .id(paymentId)
            .orderId(UUID.randomUUID().toString())
            .amount(new BigDecimal("99.99"))
            .build();

        Payment completedPayment = Payment.builder()
            .id(paymentId)
            .orderId(payment.getOrderId())
            .amount(new BigDecimal("99.99"))
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(paymentId)
            .build();

        when(paymentRepository.findById(UUID.fromString(paymentId)))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(completedPayment);
        when(paymentMapper.toResponse(completedPayment)).thenReturn(response);

        // When
        PaymentResponse result = paymentService.processPayment(paymentId, request);

        // Then
        assertNotNull(result);
        verify(eventPublisher).publishPaymentCompleted(completedPayment);
    }

    @Test
    @DisplayName("Should handle payment failure")
    void testProcessPayment_Failure() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
            .paymentId(paymentId)
            .gatewayResponseCode("DECLINED")
            .gatewayResponseMessage("Insufficient funds")
            .build();

        Payment payment = Payment.builder()
            .id(paymentId)
            .orderId(UUID.randomUUID().toString())
            .amount(new BigDecimal("99.99"))
            .build();

        Payment failedPayment = Payment.builder()
            .id(paymentId)
            .orderId(payment.getOrderId())
            .amount(new BigDecimal("99.99"))
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(paymentId)
            .build();

        when(paymentRepository.findById(UUID.fromString(paymentId)))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(failedPayment);
        when(paymentMapper.toResponse(failedPayment)).thenReturn(response);

        // When
        PaymentResponse result = paymentService.processPayment(paymentId, request);

        // Then
        assertNotNull(result);
        verify(eventPublisher).publishPaymentFailed(failedPayment, "Insufficient funds");
    }

    @Test
    @DisplayName("Should throw exception when processing non-existent payment")
    void testProcessPayment_NotFound() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        ProcessPaymentRequest request = ProcessPaymentRequest.builder()
            .paymentId(paymentId)
            .gatewayResponseCode("SUCCESS")
            .build();

        when(paymentRepository.findById(any())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(PaymentNotFoundException.class, () -> {
            paymentService.processPayment(paymentId, request);
        });
    }

    @Test
    @DisplayName("Should cancel payment successfully")
    void testCancelPayment_Success() {
        // Given
        String paymentId = UUID.randomUUID().toString();
        Payment payment = Payment.builder()
            .id(paymentId)
            .orderId(UUID.randomUUID().toString())
            .build();

        Payment cancelledPayment = Payment.builder()
            .id(paymentId)
            .orderId(payment.getOrderId())
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(paymentId)
            .build();

        when(paymentRepository.findById(UUID.fromString(paymentId)))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(cancelledPayment);
        when(paymentMapper.toResponse(cancelledPayment)).thenReturn(response);

        // When
        PaymentResponse result = paymentService.cancelPayment(paymentId);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should get payment by order ID successfully")
    void testGetPaymentByOrderId_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Payment payment = Payment.builder()
            .id(UUID.randomUUID().toString())
            .orderId(orderId)
            .amount(new BigDecimal("99.99"))
            .build();

        PaymentResponse response = PaymentResponse.builder()
            .id(payment.getId())
            .orderId(orderId)
            .build();

        when(paymentRepository.findByOrderId(UUID.fromString(orderId)))
            .thenReturn(Optional.of(payment));
        when(paymentMapper.toResponse(payment)).thenReturn(response);

        // When
        Optional<PaymentResponse> result = paymentService.getPaymentByOrderId(orderId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(orderId, result.get().getOrderId());
    }
}
