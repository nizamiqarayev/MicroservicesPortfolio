# Microservices Portfolio Hub

Welcome to my comprehensive microservices portfolio! This workspace contains **5 professional-grade microservice projects** demonstrating expertise in modern software architecture, clean code principles, and cloud-native technologies.

---

## 🎯 Portfolio Overview

This collection showcases:

- ✅ **Clean Architecture** - SOLID principles, DDD patterns
- ✅ **Test-Driven Development** - Comprehensive test coverage
- ✅ **CI/CD Pipelines** - Automated testing and deployment
- ✅ **Event-Driven Architecture** - Apache Kafka messaging
- ✅ **Kubernetes** - Production-ready deployment configs
- ✅ **Load Balancing** - NGINX API gateway
- ✅ **AWS Free Tier** - Cost-optimized cloud deployment
- ✅ **Polyglot Programming** - Java Spring Boot & Go

---

## 📁 Projects

### 1. **E-Commerce Order Management System** 🛒
**Status**: In Progress (Catalog Service Complete)  
**Tech Stack**: Java 17, Spring Boot 3.2, PostgreSQL, Kafka  
**Location**: [`/ecommerce-platform`](./ecommerce-platform)

A complete e-commerce platform with product catalog, order processing, inventory management, and payment processing.

**Components**:
- ✅ Catalog Service - Product management with search & filtering
- ⏳ Order Service - Order lifecycle management
- ⏳ Inventory Service - Stock management with low-stock alerts
- ⏳ Payment Service - Payment processing simulation
- ✅ API Gateway - NGINX load balancer

**Key Features**:
- Event-driven architecture with Kafka
- RESTful APIs with proper HTTP status codes
- Horizontal pod autoscaling
- Comprehensive unit & integration tests
- CI/CD pipeline with GitHub Actions

---

### 2. **Personal Finance Tracker** 💰
**Status**: Planned  
**Tech Stack**: Go, Echo Framework, PostgreSQL, Kafka

A budgeting and expense tracking application with bank integration, categorization, and financial insights.

**Planned Components**:
- Account Service - Bank account management
- Transaction Service - Transaction processing
- Budget Service - Budget rules and alerts
- Analytics Service - Spending insights
- Notification Service - Alerts and reminders

---

### 3. **Food Delivery Service** 🍕
**Status**: Planned  
**Tech Stack**: Java 17, Spring Boot, Spring WebFlux, PostgreSQL, Kafka

A multi-restaurant food ordering platform with real-time order tracking and delivery management.

**Planned Components**:
- Restaurant Service - Menu and restaurant info
- Order Service - Order management
- Delivery Service - Driver assignment and tracking
- Payment Service - Transaction processing
- Review Service - Ratings and feedback

---

### 4. **Healthcare Appointment Platform** 🏥
**Status**: Planned  
**Tech Stack**: Go, Go Kit, PostgreSQL, Kafka

A medical appointment booking system with doctor availability, patient management, and reminder notifications.

**Planned Components**:
- Doctor Service - Provider profiles and schedules
- Patient Service - Patient records
- Appointment Service - Booking logic
- Notification Service - Reminders and alerts
- Auth Service - HIPAA-compliant authentication

---

### 5. **Learning Management System (LMS)** 📚
**Status**: Planned  
**Tech Stack**: Hybrid (Go + Java), PostgreSQL, Kafka

An online course platform with content delivery, progress tracking, and student engagement features.

**Planned Components**:
- Course Service (Go) - Course content
- Enrollment Service (Go) - Student registrations
- Progress Service (Go) - Tracking completion
- Assessment Service (Java) - Quizzes and grading
- Certificate Service (Java) - Certificate generation

---

## 🚀 Quick Start

### Prerequisites
```bash
# Required
- Java 17+
- Go 1.21+
- Docker & Docker Compose
- Kubernetes (Minikube or kubectl)
- Maven 3.8+
- Git
```

### Running E-Commerce Platform (Local)
```bash
# Navigate to project
cd ecommerce-platform

# Start infrastructure (PostgreSQL, Kafka)
docker-compose up -d

# Build all services
mvn clean install -f pom.xml

# Run all services
docker-compose -f docker-compose.services.yml up -d

# Access API Gateway
http://localhost:8080

# Access Kafka UI
http://localhost:8090
```

### Kubernetes Deployment
```bash
# Apply namespace
kubectl apply -f infrastructure/k8s/namespace.yml

# Apply ConfigMaps and Secrets
kubectl apply -f infrastructure/k8s/catalog-configmap.yml
kubectl apply -f infrastructure/k8s/catalog-secrets.yml

# Deploy services
kubectl apply -f infrastructure/k8s/catalog-service-deployment.yml

# Check deployment
kubectl get pods -n ecommerce
```

---

## 📊 Architecture Patterns

### Clean Architecture
Each service follows clean architecture principles:

```
├── domain/          # Business entities and logic (SOLID)
├── repository/      # Data access layer (Repository pattern)
├── service/         # Business logic layer (Service pattern)
├── controller/      # REST API layer (MVC pattern)
├── dto/            # Data transfer objects (DTO pattern)
├── mapper/         # Object mapping (Mapper pattern)
├── exception/      # Custom exceptions (Strategy pattern)
└── event/          # Kafka event handlers (Observer pattern)
```

