package model

import (
	"time"

	"github.com/google/uuid"
)

// AccountType represents the type of financial account
type AccountType string

const (
	AccountTypeChecking   AccountType = "CHECKING"
	AccountTypeSavings    AccountType = "SAVINGS"
	AccountTypeCreditCard AccountType = "CREDIT_CARD"
	AccountTypeInvestment AccountType = "INVESTMENT"
	AccountTypeLoan       AccountType = "LOAN"
	AccountTypeOther      AccountType = "OTHER"
)

// AccountStatus represents the status of an account
type AccountStatus string

const (
	AccountStatusActive   AccountStatus = "ACTIVE"
	AccountStatusInactive AccountStatus = "INACTIVE"
	AccountStatusClosed   AccountStatus = "CLOSED"
	AccountStatusFrozen   AccountStatus = "FROZEN"
)

// Account represents a financial account
type Account struct {
	ID              uuid.UUID   `json:"id" db:"id"`
	UserID          uuid.UUID   `json:"user_id" db:"user_id"`
	Name            string      `json:"name" db:"name"`
	Type            AccountType `json:"type" db:"type"`
	InstitutionName string      `json:"institution_name" db:"institution_name"`
	AccountNumber   string      `json:"account_number" db:"account_number"`
	Balance         float64     `json:"balance" db:"balance"`
	Currency        string      `json:"currency" db:"currency"`
	Status          AccountStatus `json:"status" db:"status"`
	Metadata        string      `json:"metadata,omitempty" db:"metadata"`
	CreatedAt       time.Time   `json:"created_at" db:"created_at"`
	UpdatedAt       time.Time   `json:"updated_at" db:"updated_at"`
}

// NewAccount creates a new account with default values
func NewAccount(userID uuid.UUID, name string, accountType AccountType, institutionName string) *Account {
	return &Account{
		ID:              uuid.New(),
		UserID:          userID,
		Name:            name,
		Type:            accountType,
		InstitutionName: institutionName,
		Balance:         0.0,
		Currency:        "USD",
		Status:          AccountStatusActive,
		CreatedAt:       time.Now(),
		UpdatedAt:       time.Now(),
	}
}

// UpdateBalance updates the account balance
func (a *Account) UpdateBalance(amount float64) {
	a.Balance = amount
	a.UpdatedAt = time.Now()
}

// UpdateStatus updates the account status
func (a *Account) UpdateStatus(status AccountStatus) {
	a.Status = status
	a.UpdatedAt = time.Now()
}
