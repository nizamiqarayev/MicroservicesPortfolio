# Order Service

Order processing and management microservice for the E-Commerce Platform.

## Overview

The Order Service handles the complete order lifecycle from creation to delivery, including:

- Order creation with multiple line items
- Order status management (PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED)
- Order cancellation and refunds
- Payment status tracking
- Order history and audit trail
- Event-driven integration with other services via Kafka

## Tech Stack

- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: PostgreSQL
- **Messaging**: Apache Kafka
- **Testing**: JUnit 5, Mockito
- **Container**: Docker, Kubernetes

## API Endpoints

### Create Order
```bash
POST /api/orders
Content-Type: application/json

{
  "customerId": "uuid",
  "customerEmail": "customer@example.com",
  "customerName": "John Doe",
  "items": [
    {
      "productId": "uuid",
      "productName": "Product Name",
      "productSku": "SKU-001",
      "quantity": 2,
      "unitPrice": 99.99
    }
  ],
  "shippingAddressLine1": "123 Main St",
  "shippingCity": "New York",
  "shippingPostalCode": "10001",
  "shippingCountry": "USA"
}
```

### Get Order by ID
```bash
GET /api/orders/{id}
```

### Get Order by Order Number
```bash
GET /api/orders/number/{orderNumber}
```

### Get Orders by Customer
```bash
GET /api/orders/customer/{customerId}?page=0&size=20
```

### Get All Orders
```bash
GET /api/orders?page=0&size=20
```

### Get Orders by Status
```bash
GET /api/orders/status/{status}
```

### Order Lifecycle Operations
```bash
# Confirm order
POST /api/orders/{id}/confirm

# Process order
POST /api/orders/{id}/process

# Ship order
POST /api/orders/{id}/ship

# Deliver order
POST /api/orders/{id}/deliver

# Cancel order
POST /api/orders/{id}/cancel?reason=Customer%20request
```

### Get Pending Orders
```bash
GET /api/orders/pending
```

### Get Orders Ready to Ship
```bash
GET /api/orders/ready-to-ship
```

## Order Status Flow

```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
    ↓
CANCELLED
```

## Kafka Events

### Published Events
- **order-created**: When a new order is created
- **order-confirmed**: When an order is confirmed
- **order-shipped**: When an order is shipped
- **order-cancelled**: When an order is cancelled

### Consumed Events (Future)
- **payment-completed**: From Payment Service
- **inventory-reserved**: From Inventory Service

## Database Schema

### Orders Table
- id (UUID, PK)
- order_number (VARCHAR, UNIQUE)
- customer_id (UUID)
- status (ENUM)
- total_amount (DECIMAL)
- customer_email, customer_name
- shipping/billing addresses
- payment_status, payment_method
- timestamps (ordered_at, confirmed_at, shipped_at, etc.)

### Order Items Table
- id (UUID, PK)
- order_id (UUID, FK)
- product_id (UUID)
- product_name, product_sku
- quantity, unit_price, total_price
- tax_rate, discount_amount

### Order Status History Table
- id (UUID, PK)
- order_id (UUID, FK)
- old_status, new_status
- reason, changed_by
- changed_at

## Running Locally

```bash
# From project root
cd order-service

# Run with Maven
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/order-service-1.0.0.jar
```

## Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report
```

## Docker Deployment

```bash
# Build image
docker build -t order-service ./order-service

# Run container
docker run -p 8082:8082 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/order_db \
  order-service
```

## Kubernetes Deployment

```bash
kubectl apply -f ../infrastructure/k8s/order-configmap.yml
kubectl apply -f ../infrastructure/k8s/order-secrets.yml
kubectl apply -f ../infrastructure/k8s/order-service-deployment.yml
```

## Health Checks

- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`
- **Metrics**: `/actuator/metrics`
- **Prometheus**: `/actuator/prometheus`

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| SPRING_DATASOURCE_URL | Database URL | jdbc:postgresql://localhost:5432/order_db |
| SPRING_DATASOURCE_USERNAME | Database username | ecommerce |
| SPRING_DATASOURCE_PASSWORD | Database password | ecommerce123 |
| SPRING_KAFKA_BOOTSTRAP_SERVERS | Kafka brokers | localhost:9092 |
| SERVER_PORT | HTTP port | 8082 |

## Error Handling

The service returns standard HTTP status codes:

- **200 OK**: Success
- **201 Created**: Resource created
- **400 Bad Request**: Invalid input
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server error

All errors include a JSON response with status, message, and timestamp.

## Business Rules

1. Orders can only be confirmed from PENDING status
2. Orders can only be processed from CONFIRMED status
3. Orders can only be shipped from PROCESSING status
4. Orders can only be delivered from SHIPPED status
5. Delivered orders cannot be cancelled
6. Order totals are automatically recalculated when items are added/removed
7. Each order must have at least one item
8. Quantity must be greater than 0
9. Prices cannot be negative

## Audit Trail

All order status changes are recorded in the `order_status_history` table with:
- Previous status
- New status
- Reason for change
- Who made the change
- Timestamp

## Security Considerations

- Input validation on all endpoints
- SQL injection prevention via JPA
- XSS protection via NGINX
- Rate limiting via API Gateway
- Secrets managed via Kubernetes Secrets

## Performance Optimization

- Database indexes on customer_id, status, order_number
- Pagination on all list endpoints
- Lazy loading of order items
- Connection pooling via HikariCP
- JVM optimizations for containers

## Future Enhancements

- [ ] Inventory reservation integration
- [ ] Payment processing integration
- [ ] Order return/refund workflow
- [ ] Order search and filtering
- [ ] Bulk order operations
- [ ] Order export functionality
- [ ] Real-time order tracking