### Event-Driven Communication
```
Service → Kafka Topic → Multiple Subscribers
  ↓
Async, Decoupled, Scalable
```

### API Gateway Pattern
```
Client → NGINX Load Balancer → Services
         - Rate Limiting
         - SSL Termination
         - Request Routing
         - Health Checks
```

---

## 🧪 Testing Strategy

### Test Pyramid
```
        /¯\
       / E2E \      (10%)
      /_______\
     /         \
    /Integration\   (20%)
   /_____________\
  /               \
 /    Unit Tests   \ (70%)
/___________________\
```

### Testing Tools
- **Unit Tests**: JUnit 5, Mockito, Go testing
- **Integration Tests**: Testcontainers, WireMock
- **Contract Tests**: Spring Cloud Contract
- **Load Tests**: k6, Gatling
- **Coverage**: JaCoCo (target: 80%+)

---

## 🔄 CI/CD Pipeline

Each project includes automated pipelines:

```yaml
Pipeline Stages:
1. Code Checkout
2. Unit Tests
3. Code Quality (SonarQube)
4. Build (JAR/Binary)
5. Docker Build
6. Push to Registry
7. Deploy to Kubernetes
8. Integration Tests
9. Health Check
```

---

## ☁️ AWS Free Tier Deployment

### Resource Optimization
| Resource | Free Tier Limit | Strategy |
|----------|----------------|----------|
| EC2 t2.micro | 750 hrs/month | Auto-scaling |
| RDS db.t2.micro | 750 hrs/month | Shared instance |
| EKS Control Plane | Free | Single cluster |
| S3 Storage | 5 GB | Compressed assets |

### Deployment Architecture
```
AWS EKS (Free Control Plane)
├── Namespace: ecommerce
├── Namespace: finance
├── Namespace: food-delivery
├── Namespace: healthcare
└── Namespace: lms
```

---

## 📈 Monitoring & Observability

### Health Endpoints
- `/actuator/health` - Liveness & readiness probes
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus format

### Monitoring Stack
- **Metrics**: Prometheus + Grafana
- **Logging**: ELK Stack (Elasticsearch, Logstash, Kibana)
- **Tracing**: Jaeger (distributed tracing)
- **Alerts**: Alertmanager

---

## 📚 Documentation

Each project includes:
- ✅ README.md with architecture diagrams
- ✅ API documentation (OpenAPI/Swagger)
- ✅ Deployment guides
- ✅ Testing strategy
- ✅ CI/CD configuration
- ✅ Troubleshooting guide

---

## 🎓 Learning Outcomes

By exploring this portfolio, you'll see demonstrations of:

1. **Clean Code Principles**
   - SOLID design patterns
   - DRY (Don't Repeat Yourself)
   - KISS (Keep It Simple, Stupid)
   - YAGNI (You Ain't Gonna Need It)

2. **Microservice Patterns**
   - Database per service
   - Event sourcing
   - CQRS (Command Query Responsibility Segregation)
   - Circuit breaker
   - Saga pattern

3. **DevOps Practices**
   - Infrastructure as Code
   - GitOps workflows
   - Blue-green deployments
   - Canary releases

4. **Cloud-Native Development**
   - Container orchestration
   - Service mesh (planned)
   - Serverless integration (planned)
   - Cloud cost optimization

---

## 🔗 Repository Structure

```
Microservices/
├── ecommerce-platform/       # Project 1 (In Progress)
│   ├── catalog-service/      # ✅ Complete
│   ├── order-service/        # ⏳ Next
│   ├── inventory-service/    # ⏳ Planned
│   ├── payment-service/      # ⏳ Planned
│   ├── api-gateway/          # ✅ Complete
│   └── infrastructure/       # ✅ Complete
├── finance-tracker/          # Project 2 (Planned)
├── food-delivery/            # Project 3 (Planned)
├── healthcare-platform/      # Project 4 (Planned)
├── lms-platform/             # Project 5 (Planned)
├── PROJECTS_PLAN.md          # Master plan
└── README.md                 # This file
```

---

## 🤝 Contributing

This is a portfolio project, but feedback and suggestions are welcome!

### How to Use This Portfolio

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/Microservices.git
   ```

2. **Explore individual projects**
   - Start with `ecommerce-platform` (most complete)
   - Review architecture decisions
   - Run tests locally

3. **Deploy to AWS** (optional)
   - Follow deployment guides
   - Use AWS free tier
   - Monitor costs

4. **Learn and adapt**
   - Study design patterns
   - Understand testing strategies
   - Implement in your projects

---

## 📝 License

MIT License - Feel free to use for learning and inspiration!

---

## 📧 Contact

- **GitHub**: [@yourusername](https://github.com/yourusername)
- **LinkedIn**: [Your Profile](https://linkedin.com/in/yourprofile)
- **Portfolio**: [yourwebsite.com](https://yourwebsite.com)

---

**Last Updated**: April 14, 2026  
**Current Status**: E-Commerce Catalog Service Complete ✅  
**Next Milestone**: Order Service Implementation
