-- Initialize database for Personal Finance Tracker

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create schema for all services
CREATE SCHEMA IF NOT EXISTS account_service;
CREATE SCHEMA IF NOT EXISTS transaction_service;
CREATE SCHEMA IF NOT EXISTS budget_service;
CREATE SCHEMA IF NOT EXISTS analytics_service;
CREATE SCHEMA IF NOT EXISTS notification_service;

-- Grant permissions
GRANT ALL PRIVILEGES ON SCHEMA account_service TO finance_user;
GRANT ALL PRIVILEGES ON SCHEMA transaction_service TO finance_user;
GRANT ALL PRIVILEGES ON SCHEMA budget_service TO finance_user;
GRANT ALL PRIVILEGES ON SCHEMA analytics_service TO finance_user;
GRANT ALL PRIVILEGES ON SCHEMA notification_service TO finance_user;

GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA account_service TO finance_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA transaction_service TO finance_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA budget_service TO finance_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA analytics_service TO finance_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA notification_service TO finance_user;

-- Create Kafka topics initialization script
-- This will be handled by the services on startup

COMMENT ON DATABASE finance_db IS 'Personal Finance Tracker Database';
