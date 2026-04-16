package com.ecommerce.order.dto;

import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * DTO for order response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private String id;
    private String orderNumber;
    private String customerId;
    private OrderStatus status;
    private PaymentStatus paymentStatus;
    
    // Amounts
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal shippingAmount;
    private BigDecimal discountAmount;
    
    // Customer info
    private String customerEmail;
    private String customerName;
    
    // Items
    private List<OrderItemResponse> items;
    
    // Timestamps
    private Instant orderedAt;
    private Instant confirmedAt;
    private Instant shippedAt;
    private Instant deliveredAt;
    private Instant cancelledAt;
    private Instant createdAt;
    
    // Item count
    private Integer itemCount;
}
