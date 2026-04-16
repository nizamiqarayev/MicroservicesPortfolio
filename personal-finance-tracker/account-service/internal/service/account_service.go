package service

import (
	"context"
	"errors"
	"fmt"

	"github.com/google/uuid"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
	"github.com/ecommerce/finance/account-service/internal/repository"
	"github.com/ecommerce/finance/account-service/pkg/kafka"
)

// Common errors
var (
	ErrAccountNotFound      = errors.New("account not found")
	ErrInvalidAccountType   = errors.New("invalid account type")
	ErrInvalidAccountStatus = errors.New("invalid account status")
	ErrInsufficientFunds    = errors.New("insufficient funds")
)

// AccountService defines the interface for account business logic
type AccountService interface {
	CreateAccount(ctx context.Context, req *CreateAccountRequest) (*model.Account, error)
	GetAccount(ctx context.Context, id uuid.UUID) (*model.Account, error)
	ListAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error)
	UpdateAccount(ctx context.Context, id uuid.UUID, req *UpdateAccountRequest) (*model.Account, error)
	DeleteAccount(ctx context.Context, id uuid.UUID) error
	UpdateBalance(ctx context.Context, id uuid.UUID, balance float64) error
	GetAccountsByType(ctx context.Context, userID uuid.UUID, accountType model.AccountType) ([]*model.Account, error)
	GetActiveAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error)
	CloseAccount(ctx context.Context, id uuid.UUID) error
}

// CreateAccountRequest represents a request to create an account
type CreateAccountRequest struct {
	UserID          uuid.UUID         `json:"user_id"`
	Name            string            `json:"name"`
	Type            model.AccountType `json:"type"`
	InstitutionName string            `json:"institution_name"`
	AccountNumber   string            `json:"account_number,omitempty"`
	InitialBalance  float64           `json:"initial_balance,omitempty"`
	Currency        string            `json:"currency,omitempty"`
}

// UpdateAccountRequest represents a request to update an account
type UpdateAccountRequest struct {
	Name            string            `json:"name,omitempty"`
	Type            model.AccountType `json:"type,omitempty"`
	InstitutionName string            `json:"institution_name,omitempty"`
	AccountNumber   string            `json:"account_number,omitempty"`
	Metadata        string            `json:"metadata,omitempty"`
}

type accountService struct {
	repo      repository.AccountRepository
	producer  kafka.Producer
	logger    *zap.Logger
}

// NewAccountService creates a new account service
func NewAccountService(repo repository.AccountRepository, producer kafka.Producer, logger *zap.Logger) AccountService {
	return &accountService{
		repo:     repo,
		producer: producer,
		logger:   logger,
	}
}

func (s *accountService) CreateAccount(ctx context.Context, req *CreateAccountRequest) (*model.Account, error) {
	// Validate request
	if err := s.validateCreateRequest(req); err != nil {
		return nil, err
	}

	// Create account
	account := model.NewAccount(req.UserID, req.Name, req.Type, req.InstitutionName)
	account.AccountNumber = req.AccountNumber
	account.Balance = req.InitialBalance
	if req.Currency != "" {
		account.Currency = req.Currency
	}

	if err := s.repo.Create(ctx, account); err != nil {
		s.logger.Error("Failed to create account", zap.Error(err), zap.Any("request", req))
		return nil, fmt.Errorf("failed to create account: %w", err)
	}

	// Publish event
	if err := s.producer.PublishAccountCreated(ctx, account); err != nil {
		s.logger.Warn("Failed to publish account created event", zap.Error(err), zap.String("account_id", account.ID.String()))
	}

	s.logger.Info("Account created successfully", zap.String("account_id", account.ID.String()), zap.String("user_id", req.UserID.String()))
	return account, nil
}

func (s *accountService) GetAccount(ctx context.Context, id uuid.UUID) (*model.Account, error) {
	account, err := s.repo.GetByID(ctx, id)
	if err != nil {
		s.logger.Error("Failed to get account", zap.Error(err), zap.String("account_id", id.String()))
		return nil, err
	}

	if account == nil {
		return nil, ErrAccountNotFound
	}

	return account, nil
}

func (s *accountService) ListAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	accounts, err := s.repo.GetByUserID(ctx, userID)
	if err != nil {
		s.logger.Error("Failed to list accounts", zap.Error(err), zap.String("user_id", userID.String()))
		return nil, err
	}

	return accounts, nil
}

