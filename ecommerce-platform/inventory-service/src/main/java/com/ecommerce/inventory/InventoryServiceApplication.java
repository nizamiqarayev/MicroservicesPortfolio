package com.ecommerce.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Inventory Service.
 * 
 * This service manages inventory operations including:
 * - Stock level tracking
 * - Inventory reservations for orders
 * - Low-stock alerts
 * - Stock movements and adjustments
 * - Kafka event consumption from Order Service
 */
@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
