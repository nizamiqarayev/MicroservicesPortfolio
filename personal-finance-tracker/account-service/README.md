# Account Service

The Account Service manages user financial accounts including checking, savings, credit cards, investments, and loans.

## Features

- **Account Management**: Create, read, update, and delete financial accounts
- **Multiple Account Types**: Support for checking, savings, credit cards, investments, and loans
- **Balance Tracking**: Real-time balance updates
- **Account Status Management**: Active, inactive, closed, and frozen statuses
- **Institution Tracking**: Link accounts to financial institutions
- **Event Publishing**: Publishes account creation events to Kafka

## API Endpoints

### Create Account
```http
POST /api/v1/accounts
Content-Type: application/json

{
  "user_id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "My Checking Account",
  "type": "CHECKING",
  "institution_name": "Chase Bank",
  "account_number": "1234567890",
  "initial_balance": 1000.00,
  "currency": "USD"
}
```

### Get Account
```http
GET /api/v1/accounts/{id}
```

### List Accounts
```http
GET /api/v1/accounts?user_id={user_id}
```

### Update Account
```http
PUT /api/v1/accounts/{id}
Content-Type: application/json

{
  "name": "Updated Account Name",
  "institution_name": "Updated Bank Name"
}
```

### Delete Account
```http
DELETE /api/v1/accounts/{id}
```

### Get Balance
```http
GET /api/v1/accounts/{id}/balance
```

### Update Balance
```http
PUT /api/v1/accounts/{id}/balance
Content-Type: application/json

{
  "balance": 2500.50
}
```

### Close Account
```http
POST /api/v1/accounts/{id}/close
```

### Get Accounts by Type
```http
GET /api/v1/accounts/type/{type}?user_id={user_id}
```

## Account Types

- `CHECKING` - Checking accounts
- `SAVINGS` - Savings accounts
- `CREDIT_CARD` - Credit card accounts
- `INVESTMENT` - Investment accounts
- `LOAN` - Loan accounts
- `OTHER` - Other account types

## Account Statuses

- `ACTIVE` - Account is active and in use
- `INACTIVE` - Account is inactive
- `CLOSED` - Account has been closed
- `FROZEN` - Account is frozen (no transactions allowed)

## Kafka Events

### accounts.created
Published when a new account is created.

```json
{
  "event_type": "account.created",
  "account_id": "550e8400-e29b-41d4-a716-446655440000",
  "user_id": "550e8400-e29b-41d4-a716-446655440001",
  "type": "CHECKING",
  "balance": 1000.00,
  "currency": "USD",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Database Schema

### accounts table
```sql
CREATE TABLE account_service.accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    institution_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(100),
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    metadata TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);
```

## Running Locally

```bash
# Start infrastructure
cd infrastructure
docker-compose up -d

# Run the service
cd account-service
go run cmd/main.go
```

## Environment Variables

- `PORT` - Service port (default: 8081)
- `DATABASE_URL` - PostgreSQL connection string
- `KAFKA_BROKERS` - Kafka broker addresses

## Testing

```bash
# Run unit tests
go test ./... -v

# Run with coverage
go test ./... -cover
```
