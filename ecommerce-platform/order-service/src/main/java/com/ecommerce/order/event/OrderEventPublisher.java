package com.ecommerce.order.event;

import com.ecommerce.order.domain.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Kafka event publisher for order-related events.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.order-created:order-created}")
    private String orderCreatedTopic;

    @Value("${app.kafka.topics.order-confirmed:order-confirmed}")
    private String orderConfirmedTopic;

    @Value("${app.kafka.topics.order-cancelled:order-cancelled}")
    private String orderCancelledTopic;

    /**
     * Publish order created event
     */
    public void publishOrderCreated(Order order) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
            .orderId(order.getId())
            .orderNumber(order.getOrderNumber())
            .customerId(order.getCustomerId())
            .totalAmount(order.getTotalAmount())
            .itemCount(order.getItems().size())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing order created event: {}", event);
        kafkaTemplate.send(orderCreatedTopic, order.getId(), event);
    }

    /**
     * Publish order confirmed event
     */
    public void publishOrderConfirmed(Order order) {
        OrderConfirmedEvent event = OrderConfirmedEvent.builder()
            .orderId(order.getId())
            .orderNumber(order.getOrderNumber())
            .confirmedAt(order.getConfirmedAt())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing order confirmed event: {}", event);
        kafkaTemplate.send(orderConfirmedTopic, order.getId(), event);
    }

    /**
     * Publish order shipped event
     */
    public void publishOrderShipped(Order order) {
        OrderShippedEvent event = OrderShippedEvent.builder()
            .orderId(order.getId())
            .orderNumber(order.getOrderNumber())
            .shippedAt(order.getShippedAt())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing order shipped event: {}", event);
        kafkaTemplate.send("order-shipped", order.getId(), event);
    }

    /**
     * Publish order cancelled event
     */
    public void publishOrderCancelled(Order order, String reason) {
        OrderCancelledEvent event = OrderCancelledEvent.builder()
            .orderId(order.getId())
            .orderNumber(order.getOrderNumber())
            .reason(reason)
            .cancelledAt(order.getCancelledAt())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing order cancelled event: {}", event);
        kafkaTemplate.send(orderCancelledTopic, order.getId(), event);
    }

    // Event DTOs

    @lombok.Data
    @lombok.Builder
    public static class OrderCreatedEvent {
        private String orderId;
        private String orderNumber;
        private String customerId;
        private BigDecimal totalAmount;
        private Integer itemCount;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class OrderConfirmedEvent {
        private String orderId;
        private String orderNumber;
        private Instant confirmedAt;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class OrderShippedEvent {
        private String orderId;
        private String orderNumber;
        private Instant shippedAt;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class OrderCancelledEvent {
        private String orderId;
        private String orderNumber;
        private String reason;
        private Instant cancelledAt;
        private Instant timestamp;
    }
}
