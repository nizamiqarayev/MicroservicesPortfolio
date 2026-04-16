package com.ecommerce.order.service;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderItemRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.mapper.OrderMapper;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.OrderStatusHistoryRepository;
import com.ecommerce.order.service.impl.OrderServiceImpl;
import com.ecommerce.order.event.OrderEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderStatusHistoryRepository historyRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderEventPublisher eventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(
            orderRepository,
            historyRepository,
            orderMapper,
            eventPublisher
        );
    }

    @Test
    @DisplayName("Should create order successfully")
    void testCreateOrder_Success() {
        // Given
        CreateOrderRequest request = CreateOrderRequest.builder()
            .customerId(UUID.randomUUID().toString())
            .customerEmail("customer@example.com")
            .customerName("John Doe")
            .shippingAddressLine1("123 Main St")
            .shippingCity("New York")
            .shippingPostalCode("10001")
            .shippingCountry("USA")
            .items(List.of(
                OrderItemRequest.builder()
                    .productId(UUID.randomUUID().toString())
                    .productName("Test Product")
                    .productSku("TEST-001")
                    .quantity(2)
                    .unitPrice(new BigDecimal("99.99"))
                    .build()
            ))
            .build();

        Order order = Order.builder()
            .id(UUID.randomUUID().toString())
            .orderNumber("ORD-123456")
            .customerEmail(request.getCustomerEmail())
            .totalAmount(new BigDecimal("199.98"))
            .status(OrderStatus.PENDING)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(order.getId())
            .orderNumber("ORD-123456")
            .totalAmount(new BigDecimal("199.98"))
            .build();

        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(orderMapper.toResponse(order)).thenReturn(response);

        // When
        OrderResponse result = orderService.createOrder(request);

        // Then
        assertNotNull(result);
        assertEquals("ORD-123456", result.getOrderNumber());
        verify(orderRepository).save(any(Order.class));
        verify(eventPublisher).publishOrderCreated(order);
    }

    @Test
    @DisplayName("Should get order by ID successfully")
    void testGetOrderById_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.PENDING)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderMapper.toResponse(order)).thenReturn(response);

        // When
        Optional<OrderResponse> result = orderService.getOrderById(orderId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(orderId, result.get().getId());
    }

    @Test
    @DisplayName("Should return empty when order not found by ID")
    void testGetOrderById_NotFound() {
        // Given
        String orderId = UUID.randomUUID().toString();
        when(orderRepository.findById(any())).thenReturn(Optional.empty());

        // When
        Optional<OrderResponse> result = orderService.getOrderById(orderId);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should confirm order successfully")
    void testConfirmOrder_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.PENDING)
            .build();

        Order confirmedOrder = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.CONFIRMED)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(confirmedOrder);
        when(orderMapper.toResponse(confirmedOrder)).thenReturn(response);

        // When
        OrderResponse result = orderService.confirmOrder(orderId);

        // Then
        assertNotNull(result);
        verify(eventPublisher).publishOrderConfirmed(confirmedOrder);
    }

    @Test
    @DisplayName("Should throw exception when confirming non-existent order")
    void testConfirmOrder_NotFound() {
        // Given
        String orderId = UUID.randomUUID().toString();
        when(orderRepository.findById(any())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.confirmOrder(orderId);
        });
    }

    @Test
    @DisplayName("Should cancel order successfully")
    void testCancelOrder_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.PENDING)
            .build();

        Order cancelledOrder = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.CANCELLED)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(cancelledOrder);
        when(orderMapper.toResponse(cancelledOrder)).thenReturn(response);

        // When
        OrderResponse result = orderService.cancelOrder(orderId, "Customer request");

        // Then
        assertNotNull(result);
        verify(eventPublisher).publishOrderCancelled(cancelledOrder, "Customer request");
    }

    @Test
    @DisplayName("Should get orders by customer ID")
    void testGetOrdersByCustomerId_Success() {
        // Given
        String customerId = UUID.randomUUID().toString();
        List<Order> orders = List.of(
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-001").build(),
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-002").build()
        );

        Page<Order> orderPage = new PageImpl<>(orders, PageRequest.of(0, 20), orders.size());

        List<OrderResponse> responses = orders.stream()
            .map(o -> OrderResponse.builder().id(o.getId()).orderNumber(o.getOrderNumber()).build())
            .toList();

        Page<OrderResponse> responsePage = new PageImpl<>(responses, PageRequest.of(0, 20), responses.size());

        when(orderRepository.findByCustomerId(UUID.fromString(customerId), PageRequest.of(0, 20)))
            .thenReturn(orderPage);
        when(orderMapper.toResponse(orders.get(0))).thenReturn(responses.get(0));
        when(orderMapper.toResponse(orders.get(1))).thenReturn(responses.get(1));

        // When
        Page<OrderResponse> result = orderService.getOrdersByCustomerId(customerId, PageRequest.of(0, 20));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    @DisplayName("Should get all orders with pagination")
    void testGetAllOrders_Success() {
        // Given
        List<Order> orders = List.of(
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-001").build(),
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-002").build()
        );

        Page<Order> orderPage = new PageImpl<>(orders, PageRequest.of(0, 20), orders.size());

        List<OrderResponse> responses = orders.stream()
            .map(o -> OrderResponse.builder().id(o.getId()).orderNumber(o.getOrderNumber()).build())
            .toList();

        Page<OrderResponse> responsePage = new PageImpl<>(responses, PageRequest.of(0, 20), responses.size());

        when(orderRepository.findAll(PageRequest.of(0, 20))).thenReturn(orderPage);
        when(orderMapper.toResponse(orders.get(0))).thenReturn(responses.get(0));
        when(orderMapper.toResponse(orders.get(1))).thenReturn(responses.get(1));

        // When
        Page<OrderResponse> result = orderService.getAllOrders(PageRequest.of(0, 20));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    @DisplayName("Should get pending orders")
    void testGetPendingOrders_Success() {
        // Given
        List<Order> pendingOrders = List.of(
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-001").status(OrderStatus.PENDING).build(),
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-002").status(OrderStatus.PENDING).build()
        );

        when(orderRepository.findPendingOrders()).thenReturn(pendingOrders);

        // When
        Page<OrderResponse> result = orderService.getPendingOrders(PageRequest.of(0, 20));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    @DisplayName("Should get orders ready to ship")
    void testGetOrdersReadyToShip_Success() {
        // Given
        List<Order> readyOrders = List.of(
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-001").build(),
            Order.builder().id(UUID.randomUUID().toString()).orderNumber("ORD-002").build()
        );

        when(orderRepository.findOrdersReadyToShip()).thenReturn(readyOrders);

        // When
        Page<OrderResponse> result = orderService.getOrdersReadyToShip(PageRequest.of(0, 20));

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    @DisplayName("Should ship order successfully")
    void testShipOrder_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.PROCESSING)
            .build();

        Order shippedOrder = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.SHIPPED)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(shippedOrder);
        when(orderMapper.toResponse(shippedOrder)).thenReturn(response);

        // When
        OrderResponse result = orderService.shipOrder(orderId);

        // Then
        assertNotNull(result);
        verify(eventPublisher).publishOrderShipped(shippedOrder);
    }

    @Test
    @DisplayName("Should deliver order successfully")
    void testDeliverOrder_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.SHIPPED)
            .build();

        Order deliveredOrder = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.DELIVERED)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(deliveredOrder);
        when(orderMapper.toResponse(deliveredOrder)).thenReturn(response);

        // When
        OrderResponse result = orderService.deliverOrder(orderId);

        // Then
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should process order successfully")
    void testProcessOrder_Success() {
        // Given
        String orderId = UUID.randomUUID().toString();
        Order order = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.CONFIRMED)
            .build();

        Order processedOrder = Order.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .status(OrderStatus.PROCESSING)
            .build();

        OrderResponse response = OrderResponse.builder()
            .id(orderId)
            .orderNumber("ORD-123456")
            .build();

        when(orderRepository.findById(UUID.fromString(orderId))).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(processedOrder);
        when(orderMapper.toResponse(processedOrder)).thenReturn(response);

        // When
        OrderResponse result = orderService.processOrder(orderId);

        // Then
        assertNotNull(result);
    }
}
