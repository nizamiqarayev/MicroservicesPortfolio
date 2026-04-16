# Personal Finance Tracker

A comprehensive microservices-based personal finance management platform built with Go, featuring real-time transaction tracking, budget management, spending analytics, and intelligent financial insights.

## 🎯 Project Overview

This project demonstrates expertise in:
- **Go (Golang)** microservices development
- **Event-driven architecture** with Apache Kafka
- **Clean Architecture** principles
- **RESTful API** design
- **PostgreSQL** database design
- **Docker** containerization
- **Kubernetes** orchestration
- **CI/CD** pipeline implementation

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     API Gateway (Kong)                       │
│                  Port: 8000 (HTTP) / 8443 (HTTPS)           │
└────────────┬────────────────────────────────┬────────────────┘
             │                                │
    ┌────────▼────────┐              ┌────────▼────────┐
    │  Account        │              │   Transaction   │
    │  Service        │              │   Service       │
    │  :8081          │              │   :8082         │
    └────────┬────────┘              └────────┬────────┘
             │                                │
    ┌────────▼────────┐              ┌────────▼────────┐
    │  Budget         │              │   Analytics     │
    │  Service        │              │   Service       │
    │  :8083          │              │   :8084         │
    └────────┬────────┘              └────────┬────────┘
             │                                │
    ┌────────▼────────┐
    │  Notification   │
    │  Service        │
    │  :8085          │
    └─────────────────┘
```

## 📦 Services

### 1. Account Service (`:8081`)
Manages user accounts and financial institutions
- Account CRUD operations
- Account type management (Checking, Savings, Credit Card, Investment)
- Balance tracking
- Institution linkage

### 2. Transaction Service (`:8082`)
Handles all financial transactions
- Transaction import (CSV, API integrations)
- Automatic categorization
- Merchant management
- Recurring transaction detection
- Transaction search and filtering

### 3. Budget Service (`:8083`)
Budget creation and monitoring
- Category-based budgets
- Monthly/weekly budget cycles
- Budget vs actual tracking
- Threshold alerts
- Rollover budgets

### 4. Analytics Service (`:8084`)
Financial insights and reporting
- Spending trends
- Income vs expense analysis
- Category breakdowns
- Cash flow analysis
- Financial health score
- Custom reports

### 5. Notification Service (`:8085`)
User communication and alerts
- Email notifications
- Push notifications
- Budget alerts
- Bill reminders
- Weekly/monthly summaries

## 🔄 Kafka Event Bus

### Topics
- `transactions.created` - New transaction events
- `transactions.categorized` - Auto-categorization results
- `budgets.threshold_breached` - Budget limit warnings
- `accounts.balance_updated` - Balance change events
- `notifications.send` - Notification dispatch queue

### Event Flow Examples
1. **Transaction Import Flow**:
   ```
   Transaction Created → Categorization Pipeline → Balance Update → Budget Check → Notification (if needed)
   ```

2. **Budget Alert Flow**:
   ```
   Transaction Categorized → Budget Check → Threshold Breached → Alert Generated → Notification Sent
   ```

## 🛠️ Tech Stack

### Backend
- **Language**: Go 1.21+
- **Web Framework**: Echo v4
- **Database Driver**: pgx (PostgreSQL)
- **Migration**: golang-migrate
- **Kafka Client**: confluent-kafka-go
- **Testing**: testify, gomock

### Infrastructure
- **Database**: PostgreSQL 15
- **Message Broker**: Apache Kafka 3.6
- **API Gateway**: Kong
- **Containerization**: Docker
- **Orchestration**: Kubernetes
- **CI/CD**: GitHub Actions

### Monitoring
- **Metrics**: Prometheus
- **Logging**: Zap + Loki
- **Tracing**: Jaeger
- **Health Checks**: Kubernetes-native

## 📁 Project Structure

```
personal-finance-tracker/
├── account-service/
│   ├── cmd/
│   ├── internal/
│   │   ├── handler/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   └── dto/
│   ├── pkg/
│   ├── Dockerfile
│   └── go.mod
├── transaction-service/
├── budget-service/
├── analytics-service/
├── notification-service/
├── infrastructure/
│   ├── docker-compose.yml
│   ├── k8s/
│   └── kafka/
├── api-gateway/
└── docs/
```

## 🚀 Quick Start

### Prerequisites
- Go 1.21+
- Docker & Docker Compose
- Kubernetes (kind/minikube)
- Kafka (included in docker-compose)

### Local Development

1. **Start Infrastructure**:
```bash
cd infrastructure
docker-compose up -d
```

2. **Run Services**:
```bash
# Account Service
cd account-service
go run cmd/main.go

