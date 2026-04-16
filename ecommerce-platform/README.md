# E-Commerce Order Management System

A production-ready microservices-based e-commerce platform demonstrating clean architecture, SOLID principles, TDD, CI/CD, Kafka messaging, and Kubernetes deployment.

## 🏗️ Architecture

```
┌─────────────────┐
│   API Gateway   │
│  (Load Balancer)│
└────────┬────────┘
         │
    ┌────┴────┬────────────┬─────────────┐
    │         │            │             │
┌───▼───┐ ┌──▼────┐ ┌────▼─────┐ ┌─────▼────┐
│Catalog│ │ Order │ │Inventory │ │ Payment  │
│Service│ │Service│ │ Service  │ │ Service  │
└───┬───┘ └───┬───┘ └────┬─────┘ └─────┬────┘
    │         │          │             │
    └─────────┴─────┬────┴─────────────┘
                    │
              ┌─────▼─────┐
              │   Kafka   │
              │  Cluster  │
              └───────────┘
                    │
              ┌─────▼─────┐
              │PostgreSQL │
              │  Cluster  │
              └───────────┘
```

## 🎯 Features

- **Product Catalog**: ✅ CRUD operations, search, filtering, categorization
- **Order Management**: ✅ Complete order lifecycle, status tracking, audit trail
- **Inventory Management**: ⏳ Real-time stock updates, low-stock alerts
- **Payment Processing**: ⏳ Secure payment simulation, transaction history
- **Event-Driven Architecture**: ✅ Kafka-based async communication
- **Clean Architecture**: ✅ SOLID principles, DDD patterns
- **TDD**: ✅ Comprehensive unit and integration tests
- **CI/CD**: ✅ Automated testing, building, and deployment
- **Kubernetes**: ✅ AWS EKS-ready deployment configs
- **Load Balancing**: ✅ NGINX-based API gateway

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Cloud
- **Database**: PostgreSQL 15
- **Message Broker**: Apache Kafka 3.6
- **Container**: Docker, Kubernetes
- **CI/CD**: GitHub Actions
- **Load Balancer**: NGINX
- **Testing**: JUnit 5, Mockito, Testcontainers

## 📁 Project Structure

```
ecommerce-platform/
├── catalog-service/      # Product catalog management
├── order-service/        # Order processing
├── inventory-service/    # Stock management
├── payment-service/      # Payment processing
├── api-gateway/          # NGINX load balancer
├── infrastructure/       # K8s, Docker, Kafka configs
└── .github/workflows/    # CI/CD pipelines
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Docker & Docker Compose
- Kubernetes (Minikube or EKS)
- Maven 3.8+

### Local Development

```bash
# Start infrastructure (Kafka, PostgreSQL)
cd infrastructure
docker-compose up -d

# Build all services
mvn clean install -f pom.xml

# Run all services
docker-compose -f docker-compose.services.yml up -d

# Access API Gateway
http://localhost:8080
```

### Kubernetes Deployment

```bash
# Apply Kubernetes manifests
kubectl apply -f infrastructure/k8s/

# Check deployment
kubectl get pods -n ecommerce
```

## 📊 API Endpoints

### Catalog Service
- `GET /api/catalog/products` - List products
- `GET /api/catalog/products/{id}` - Get product details
- `POST /api/catalog/products` - Create product
- `PUT /api/catalog/products/{id}` - Update product
- `DELETE /api/catalog/products/{id}` - Delete product

### Order Service
- `GET /api/orders` - List orders
- `POST /api/orders` - Create order
- `GET /api/orders/{id}` - Get order details
- `PUT /api/orders/{id}/status` - Update order status

### Inventory Service
- `GET /api/inventory` - List inventory
- `PUT /api/inventory/{productId}/reserve` - Reserve stock
- `PUT /api/inventory/{productId}/release` - Release stock

### Payment Service
- `POST /api/payments` - Process payment
- `GET /api/payments/{orderId}` - Get payment status
- `POST /api/payments/{id}/refund` - Refund payment

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report

# Integration tests
mvn verify -Pintegration
```

## 📈 Monitoring

- Health checks: `/actuator/health`
- Metrics: `/actuator/metrics`
- Prometheus: `/actuator/prometheus`

## 🔐 Security

- JWT authentication (planned)
- Role-based access control
- API rate limiting

## 📝 License

MIT License
