package com.ecommerce.catalog.event;

import com.ecommerce.catalog.domain.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Kafka event publisher for product-related events.
 * 
 * Publishes events to Kafka topics for other services to consume.
 * Follows event-driven architecture patterns.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.product-event:product-events}")
    private String productEventTopic;

    @Value("${app.kafka.topics.price-change:price-changes}")
    private String priceChangeTopic;

    @Value("${app.kafka.topics.inventory-update:inventory-updates}")
    private String inventoryUpdateTopic;

    /**
     * Publish product created event
     */
    public void publishProductCreated(Product product) {
        ProductEvent event = ProductEvent.builder()
            .eventType("PRODUCT_CREATED")
            .productId(product.getId())
            .sku(product.getSku())
            .name(product.getName())
            .price(product.getPrice())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing product created event: {}", event);
        kafkaTemplate.send(productEventTopic, product.getId(), event);
    }

    /**
     * Publish product updated event
     */
    public void publishProductUpdated(Product product) {
        ProductEvent event = ProductEvent.builder()
            .eventType("PRODUCT_UPDATED")
            .productId(product.getId())
            .sku(product.getSku())
            .name(product.getName())
            .price(product.getPrice())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing product updated event: {}", event);
        kafkaTemplate.send(productEventTopic, product.getId(), event);
    }

    /**
     * Publish product deleted event
     */
    public void publishProductDeleted(String productId) {
        ProductEvent event = ProductEvent.builder()
            .eventType("PRODUCT_DELETED")
            .productId(productId)
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing product deleted event for: {}", productId);
        kafkaTemplate.send(productEventTopic, productId, event);
    }

    /**
     * Publish price changed event
     */
    public void publishPriceChanged(Product product) {
        PriceChangeEvent event = PriceChangeEvent.builder()
            .productId(product.getId())
            .sku(product.getSku())
            .oldPrice(product.getPrice()) // Note: In real scenario, fetch old price before update
            .newPrice(product.getPrice())
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing price change event: {}", event);
        kafkaTemplate.send(priceChangeTopic, product.getId(), event);
    }

    /**
     * Publish stock update event (triggered by inventory service)
     */
    public void publishStockUpdated(String productId, String sku, int quantity) {
        InventoryUpdateEvent event = InventoryUpdateEvent.builder()
            .productId(productId)
            .sku(sku)
            .quantity(quantity)
            .timestamp(Instant.now())
            .build();

        log.debug("Publishing inventory update event: {}", event);
        kafkaTemplate.send(inventoryUpdateTopic, productId, event);
    }

    // Event DTOs
    
    @lombok.Data
    @lombok.Builder
    public static class ProductEvent {
        private String eventType;
        private String productId;
        private String sku;
        private String name;
        private BigDecimal price;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class PriceChangeEvent {
        private String productId;
        private String sku;
        private BigDecimal oldPrice;
        private BigDecimal newPrice;
        private Instant timestamp;
    }

    @lombok.Data
    @lombok.Builder
    public static class InventoryUpdateEvent {
        private String productId;
        private String sku;
        private int quantity;
        private Instant timestamp;
    }
}
