# E-Commerce Platform - Development Guide

## 📖 Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Getting Started](#getting-started)
3. [Service Details](#service-details)
4. [API Reference](#api-reference)
5. [Testing Guide](#testing-guide)
6. [Deployment](#deployment)
7. [Troubleshooting](#troubleshooting)

---

## Architecture Overview

### System Architecture
```
┌─────────────────────────────────────────────────────────┐
│                    Client (Browser/Mobile)               │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              NGINX API Gateway (Port 8080)               │
│         - Load Balancing                                 │
│         - Rate Limiting                                  │
│         - SSL Termination                                │
└─────┬──────────────┬──────────────┬──────────────┬──────┘
      │              │              │              │
      ▼              ▼              ▼              ▼
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│ Catalog  │  │  Order   │  │Inventory │  │ Payment  │
│ :8081    │  │  :8082   │  │  :8083   │  │  :8084   │
└────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘
     │             │             │             │
     └─────────────┴──────┬──────┴─────────────┘
                          │
                    ┌─────▼─────┐
                    │   Kafka   │
                    │  :9092    │
                    └─────┬─────┘
                          │
                    ┌─────▼─────┐
                    │PostgreSQL │
                    │  :5432    │
                    └───────────┘
```

### Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Backend Framework | Spring Boot | 3.2.4 |
| Language | Java | 17 |
| Database | PostgreSQL | 15 |
| Message Broker | Apache Kafka | 3.6 |
| Container | Docker | Latest |
| Orchestration | Kubernetes | 1.28+ |
| Build Tool | Maven | 3.9.6 |
| Testing | JUnit 5, Mockito | Latest |

---

## Getting Started

### Prerequisites

Install the following software:

```bash
# Java 17
java -version

# Maven 3.9+
mvn -version

# Docker
docker --version
docker-compose --version

# Kubernetes (optional for local dev)
kubectl version --client

# Git
git --version
```

### Clone and Setup

```bash
# Clone the repository
git clone https://github.com/yourusername/Microservices.git
cd Microservices/ecommerce-platform

# Start infrastructure (PostgreSQL, Kafka, Zookeeper)
docker-compose up -d

# Verify infrastructure is running
docker-compose ps
```

### Build Services

```bash
# Build all services
mvn clean install -f pom.xml

# Build individual service
cd catalog-service
mvn clean package

# Run tests
mvn test
```

### Run Services

```bash
# Option 1: Run with Docker Compose
docker-compose -f docker-compose.services.yml up -d

# Option 2: Run individual service locally
cd catalog-service
mvn spring-boot:run

# Option 3: Run JAR directly
java -jar catalog-service/target/catalog-service-1.0.0.jar
```

### Verify Deployment

```bash
# Check service health
curl http://localhost:8081/actuator/health

# Get all products
curl http://localhost:8080/api/catalog/products

# Check Kafka UI
open http://localhost:8090
```

---

## Service Details

### Catalog Service

**Purpose**: Manage product catalog with CRUD operations, search, and categorization.

**Port**: 8081  
**Database**: catalog_db  
**Kafka Topics**: product-events, price-changes

**Key Features**:
- Product CRUD operations
- Category management with hierarchical structure
- Product search by name/description
- Filter by price range, category, tags
- Stock quantity tracking
- Price management with event publishing

**Architecture**:
```
catalog-service/
├── src/main/java/com/ecommerce/catalog/
│   ├── domain/           # JPA Entities (Product, Category)
│   ├── repository/       # Spring Data Repositories
│   ├── service/          # Business Logic Layer
│   ├── controller/       # REST Controllers
│   ├── dto/             # Data Transfer Objects
│   ├── mapper/          # MapStruct Mappers
│   ├── exception/       # Custom Exceptions
│   └── event/           # Kafka Event Publishers
├── src/main/resources/
│   ├── application.yml   # Configuration
│   └── db/migration/     # Flyway Migrations
└── src/test/            # Unit & Integration Tests
```

### Order Service (Coming Soon)

**Purpose**: Handle order lifecycle from creation to fulfillment.

**Planned Features**:
- Order creation and validation
- Order status tracking
- Order history
- Cancel/return processing
- Integration with inventory and payment services

### Inventory Service (Coming Soon)

**Purpose**: Real-time inventory management and stock tracking.

**Planned Features**:
- Stock level management
- Low-stock alerts
- Inventory reservations
- Stock adjustments
- Warehouse management

### Payment Service (Coming Soon)

**Purpose**: Secure payment processing and transaction management.

**Planned Features**:
- Payment method management
- Transaction processing
- Refund handling
- Payment history
- Fraud detection (basic)

---

## API Reference

### Catalog Service Endpoints

#### Products

```bash
# Create Product
POST /api/catalog/products
Content-Type: application/json

{
  "name": "Laptop Pro",
  "description": "High-performance laptop",
  "sku": "LAPTOP-001",
  "price": 1299.99,
  "currency": "USD",
  "categoryId": "uuid-here",
  "stockQuantity": 50,
  "isActive": true,
  "imageUrl": "https://example.com/image.jpg",
  "tags": ["electronics", "computers"]
}

# Get Product by ID
GET /api/catalog/products/{id}

# Get Product by SKU
GET /api/catalog/products/sku/{sku}

# Get All Products (Paginated)
GET /api/catalog/products?page=0&size=20&sort=name,asc

# Get Active Products
GET /api/catalog/products/active

# Get Products by Category
GET /api/catalog/products/category/{categoryId}

# Search Products
GET /api/catalog/products/search?keyword=laptop

# Get Products by Price Range
GET /api/catalog/products/price-range?min=100&max=500

# Get Products by Tag
GET /api/catalog/products/tag/{tag}

# Get In-Stock Products
GET /api/catalog/products/in-stock

# Update Product
PUT /api/catalog/products/{id}

# Update Product Price
PATCH /api/catalog/products/{id}/price?price=999.99

# Update Product Stock
PATCH /api/catalog/products/{id}/stock?quantity=100

# Activate Product
POST /api/catalog/products/{id}/activate

# Deactivate Product
POST /api/catalog/products/{id}/deactivate

# Delete Product
DELETE /api/catalog/products/{id}
```

#### Categories

```bash
# Create Category
POST /api/catalog/categories

{
  "name": "Electronics",
  "description": "Electronic devices and accessories",
  "parentCategoryId": "uuid-here" (optional)
}

# Get Category by ID
GET /api/catalog/categories/{id}

# Get All Categories
GET /api/catalog/categories

# Get Root Categories
GET /api/catalog/categories/root

# Update Category
PUT /api/catalog/categories/{id}

# Delete Category
DELETE /api/catalog/categories/{id}
```

### Response Formats

#### Success Response (200 OK)
```json
{
  "id": "uuid-here",
  "name": "Laptop Pro",
  "description": "High-performance laptop",
  "sku": "LAPTOP-001",
  "price": 1299.99,
  "currency": "USD",
  "category": {
    "id": "uuid-here",
    "name": "Computers"
  },
  "stockQuantity": 50,
  "isActive": true,
  "imageUrl": "https://example.com/image.jpg",
  "tags": ["electronics", "computers"],
  "createdAt": "2026-04-14T10:30:00Z",
  "updatedAt": "2026-04-14T10:30:00Z"
}
```

#### Error Response (404 Not Found)
```json
{
  "status": 404,
  "message": "Product not found with ID: uuid-here",
  "timestamp": "2026-04-14T10:30:00Z"
}
```

#### Validation Error (400 Bad Request)
```json
{
  "name": "Product name is required",
  "sku": "SKU must contain only uppercase letters, numbers, and hyphens",
  "price": "Price must be greater than 0"
}
```

---

## Testing Guide

### Run All Tests

```bash
# Unit tests
mvn test

# Integration tests
mvn verify -Pintegration

# With code coverage
mvn clean test jacoco:report

# Open coverage report
open catalog-service/target/site/jacoco/index.html
```

### Test Structure

```
src/test/java/com/ecommerce/catalog/
├── domain/           # Domain model tests
├── repository/       # Repository tests
├── service/          # Service layer tests
├── controller/       # Controller tests
└── integration/      # Integration tests
```

### Writing Tests

**Unit Test Example**:
```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    @DisplayName("Should create product successfully")
    void testCreateProduct_Success() {
        // Given
        ProductDTO productDTO = ProductDTO.builder()
            .name("Test Product")
            .sku("TEST-001")
            .price(new BigDecimal("99.99"))
            .build();

        when(productRepository.existsBySku("TEST-001")).thenReturn(false);
        when(productRepository.save(any())).thenReturn(product);

        // When
        ProductDTO result = productService.createProduct(productDTO);

        // Then
        assertNotNull(result);
        verify(productRepository).save(any());
    }
}
```

### Integration Test Example

```java
@SpringBootTest
@Testcontainers
class ProductIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = 
        new PostgreSQLContainer<>("postgres:15-alpine");

    @Container
    static KafkaContainer kafka = 
        new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testProductPersistence() {
        // Test database operations
    }
}
```

---

## Deployment

### Docker Deployment

```bash
# Build Docker image
docker build -t catalog-service:latest ./catalog-service

# Run container
docker run -d \
  -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/catalog_db \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=host:9092 \
  catalog-service:latest
```

### Kubernetes Deployment

```bash
# Create namespace
kubectl apply -f infrastructure/k8s/namespace.yml

# Apply configurations
kubectl apply -f infrastructure/k8s/catalog-configmap.yml
kubectl apply -f infrastructure/k8s/catalog-secrets.yml

# Deploy service
kubectl apply -f infrastructure/k8s/catalog-service-deployment.yml

# Check deployment
kubectl get pods -n ecommerce
kubectl get services -n ecommerce

# View logs
kubectl logs -f deployment/catalog-service -n ecommerce

# Scale deployment
kubectl scale deployment catalog-service --replicas=3 -n ecommerce
```

### AWS EKS Deployment

```bash
# Install eksctl
curl --silent --location "https://github.com/weaveworks/eksctl/releases/latest/download/eksctl_$(uname -s)_amd64.tar.gz" | tar xz -C /tmp/bin
sudo mv /tmp/bin/eksctl /usr/local/bin

# Create EKS cluster
eksctl create cluster \
  --name ecommerce-cluster \
  --region us-east-1 \
  --nodegroup-name standard-workers \
  --node-type t2.micro \
  --nodes 2 \
  --nodes-min 1 \
  --nodes-max 3

# Deploy to EKS
kubectl apply -f infrastructure/k8s/

# Access service
kubectl get svc -n ecommerce
```

---

## Troubleshooting

### Common Issues

#### 1. Service Won't Start

**Symptoms**: Container exits immediately or health check fails

**Solutions**:
```bash
# Check logs
docker logs ecommerce-catalog-service

# Verify database connection
docker-compose exec postgres psql -U ecommerce -d catalog_db -c "SELECT 1"

# Check environment variables
docker exec ecommerce-catalog-service env | grep SPRING
```

#### 2. Database Connection Errors

**Symptoms**: `Connection refused` or `Timeout`

**Solutions**:
```bash
# Restart PostgreSQL
docker-compose restart postgres

# Check PostgreSQL is healthy
docker-compose ps postgres

# Verify network connectivity
docker-compose exec catalog-service ping postgres
```

#### 3. Kafka Connection Issues

**Symptoms**: `Failed to connect to Kafka`

**Solutions**:
```bash
# Check Kafka is running
docker-compose ps kafka

# List Kafka topics
docker-compose exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# Check Kafka logs
docker-compose logs kafka
```

#### 4. High Memory Usage

**Symptoms**: OOMKilled errors or slow performance

**Solutions**:
```yaml
# Adjust JVM options in Dockerfile
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Set resource limits in Kubernetes
resources:
  limits:
    memory: "1Gi"
  requests:
    memory: "512Mi"
```

#### 5. Build Failures

**Symptoms**: Maven build fails

**Solutions**:
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests temporarily
mvn clean package -DskipTests

# Check Java version
java -version  # Should be 17
```

### Health Checks

```bash
# Check service health
curl http://localhost:8081/actuator/health

# Check database connection
curl http://localhost:8081/actuator/health/db

# Check Kafka connection
curl http://localhost:8081/actuator/health/kafka

# View metrics
curl http://localhost:8081/actuator/metrics
```

### Debug Mode

```bash
# Enable debug logging
export LOG_LEVEL=com.ecommerce.catalog=DEBUG

# Run with debug
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Ddebug"

# Remote debugging
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar app.jar
```

---

## Performance Optimization

### Database Indexing

```sql
-- Already created in migration script
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_active ON products(is_active);
```

### Caching Strategy

```java
// Add Redis caching (planned)
@Cacheable(value = "products", key = "#id")
public ProductDTO getProductById(String id) {
    // ...
}
```

### Connection Pooling

```yaml
# HikariCP configuration (default in Spring Boot)
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      idle-timeout: 300000
      connection-timeout: 20000
```

---

## Security Best Practices

### Environment Variables

```bash
# Never commit secrets
export SPRING_DATASOURCE_PASSWORD=secure-password
export JWT_SECRET=your-secret-key
```

### API Security (Planned)

```java
// Add JWT authentication
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Security configuration
}
```

### Rate Limiting

Already configured in NGINX:
```nginx
limit_req_zone $binary_remote_addr zone=api_limit:10m rate=10r/s;
```

---

## Contributing

### Code Style

Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)

### Commit Messages

```
feat: Add product search functionality
fix: Resolve NPE in product update
docs: Update API documentation
test: Add integration tests for order service
refactor: Extract price validation logic
```

### Pull Request Process

1. Create feature branch
2. Write tests
3. Ensure all tests pass
4. Update documentation
5. Submit PR

---

## Support

For issues and questions:
- GitHub Issues: [Create an issue](https://github.com/yourusername/Microservices/issues)
- Email: your.email@example.com

---

**Last Updated**: April 14, 2026  
**Version**: 1.0.0