func (s *accountService) UpdateAccount(ctx context.Context, id uuid.UUID, req *UpdateAccountRequest) (*model.Account, error) {
	// Get existing account
	account, err := s.repo.GetByID(ctx, id)
	if err != nil {
		s.logger.Error("Failed to get account for update", zap.Error(err), zap.String("account_id", id.String()))
		return nil, err
	}

	if account == nil {
		return nil, ErrAccountNotFound
	}

	// Update fields
	if req.Name != "" {
		account.Name = req.Name
	}
	if req.Type != "" {
		account.Type = req.Type
	}
	if req.InstitutionName != "" {
		account.InstitutionName = req.InstitutionName
	}
	if req.AccountNumber != "" {
		account.AccountNumber = req.AccountNumber
	}
	if req.Metadata != "" {
		account.Metadata = req.Metadata
	}

	if err := s.repo.Update(ctx, account); err != nil {
		s.logger.Error("Failed to update account", zap.Error(err), zap.String("account_id", id.String()))
		return nil, fmt.Errorf("failed to update account: %w", err)
	}

	s.logger.Info("Account updated successfully", zap.String("account_id", id.String()))
	return account, nil
}

func (s *accountService) DeleteAccount(ctx context.Context, id uuid.UUID) error {
	// Check if account exists
	account, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return err
	}

	if account == nil {
		return ErrAccountNotFound
	}

	// Check if account has balance
	if account.Balance != 0 {
		return fmt.Errorf("cannot delete account with non-zero balance: %.2f", account.Balance)
	}

	if err := s.repo.Delete(ctx, id); err != nil {
		s.logger.Error("Failed to delete account", zap.Error(err), zap.String("account_id", id.String()))
		return err
	}

	s.logger.Info("Account deleted successfully", zap.String("account_id", id.String()))
	return nil
}

func (s *accountService) UpdateBalance(ctx context.Context, id uuid.UUID, balance float64) error {
	account, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return err
	}

	if account == nil {
		return ErrAccountNotFound
	}

	if err := s.repo.UpdateBalance(ctx, id, balance); err != nil {
		s.logger.Error("Failed to update balance", zap.Error(err), zap.String("account_id", id.String()))
		return err
	}

	s.logger.Info("Account balance updated", zap.String("account_id", id.String()), zap.Float64("new_balance", balance))
	return nil
}

func (s *accountService) GetAccountsByType(ctx context.Context, userID uuid.UUID, accountType model.AccountType) ([]*model.Account, error) {
	accounts, err := s.repo.GetByType(ctx, userID, accountType)
	if err != nil {
		s.logger.Error("Failed to get accounts by type", zap.Error(err), zap.String("user_id", userID.String()))
		return nil, err
	}

	return accounts, nil
}

func (s *accountService) GetActiveAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	accounts, err := s.repo.GetActiveAccounts(ctx, userID)
	if err != nil {
		s.logger.Error("Failed to get active accounts", zap.Error(err), zap.String("user_id", userID.String()))
		return nil, err
	}

	return accounts, nil
}

func (s *accountService) CloseAccount(ctx context.Context, id uuid.UUID) error {
	account, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return err
	}

	if account == nil {
		return ErrAccountNotFound
	}

	if account.Balance != 0 {
		return fmt.Errorf("cannot close account with non-zero balance: %.2f", account.Balance)
	}

	account.UpdateStatus(model.AccountStatusClosed)
	if err := s.repo.Update(ctx, account); err != nil {
		s.logger.Error("Failed to close account", zap.Error(err), zap.String("account_id", id.String()))
		return err
	}

	s.logger.Info("Account closed successfully", zap.String("account_id", id.String()))
	return nil
}

func (s *accountService) validateCreateRequest(req *CreateAccountRequest) error {
	if req.UserID == uuid.Nil {
		return fmt.Errorf("user_id is required")
	}
	if req.Name == "" {
		return fmt.Errorf("name is required")
	}
	if req.Type == "" {
		return fmt.Errorf("type is required")
	}

	// Validate account type
	validTypes := map[model.AccountType]bool{
		model.AccountTypeChecking:   true,
		model.AccountTypeSavings:    true,
		model.AccountTypeCreditCard: true,
		model.AccountTypeInvestment: true,
		model.AccountTypeLoan:       true,
		model.AccountTypeOther:      true,
	}

	if !validTypes[req.Type] {
		return ErrInvalidAccountType
	}

	return nil
}
