package com.ecommerce.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Order Service.
 * 
 * This service manages order processing including:
 * - Order creation and validation
 * - Order lifecycle management
 * - Order status tracking
 * - Integration with inventory and payment services via Kafka
 */
@SpringBootApplication
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
