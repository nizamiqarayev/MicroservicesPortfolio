package com.ecommerce.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Payment Service.
 * 
 * This service manages payment operations including:
 * - Payment processing
 * - Transaction management
 * - Refund handling
 * - Payment method management
 * - Kafka event integration with Order Service
 */
@SpringBootApplication
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
