# Payment Service

Payment processing and transaction management microservice for the E-Commerce Platform.

## Overview

The Payment Service handles all payment operations including:

- Payment processing with gateway integration
- Transaction management
- Refund handling
- Payment method support (Credit Card, Debit Card, PayPal, etc.)
- Fraud detection and risk assessment
- Payment audit trail
- Kafka event integration with Order Service

## Tech Stack

- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: PostgreSQL
- **Messaging**: Apache Kafka
- **Testing**: JUnit 5, Mockito
- **Container**: Docker, Kubernetes

## API Endpoints

### Create Payment
```bash
POST /api/payments
Content-Type: application/json

{
  "orderId": "uuid",
  "orderNumber": "ORD-123",
  "amount": 99.99,
  "currency": "USD",
  "paymentMethod": "CREDIT_CARD",
  "customerEmail": "customer@example.com",
  "customerName": "John Doe",
  "cardNumber": "4111111111111111",
  "cardExpMonth": 12,
  "cardExpYear": 2025,
  "cardCvv": "123"
}
```

### Get Payment by ID
```bash
GET /api/payments/{id}
```

### Get Payment by Order ID
```bash
GET /api/payments/order/{orderId}
```

### Process Payment
```bash
POST /api/payments/{id}/process
Content-Type: application/json

{
  "gatewayResponseCode": "SUCCESS",
  "providerTransactionId": "TXN-123",
  "fraudCheckPassed": true,
  "riskScore": 15
}
```

### Cancel Payment
```bash
POST /api/payments/{id}/cancel
```

### Refund Payment
```bash
POST /api/payments/{id}/refund
Content-Type: application/json

{
  "amount": 99.99,
  "reason": "Customer request",
  "reasonCode": "CUSTOMER_REQUEST",
  "notes": "Customer not satisfied",
  "requestedBy": "admin"
}
```

### Get Payments by Customer
```bash
GET /api/payments/customer/{customerId}?page=0&size=20
```

### Get Payments by Status
```bash
GET /api/payments/status/{status}
```

### Get Pending Refunds
```bash
GET /api/payments/refunds/pending
```

### Get Payment Statistics
```bash
GET /api/payments/statistics
```

## Payment Status Flow

```
PENDING → PROCESSING → COMPLETED
              ↓
            FAILED
              ↓
          CANCELLED

COMPLETED → REFUNDED
         → PARTIALLY_REFUNDED
```

## Payment Methods Supported

- **CREDIT_CARD** - Visa, MasterCard, Amex, Discover
- **DEBIT_CARD** - Direct debit
- **PAYPAL** - PayPal payments
- **BANK_TRANSFER** - Wire transfer
- **CASH_ON_DELIVERY** - COD
- **CRYPTOCURRENCY** - Bitcoin, Ethereum, etc.

## Kafka Integration

### Consumed Events
- **order-confirmed** - Process payment for confirmed order
- **order-cancelled** - Cancel/refund payment for cancelled order

### Published Events
- **payment-completed** - Payment successful
- **payment-failed** - Payment failed
- **refund-processed** - Refund completed

## Database Schema

### Payments Table
- id (UUID, PK)
- order_id (UUID, UNIQUE)
- amount, currency
- status (ENUM)
- payment_method (ENUM)
- provider_transaction_id
- card_last_four, card_brand
- customer details
- billing address
- gateway_response_code, gateway_response_message
- risk_score, risk_level
- fraud_check_passed
- timestamps

### Refunds Table
- id (UUID, PK)
- payment_id (UUID, FK)
- amount, currency
- status
- reason, reason_code
- provider_refund_id
- timestamps

### Payment Transactions Table
- Audit trail for all payment operations
- Request/response data
- Gateway responses

## Business Rules

1. Payment must be initiated before completion
2. Only PROCESSING payments can be completed
3. Only COMPLETED payments can be refunded
4. Refund amount cannot exceed payment amount
5. Cannot cancel COMPLETED or REFUNDED payments
6. Full refund changes status to REFUNDED
7. Partial refund changes status to PARTIALLY_REFUNDED
8. All transactions logged for audit
9. Idempotency key prevents duplicate payments
10. Fraud check required before completion

## Security Features

- PCI DSS compliance (card data not stored)
- Only last 4 digits of card stored
- CVV never stored
- Encryption at rest and in transit
- Idempotency key for duplicate prevention
- IP address and user agent tracking
- Risk scoring and fraud detection
- Secure payment gateway integration

## Running Locally

```bash
# From project root
cd payment-service

# Run with Maven
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/payment-service-1.0.0.jar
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
docker build -t payment-service ./payment-service

# Run container
docker run -p 8084:8084 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/payment_db \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=host:9092 \
  payment-service
```

## Kubernetes Deployment

```bash
kubectl apply -f ../infrastructure/k8s/payment-configmap.yml
kubectl apply -f ../infrastructure/k8s/payment-secrets.yml
kubectl apply -f ../infrastructure/k8s/payment-service-deployment.yml
```

## Health Checks

- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`
- **Metrics**: `/actuator/metrics`
- **Prometheus**: `/actuator/prometheus`

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| SPRING_DATASOURCE_URL | Database URL | jdbc:postgresql://localhost:5432/payment_db |
| SPRING_DATASOURCE_USERNAME | Database username | ecommerce |
| SPRING_DATASOURCE_PASSWORD | Database password | ecommerce123 |
| SPRING_KAFKA_BOOTSTRAP_SERVERS | Kafka brokers | localhost:9092 |
| SERVER_PORT | HTTP port | 8084 |
| APP_PAYMENT_GATEWAY_URL | Payment gateway URL | https://api.payment-gateway.com |

## Future Enhancements

- [ ] Real payment gateway integration (Stripe, PayPal)
- [ ] 3D Secure authentication
- [ ] Recurring payments
- [ ] Payment method tokenization
- [ ] Multi-currency support
- [ ] Payment analytics dashboard
- [ ] Chargeback handling
- [ ] PCI DSS certification
