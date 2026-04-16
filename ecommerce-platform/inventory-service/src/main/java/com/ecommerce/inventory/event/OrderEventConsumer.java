package com.ecommerce.inventory.event;

import com.ecommerce.inventory.service.InventoryService;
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

    private final InventoryService inventoryService;

    /**
     * Consume order created events
     */
    @KafkaListener(topics = "order-created", groupId = "inventory-service-group")
    public void consumeOrderCreated(@Payload Map<String, Object> event) {
        log.info("Received order-created event: {}", event);
        
        // In a real implementation, this would:
        // 1. Extract product IDs and quantities from the order
        // 2. Check stock availability
        // 3. Reserve stock for the order
        // For now, we'll just log the event
        String orderId = (String) event.get("orderId");
        log.info("Processing stock reservation for order: {}", orderId);
    }

    /**
     * Consume order confirmed events
     */
    @KafkaListener(topics = "order-confirmed", groupId = "inventory-service-group")
    public void consumeOrderConfirmed(@Payload Map<String, Object> event) {
        log.info("Received order-confirmed event: {}", event);
        
        // In a real implementation, this would:
        // 1. Confirm the stock reservation
        // 2. Deduct stock from inventory
        // 3. Create stock movement record
        String orderId = (String) event.get("orderId");
        log.info("Confirming stock reservation for order: {}", orderId);
    }

    /**
     * Consume order cancelled events
     */
    @KafkaListener(topics = "order-cancelled", groupId = "inventory-service-group")
    public void consumeOrderCancelled(@Payload Map<String, Object> event) {
        log.info("Received order-cancelled event: {}", event);
        
        // In a real implementation, this would:
        // 1. Release reserved stock back to available
        // 2. Create stock movement record
        String orderId = (String) event.get("orderId");
        log.info("Releasing reserved stock for cancelled order: {}", orderId);
    }
}
