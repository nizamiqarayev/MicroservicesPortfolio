package com.ecommerce.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Catalog Service.
 * 
 * This service manages product catalog operations including:
 * - Product CRUD operations
 * - Category management
 * - Product search and filtering
 * - Inventory price updates via Kafka events
 */
@SpringBootApplication
public class CatalogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }
}
