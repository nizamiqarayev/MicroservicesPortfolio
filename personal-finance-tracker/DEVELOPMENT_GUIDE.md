# Personal Finance Tracker - Development Guide

## Getting Started

This guide will help you set up your development environment and get started with the Personal Finance Tracker project.

## Prerequisites

### Required Software
- **Go 1.21+**: [Download](https://golang.org/dl/)
- **Docker & Docker Compose**: [Install](https://docs.docker.com/get-docker/)
- **Git**: [Install](https://git-scm.com/downloads)

### Recommended Tools
- **VS Code**: Code editor with Go extension
- **Postman**: API testing
- **kcat** (formerly kafkacat): Kafka CLI tool
- **pgAdmin**: PostgreSQL GUI

## Project Structure

```
personal-finance-tracker/
├── account-service/          # Account management service
│   ├── cmd/                  # Application entry point
│   ├── internal/             # Private application code
│   │   ├── handler/          # HTTP handlers
│   │   ├── service/          # Business logic
│   │   ├── repository/       # Data access layer
│   │   └── model/            # Domain models
│   ├── pkg/                  # Public library code
│   │   ├── kafka/            # Kafka utilities
│   │   └── postgres/         # PostgreSQL utilities
│   ├── db/                   # Database migrations
│   └── Dockerfile
├── transaction-service/      # Transaction management (TODO)
├── budget-service/           # Budget management (TODO)
├── analytics-service/        # Analytics and reporting (TODO)
├── notification-service/     # Notifications (TODO)
├── infrastructure/           # Infrastructure configuration
│   ├── docker-compose.yml
│   ├── db/
│   └── k8s/
└── api-gateway/              # API Gateway configuration
```

## Setup Instructions

### 1. Clone the Repository

```bash
cd /home/nizamiq/Projects/Microservices/personal-finance-tracker
```

### 2. Start Infrastructure

```bash
cd infrastructure
docker-compose up -d
```

This starts:
- PostgreSQL database on port 5432
- Apache Kafka on port 9092
- Kafka UI on port 8090
- Kong API Gateway on ports 8000/8001

### 3. Verify Infrastructure

```bash
# Check all containers are running
docker-compose ps

# Test PostgreSQL connection
docker exec -it finance-postgres psql -U finance_user -d finance_db

# Test Kafka
docker exec -it finance-kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### 4. Run Account Service

```bash
cd account-service

# Download dependencies
go mod download

# Run migrations (optional - will be auto-applied)
# For now, manually run the SQL in db/migration/V1__create_accounts_table.sql

# Start the service
go run cmd/main.go
```

### 5. Test the Service

```bash
# Health check
curl http://localhost:8081/health

# Create an account
curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "My Checking Account",
    "type": "CHECKING",
    "institution_name": "Chase Bank",
    "account_number": "1234567890",
    "initial_balance": 1000.00,
    "currency": "USD"
  }'

# List accounts
curl "http://localhost:8081/api/v1/accounts?user_id=550e8400-e29b-41d4-a716-446655440000"
```

## Development Workflow

### Running Tests

```bash
# Run all tests
go test ./... -v

# Run with coverage
go test ./... -cover

# Run specific test
go test ./internal/service -run TestAccountService_CreateAccount -v
```

### Building Docker Images

```bash
# Build account service image
docker build -t finance-account-service:latest ./account-service

# Build all services (when ready)
docker-compose build
```

### Code Generation

```bash
# Generate mocks for testing
mockgen -source=internal/repository/account_repository.go -destination=internal/repository/mocks/account_repository_mock.go

# Format code
go fmt ./...

# Lint code
golangci-lint run
```

## API Documentation

### Account Service Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/accounts` | Create account |
| GET | `/api/v1/accounts` | List accounts |
| GET | `/api/v1/accounts/:id` | Get account |
| PUT | `/api/v1/accounts/:id` | Update account |
| DELETE | `/api/v1/accounts/:id` | Delete account |
| GET | `/api/v1/accounts/:id/balance` | Get balance |
| PUT | `/api/v1/accounts/:id/balance` | Update balance |
| POST | `/api/v1/accounts/:id/close` | Close account |

### Request/Response Examples

#### Create Account
```bash
curl -X POST http://localhost:8081/api/v1/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Savings Account",
    "type": "SAVINGS",
    "institution_name": "Wells Fargo",
    "initial_balance": 5000.00
  }'
```

Response:
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440001",
    "user_id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Savings Account",
    "type": "SAVINGS",
    "institution_name": "Wells Fargo",
    "account_number": "****0000",
    "balance": 5000.00,
    "currency": "USD",
    "status": "ACTIVE",
    "created_at": "2024-01-15T10:30:00Z",
    "updated_at": "2024-01-15T10:30:00Z"
  }
}
```

## Kafka Topics

### accounts.created
Published when a new account is created.

```json
{
  "event_type": "account.created",
  "account_id": "550e8400-e29b-41d4-a716-446655440001",
  "user_id": "550e8400-e29b-41d4-a716-446655440000",
  "type": "CHECKING",
  "balance": 1000.00,
  "currency": "USD",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Monitoring Kafka

```bash
# View Kafka UI
open http://localhost:8090

# List topics
docker exec -it finance-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Consume messages
docker exec -it finance-kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic accounts.created \
  --from-beginning
```

## Database Schema

### Accounts Table
```sql
CREATE TABLE account_service.accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    institution_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(100),
    balance DECIMAL(15, 2) DEFAULT 0.00,
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(50) DEFAULT 'ACTIVE',
    metadata TEXT,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);
```

### Useful Queries
```sql
-- Get all accounts for a user
SELECT * FROM account_service.accounts WHERE user_id = '550e8400-e29b-41d4-a716-446655440000';

-- Get accounts by type
SELECT * FROM account_service.accounts WHERE user_id = '550e8400-e29b-41d4-a716-446655440000' AND type = 'CHECKING';

-- Get total balance by type
SELECT type, SUM(balance) as total_balance 
FROM account_service.accounts 
WHERE user_id = '550e8400-e29b-41d4-a716-446655440000'
GROUP BY type;
```

## Troubleshooting

### Service Won't Start
```bash
# Check logs
docker-compose logs

# Check database connectivity
docker exec -it finance-postgres pg_isready
```

### Kafka Connection Issues
```bash
# Check Kafka is running
docker exec -it finance-kafka kafka-broker-api-versions --bootstrap-server localhost:9092

# Reset Kafka (if needed)
docker-compose restart kafka
```

### Database Issues
```bash
# Connect to database
docker exec -it finance-postgres psql -U finance_user -d finance_db

# Check tables
\dt account_service.*

# Check migration status
SELECT * FROM account_service.accounts LIMIT 5;
```

## Next Steps

1. ✅ **Account Service** - COMPLETE
2. ⏳ **Transaction Service** - Next to build
3. ⏳ **Budget Service**
4. ⏳ **Analytics Service**
5. ⏳ **Notification Service**
6. ⏳ **API Gateway Configuration**
7. ⏳ **Kubernetes Deployment**

## Resources

- [Go Documentation](https://golang.org/doc/)
- [Echo Framework](https://echo.labstack.com/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Apache Kafka](https://kafka.apache.org/documentation/)
- [Docker Documentation](https://docs.docker.com/)

## Getting Help

- Check the README.md for each service
- Review the code comments
- Check the test files for usage examples
- Use the Kafka UI to monitor events

---

**Happy Coding! 🚀**
