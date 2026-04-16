-- V1__create_payment_tables.sql
-- Database schema for payment management

-- Payment status enum
CREATE TYPE payment_status AS ENUM (
    'PENDING',
    'PROCESSING',
    'COMPLETED',
    'FAILED',
    'REFUNDED',
    'PARTIALLY_REFUNDED',
    'CANCELLED'
);

-- Payment method enum
CREATE TYPE payment_method AS ENUM (
    'CREDIT_CARD',
    'DEBIT_CARD',
    'PAYPAL',
    'BANK_TRANSFER',
    'CASH_ON_DELIVERY',
    'CRYPTOCURRENCY'
);

-- Payments table
CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id UUID NOT NULL UNIQUE,
    order_number VARCHAR(50) NOT NULL,
    
    -- Amount details
    amount DECIMAL(10, 2) NOT NULL CHECK (amount >= 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    tax_amount DECIMAL(10, 2) DEFAULT 0.00,
    shipping_amount DECIMAL(10, 2) DEFAULT 0.00,
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    refund_amount DECIMAL(10, 2) DEFAULT 0.00,
    
    -- Payment details
    status payment_status DEFAULT 'PENDING',
    payment_method payment_method,
    payment_provider VARCHAR(50),
    provider_transaction_id VARCHAR(100),
    
    -- Card details (encrypted in production)
    card_last_four VARCHAR(4),
    card_brand VARCHAR(20),
    card_exp_month INTEGER,
    card_exp_year INTEGER,
    
    -- Customer details
    customer_id UUID NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    customer_name VARCHAR(255) NOT NULL,
    
    -- Billing address
    billing_address_line1 VARCHAR(255),
    billing_city VARCHAR(100),
    billing_state VARCHAR(100),
    billing_postal_code VARCHAR(20),
    billing_country VARCHAR(100),
    
    -- Payment gateway response
    gateway_response_code VARCHAR(20),
    gateway_response_message VARCHAR(255),
    gateway_response_data JSONB,
    
    -- Risk assessment
    risk_score INTEGER,
    risk_level VARCHAR(20),
    fraud_check_passed BOOLEAN DEFAULT true,
    
    -- Metadata
    ip_address VARCHAR(45),
    user_agent VARCHAR(255),
    idempotency_key VARCHAR(100) UNIQUE,
    
    -- Timestamps
    initiated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    completed_at TIMESTAMP,
    failed_at TIMESTAMP,
    refunded_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Version for optimistic locking
    version BIGINT DEFAULT 0
);

-- Refunds table
CREATE TABLE refunds (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id UUID NOT NULL REFERENCES payments(id) ON DELETE CASCADE,
    order_id UUID NOT NULL,
    order_number VARCHAR(50) NOT NULL,
    
    -- Refund amount
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    is_full_refund BOOLEAN DEFAULT false,
    
    -- Refund details
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    refund_method VARCHAR(50),
    provider_refund_id VARCHAR(100),
    
    -- Reason
    reason VARCHAR(255) NOT NULL,
    reason_code VARCHAR(50),
    notes TEXT,
    
    -- Processing
    requested_by VARCHAR(100),
    approved_by VARCHAR(100),
    processed_by VARCHAR(100),
    
    -- Gateway response
    gateway_response_code VARCHAR(20),
    gateway_response_message VARCHAR(255),
    
    -- Timestamps
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP,
    processed_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Payment transactions log (audit trail)
CREATE TABLE payment_transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id UUID NOT NULL REFERENCES payments(id) ON DELETE CASCADE,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    gateway_response_code VARCHAR(20),
    gateway_response_message VARCHAR(255),
    error_message TEXT,
    request_data JSONB,
    response_data JSONB,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better query performance
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_payments_customer ON payments(customer_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_method ON payments(payment_method);
CREATE INDEX idx_payments_created_at ON payments(created_at);
CREATE INDEX idx_payments_provider_txn ON payments(provider_transaction_id);
CREATE INDEX idx_refunds_payment ON refunds(payment_id);
CREATE INDEX idx_refunds_order ON refunds(order_id);
CREATE INDEX idx_refunds_status ON refunds(status);
CREATE INDEX idx_transactions_payment ON payment_transactions(payment_id);
CREATE INDEX idx_transactions_created_at ON payment_transactions(created_at);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_payments_updated_at BEFORE UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_refunds_updated_at BEFORE UPDATE ON refunds
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create view for payment statistics
CREATE VIEW payment_statistics AS
SELECT 
    DATE(created_at) as payment_date,
    payment_method,
    status,
    COUNT(*) as transaction_count,
    SUM(amount) as total_amount,
    AVG(amount) as average_amount,
    SUM(refund_amount) as total_refunds
FROM payments
GROUP BY DATE(created_at), payment_method, status;
