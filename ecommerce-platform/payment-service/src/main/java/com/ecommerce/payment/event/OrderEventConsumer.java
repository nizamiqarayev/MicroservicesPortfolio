package com.ecommerce.payment.event;

import com.ecommerce.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Kafka event consumer for Order Service events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final PaymentService paymentService;

    /**
     * Consume order confirmed events
     */
    @KafkaListener(topics = "order-confirmed", groupId = "payment-service-group")
    public void consumeOrderConfirmed(@Payload Map<String, Object> event) {
        log.info("Received order-confirmed event: {}", event);
        
        // In a real implementation, this would:
        // 1. Find the payment for this order
        // 2. Process the payment with the payment gateway
        // 3. Update payment status based on gateway response
        String orderId = (String) event.get("orderId");
        log.info("Processing payment for confirmed order: {}", orderId);
    }

    /**
     * Consume order cancelled events
     */
    @KafkaListener(topics = "order-cancelled", groupId = "payment-service-group")
    public void consumeOrderCancelled(@Payload Map<String, Object> event) {
        log.info("Received order-cancelled event: {}", event);
        
        // In a real implementation, this would:
        // 1. Find the payment for this order
        // 2. If payment was completed, initiate refund
        // 3. If payment was pending, cancel it
        String orderId = (String) event.get("orderId");
        log.info("Cancelling/refunding payment for cancelled order: {}", orderId);
    }
}
