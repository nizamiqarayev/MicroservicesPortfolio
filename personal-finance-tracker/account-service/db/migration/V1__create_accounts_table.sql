-- Migration: Create accounts table
-- Service: Account Service

CREATE TABLE IF NOT EXISTS account_service.accounts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL CHECK (type IN ('CHECKING', 'SAVINGS', 'CREDIT_CARD', 'INVESTMENT', 'LOAN', 'OTHER')),
    institution_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(100),
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'CLOSED', 'FROZEN')),
    metadata TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for common queries
CREATE INDEX idx_accounts_user_id ON account_service.accounts(user_id);
CREATE INDEX idx_accounts_type ON account_service.accounts(type);
CREATE INDEX idx_accounts_status ON account_service.accounts(status);
CREATE INDEX idx_accounts_created_at ON account_service.accounts(created_at);
CREATE INDEX idx_accounts_user_type ON account_service.accounts(user_id, type);

-- Add comment
COMMENT ON TABLE account_service.accounts IS 'Financial accounts for users';
COMMENT ON COLUMN account_service.accounts.type IS 'Account type: CHECKING, SAVINGS, CREDIT_CARD, INVESTMENT, LOAN, OTHER';
COMMENT ON COLUMN account_service.accounts.status IS 'Account status: ACTIVE, INACTIVE, CLOSED, FROZEN';
