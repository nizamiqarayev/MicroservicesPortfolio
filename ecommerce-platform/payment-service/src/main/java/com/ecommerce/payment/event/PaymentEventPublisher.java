package com.ecommerce.payment.event;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.Refund;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Kafka event publisher for payment-related events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.payment-completed:payment-completed}")
    private String paymentCompletedTopic;

    @Value("${app.kafka.topics.payment-failed:payment-failed}")
    private String paymentFailedTopic;

    @Value("${app.kafka.topics.refund-processed:refund-processed}")
    private String refundProcessedTopic;

    /**
     * Publish payment completed event
     */
    public void publishPaymentCompleted(Payment payment) {
        PaymentCompletedEvent event = PaymentCompletedEvent.builder()
            .paymentId(payment.getId())
            .orderId(payment.getOrderId())
            .orderNumber(payment.getOrderNumber())
            .amount(payment.getAmount())
            .currency(payment.getCurrency())
            .paymentMethod(payment.getPaymentMethod().name())
            .transactionId(payment.getProviderTransactionId())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing payment completed event: {}", event);
        kafkaTemplate.send(paymentCompletedTopic, payment.getOrderId(), event);
    }

    /**
     * Publish payment failed event
     */
    public void publishPaymentFailed(Payment payment, String errorMessage) {
        PaymentFailedEvent event = PaymentFailedEvent.builder()
            .paymentId(payment.getId())
            .orderId(payment.getOrderId())
            .orderNumber(payment.getOrderNumber())
            .amount(payment.getAmount())
            .errorCode(payment.getGatewayResponseCode())
            .errorMessage(errorMessage)
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing payment failed event: {}", event);
        kafkaTemplate.send(paymentFailedTopic, payment.getOrderId(), event);
    }

    /**
     * Publish refund processed event
     */
    public void publishRefundProcessed(Payment payment, Refund refund) {
        RefundProcessedEvent event = RefundProcessedEvent.builder()
            .refundId(refund.getId())
            .paymentId(payment.getId())
            .orderId(payment.getOrderId())
            .orderNumber(payment.getOrderNumber())
            .amount(refund.getAmount())
            .reason(refund.getReason())
            .isFullRefund(refund.getIsFullRefund())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing refund processed event: {}", event);
        kafkaTemplate.send(refundProcessedTopic, payment.getOrderId(), event);
    }

    // Event DTOs

    @lombok.Data
    @lombok.Builder
    public static class PaymentCompletedEvent {
        private String paymentId;
        private String orderId;
        private String orderNumber;
        private java.math.BigDecimal amount;
        private String currency;
        private String paymentMethod;
        private String transactionId;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class PaymentFailedEvent {
        private String paymentId;
        private String orderId;
        private String orderNumber;
        private java.math.BigDecimal amount;
        private String errorCode;
        private String errorMessage;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class RefundProcessedEvent {
        private String refundId;
        private String paymentId;
        private String orderId;
        private String orderNumber;
        private java.math.BigDecimal amount;
        private String reason;
        private Boolean isFullRefund;
        private Instant timestamp;
    }
}
