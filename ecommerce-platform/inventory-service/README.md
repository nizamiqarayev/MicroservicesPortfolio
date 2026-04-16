# Inventory Service

Inventory and stock management microservice for the E-Commerce Platform.

## Overview

The Inventory Service manages stock levels, reservations, and movements including:

- Stock level tracking per product
- Inventory reservations for orders
- Low-stock alerts and notifications
- Stock movements and audit trail
- Kafka event consumption from Order Service
- Automatic stock release on order cancellation

## Tech Stack

- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: PostgreSQL
- **Messaging**: Apache Kafka
- **Testing**: JUnit 5, Mockito
- **Container**: Docker, Kubernetes

## API Endpoints

### Create Inventory
```bash
POST /api/inventory
Content-Type: application/json

{
  "productId": "uuid",
  "productName": "Product Name",
  "productSku": "SKU-001",
  "quantityAvailable": 100,
  "lowStockThreshold": 10,
  "reorderPoint": 20,
  "warehouseLocation": "A-12"
}
```

### Get Inventory by Product ID
```bash
GET /api/inventory/product/{productId}
```

### Get Inventory by SKU
```bash
GET /api/inventory/sku/{sku}
```

### Get All Inventory
```bash
GET /api/inventory?page=0&size=20
```

### Restock Product
```bash
POST /api/inventory/{productId}/restock
Content-Type: application/json

{
  "quantity": 100,
  "reason": "Regular restock",
  "performedBy": "admin"
}
```

### Reserve Stock for Order
```bash
POST /api/inventory/{productId}/reserve
Content-Type: application/json

{
  "orderId": "uuid",
  "orderNumber": "ORD-123",
  "quantity": 5
}
```

### Release Reserved Stock
```bash
POST /api/inventory/{productId}/release/{orderId}
```

### Confirm Reservation and Sell
```bash
POST /api/inventory/{productId}/confirm/{orderId}
```

### Adjust Inventory Manually
```bash
POST /api/inventory/{productId}/adjust?quantity=-5&reason=Damaged
```

### Get Low Stock Items
```bash
GET /api/inventory/alerts/low-stock
```

### Get Out of Stock Items
```bash
GET /api/inventory/alerts/out-of-stock
```

### Check Stock Availability
```bash
GET /api/inventory/{productId}/check?quantity=5
```

### Get Stock Movements History
```bash
GET /api/inventory/{productId}/movements?page=0&size=20
```

## Stock Movement Types

- **RESTOCK** - Stock received from supplier
- **SALE** - Stock sold to customer
- **RESERVATION** - Stock reserved for order
- **RELEASE** - Reserved stock released back
- **ADJUSTMENT** - Manual inventory adjustment
- **RETURN** - Stock returned by customer
- **DAMAGED** - Damaged stock removed
- **TRANSFER_IN** - Stock transferred in
- **TRANSFER_OUT** - Stock transferred out

## Kafka Integration

### Consumed Events
- **order-created** - Reserve stock for new orders
- **order-confirmed** - Confirm reservation and sell
- **order-cancelled** - Release reserved stock

### Published Events (Future)
- **inventory-low** - Low stock alerts
- **inventory-reserved** - Stock reservation confirmed
- **inventory-released** - Stock reservation released

## Database Schema

### Inventory Table
- id (UUID, PK)
- product_id (UUID, UNIQUE)
- product_name, product_sku
- quantity_available, quantity_reserved, quantity_total
- low_stock_threshold, reorder_point
- warehouse_location
- last_restocked_at

### Stock Movements Table
- id (UUID, PK)
- inventory_id (UUID, FK)
- movement_type (ENUM)
- quantity, quantity_before, quantity_after
- reference_id, reference_type
- reason, performed_by
- created_at

### Inventory Reservations Table
- id (UUID, PK)
- inventory_id (UUID, FK)
- order_id, order_number
- quantity, status (ACTIVE/CONFIRMED/CANCELLED)
- expires_at

## Business Rules

1. Cannot reserve more stock than available
2. Cannot sell more than reserved
3. Cannot release more than reserved
4. Reservations expire after 24 hours (configurable)
5. All stock movements are recorded for audit
6. Low stock alerts triggered when quantity <= threshold
7. Stock adjustments can be positive or negative
8. Negative adjustments reduce available first, then reserved

## Running Locally

```bash
# From project root
cd inventory-service

# Run with Maven
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/inventory-service-1.0.0.jar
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
docker build -t inventory-service ./inventory-service

# Run container
docker run -p 8083:8083 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/inventory_db \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=host:9092 \
  inventory-service
```

## Kubernetes Deployment

```bash
kubectl apply -f ../infrastructure/k8s/inventory-configmap.yml
kubectl apply -f ../infrastructure/k8s/inventory-secrets.yml
kubectl apply -f ../infrastructure/k8s/inventory-service-deployment.yml
```

## Health Checks

- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`
- **Metrics**: `/actuator/metrics`
- **Prometheus**: `/actuator/prometheus`

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| SPRING_DATASOURCE_URL | Database URL | jdbc:postgresql://localhost:5432/inventory_db |
| SPRING_DATASOURCE_USERNAME | Database username | ecommerce |
| SPRING_DATASOURCE_PASSWORD | Database password | ecommerce123 |
| SPRING_KAFKA_BOOTSTRAP_SERVERS | Kafka brokers | localhost:9092 |
| SERVER_PORT | HTTP port | 8083 |
| APP_INVENTORY_LOW-STOCK-THRESHOLD | Low stock threshold | 10 |

## Performance Optimization

- Database indexes on product_id, sku, status
- Pagination on all list endpoints
- Optimistic locking (version field)
- Connection pooling via HikariCP
- JVM optimizations for containers

## Future Enhancements

- [ ] Automatic reorder suggestions
- [ ] Multi-warehouse support
- [ ] Barcode scanning integration
- [ ] Inventory forecasting
- [ ] Batch stock movements
- [ ] Export to CSV/PDF