# Transaction Service
cd transaction-service
go run cmd/main.go

# ... repeat for other services
```

3. **Access APIs**:
- Account Service: http://localhost:8081
- Transaction Service: http://localhost:8082
- Budget Service: http://localhost:8083
- Analytics Service: http://localhost:8084
- Notification Service: http://localhost:8085
- API Gateway: http://localhost:8000

## 📊 API Endpoints

### Account Service
- `GET /api/v1/accounts` - List all accounts
- `POST /api/v1/accounts` - Create account
- `GET /api/v1/accounts/:id` - Get account details
- `PUT /api/v1/accounts/:id` - Update account
- `DELETE /api/v1/accounts/:id` - Delete account
- `GET /api/v1/accounts/:id/balance` - Get account balance

### Transaction Service
- `GET /api/v1/transactions` - List transactions
- `POST /api/v1/transactions` - Create transaction
- `POST /api/v1/transactions/import` - Import transactions
- `GET /api/v1/transactions/:id` - Get transaction
- `PUT /api/v1/transactions/:id` - Update transaction
- `GET /api/v1/transactions/categories` - List categories

### Budget Service
- `GET /api/v1/budgets` - List budgets
- `POST /api/v1/budgets` - Create budget
- `GET /api/v1/budgets/:id` - Get budget details
- `PUT /api/v1/budgets/:id` - Update budget
- `GET /api/v1/budgets/:id/progress` - Budget progress

### Analytics Service
- `GET /api/v1/analytics/spending-trends` - Spending over time
- `GET /api/v1/analytics/category-breakdown` - Category analysis
- `GET /api/v1/analytics/cash-flow` - Cash flow report
- `GET /api/v1/analytics/health-score` - Financial health

## 🧪 Testing

Each service includes comprehensive tests:
- **Unit Tests**: Business logic testing
- **Integration Tests**: API and database testing
- **Contract Tests**: Service communication validation

Run tests:
```bash
go test ./... -v -race
```

## 📈 Performance Goals

- **Response Time**: < 100ms (p95)
- **Throughput**: 1000+ requests/second per service
- **Availability**: 99.9% uptime
- **Kafka Lag**: < 1 second

## 🔐 Security Features

- JWT authentication
- Role-based access control
- API rate limiting
- Input validation
- SQL injection prevention
- XSS protection
- CORS configuration

## 📖 Documentation

- [Development Guide](DEVELOPMENT_GUIDE.md)
- [API Documentation](docs/API.md)
- [Kafka Events](docs/KAFKA_EVENTS.md)
- [Deployment Guide](docs/DEPLOYMENT.md)

## 🎯 Learning Outcomes

By completing this project, you'll demonstrate:
1. **Go Microservices**: Building production-grade services in Go
2. **Event-Driven Design**: Kafka-based asynchronous communication
3. **Financial Domain**: Complex business logic implementation
4. **Data Analytics**: Real-time financial insights
5. **Cloud-Native**: Kubernetes deployment and scaling

## 📝 License

MIT License - See LICENSE file for details

---

**Status**: In Development 🚧
**Last Updated**: April 2026
