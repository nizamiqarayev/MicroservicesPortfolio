package service

import (
	"context"
	"testing"

	"github.com/google/uuid"
	"github.com/stretchr/testify/assert"
	"github.com/stretchr/testify/mock"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
	"github.com/ecommerce/finance/account-service/internal/repository"
	"github.com/ecommerce/finance/account-service/pkg/kafka"
)

// MockAccountRepository is a mock implementation of AccountRepository
type MockAccountRepository struct {
	mock.Mock
}

func (m *MockAccountRepository) Create(ctx context.Context, account *model.Account) error {
	args := m.Called(ctx, account)
	return args.Error(0)
}

func (m *MockAccountRepository) GetByID(ctx context.Context, id uuid.UUID) (*model.Account, error) {
	args := m.Called(ctx, id)
	if args.Get(0) == nil {
		return nil, args.Error(1)
	}
	return args.Get(0).(*model.Account), args.Error(1)
}

func (m *MockAccountRepository) GetByUserID(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	args := m.Called(ctx, userID)
	if args.Get(0) == nil {
		return nil, args.Error(1)
	}
	return args.Get(0).([]*model.Account), args.Error(1)
}

func (m *MockAccountRepository) Update(ctx context.Context, account *model.Account) error {
	args := m.Called(ctx, account)
	return args.Error(0)
}

func (m *MockAccountRepository) Delete(ctx context.Context, id uuid.UUID) error {
	args := m.Called(ctx, id)
	return args.Error(0)
}

func (m *MockAccountRepository) UpdateBalance(ctx context.Context, id uuid.UUID, balance float64) error {
	args := m.Called(ctx, id, balance)
	return args.Error(0)
}

func (m *MockAccountRepository) GetByType(ctx context.Context, userID uuid.UUID, accountType model.AccountType) ([]*model.Account, error) {
	args := m.Called(ctx, userID, accountType)
	if args.Get(0) == nil {
		return nil, args.Error(1)
	}
	return args.Get(0).([]*model.Account), args.Error(1)
}

func (m *MockAccountRepository) GetActiveAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	args := m.Called(ctx, userID)
	if args.Get(0) == nil {
		return nil, args.Error(1)
	}
	return args.Get(0).([]*model.Account), args.Error(1)
}

// MockKafkaProducer is a mock implementation of Kafka Producer
type MockKafkaProducer struct {
	mock.Mock
}

func (m *MockKafkaProducer) PublishAccountCreated(ctx context.Context, account *model.Account) error {
	args := m.Called(ctx, account)
	return args.Error(0)
}

func (m *MockKafkaProducer) Close() {
	m.Called()
}

func TestAccountService_CreateAccount(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	userID := uuid.New()
	ctx := context.Background()

	req := &CreateAccountRequest{
		UserID:          userID,
		Name:            "Test Account",
		Type:            model.AccountTypeChecking,
		InstitutionName: "Test Bank",
		InitialBalance:  1000.00,
	}

	// Mock repository
	repo.On("Create", ctx, mock.AnythingOfType("*model.Account")).Return(nil)
	producer.On("PublishAccountCreated", ctx, mock.AnythingOfType("*model.Account")).Return(nil)

	// Execute
	account, err := service.CreateAccount(ctx, req)

	// Assert
	assert.NoError(t, err)
	assert.NotNil(t, account)
	assert.Equal(t, req.Name, account.Name)
	assert.Equal(t, req.Type, account.Type)
	assert.Equal(t, req.InitialBalance, account.Balance)
	assert.Equal(t, model.AccountStatusActive, account.Status)

	repo.AssertExpectations(t)
	producer.AssertExpectations(t)
}

func TestAccountService_CreateAccount_InvalidType(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	userID := uuid.New()
	ctx := context.Background()

	req := &CreateAccountRequest{
		UserID:          userID,
		Name:            "Test Account",
		Type:            "INVALID_TYPE",
		InstitutionName: "Test Bank",
	}

	// Execute
	account, err := service.CreateAccount(ctx, req)

	// Assert
	assert.Error(t, err)
	assert.Equal(t, ErrInvalidAccountType, err)
	assert.Nil(t, account)
}

func TestAccountService_GetAccount(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	expectedAccount := &model.Account{
		ID:              accountID,
		UserID:          uuid.New(),
		Name:            "Test Account",
		Type:            model.AccountTypeChecking,
		InstitutionName: "Test Bank",
		Balance:         1000.00,
		Status:          model.AccountStatusActive,
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(expectedAccount, nil)

	// Execute
	account, err := service.GetAccount(ctx, accountID)

	// Assert
	assert.NoError(t, err)
	assert.NotNil(t, account)
	assert.Equal(t, expectedAccount.ID, account.ID)
	assert.Equal(t, expectedAccount.Name, account.Name)

	repo.AssertExpectations(t)
}

func TestAccountService_GetAccount_NotFound(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return((*model.Account)(nil), nil)

	// Execute
	account, err := service.GetAccount(ctx, accountID)

	// Assert
	assert.Error(t, err)
	assert.Equal(t, ErrAccountNotFound, err)
	assert.Nil(t, account)

	repo.AssertExpectations(t)
}

func TestAccountService_ListAccounts(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	userID := uuid.New()
	ctx := context.Background()

	accounts := []*model.Account{
		{
			ID:              uuid.New(),
			UserID:          userID,
			Name:            "Account 1",
			Type:            model.AccountTypeChecking,
			InstitutionName: "Bank 1",
			Balance:         1000.00,
		},
		{
			ID:              uuid.New(),
			UserID:          userID,
			Name:            "Account 2",
			Type:            model.AccountTypeSavings,
			InstitutionName: "Bank 2",
			Balance:         5000.00,
		},
	}

	// Mock repository
	repo.On("GetByUserID", ctx, userID).Return(accounts, nil)

	// Execute
	result, err := service.ListAccounts(ctx, userID)

	// Assert
	assert.NoError(t, err)
	assert.Len(t, result, 2)
	assert.Equal(t, accounts[0].Name, result[0].Name)
	assert.Equal(t, accounts[1].Name, result[1].Name)

	repo.AssertExpectations(t)
}

func TestAccountService_UpdateAccount(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	existingAccount := &model.Account{
		ID:              accountID,
		UserID:          uuid.New(),
		Name:            "Old Name",
		Type:            model.AccountTypeChecking,
		InstitutionName: "Old Bank",
		Balance:         1000.00,
		Status:          model.AccountStatusActive,
	}

	req := &UpdateAccountRequest{
		Name:            "Updated Name",
		InstitutionName: "Updated Bank",
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(existingAccount, nil)
	repo.On("Update", ctx, mock.AnythingOfType("*model.Account")).Return(nil)

	// Execute
	updatedAccount, err := service.UpdateAccount(ctx, accountID, req)

	// Assert
	assert.NoError(t, err)
	assert.NotNil(t, updatedAccount)
	assert.Equal(t, req.Name, updatedAccount.Name)
	assert.Equal(t, req.InstitutionName, updatedAccount.InstitutionName)

	repo.AssertExpectations(t)
}

func TestAccountService_DeleteAccount(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	account := &model.Account{
		ID:      accountID,
		Balance: 0.00,
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(account, nil)
	repo.On("Delete", ctx, accountID).Return(nil)

	// Execute
	err := service.DeleteAccount(ctx, accountID)

	// Assert
	assert.NoError(t, err)

	repo.AssertExpectations(t)
}

func TestAccountService_DeleteAccount_NonZeroBalance(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	account := &model.Account{
		ID:      accountID,
		Balance: 100.00,
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(account, nil)

	// Execute
	err := service.DeleteAccount(ctx, accountID)

	// Assert
	assert.Error(t, err)
	assert.Contains(t, err.Error(), "cannot delete account with non-zero balance")

	repo.AssertExpectations(t)
}

func TestAccountService_UpdateBalance(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()
	newBalance := 2500.50

	account := &model.Account{
		ID: accountID,
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(account, nil)
	repo.On("UpdateBalance", ctx, accountID, newBalance).Return(nil)

	// Execute
	err := service.UpdateBalance(ctx, accountID, newBalance)

	// Assert
	assert.NoError(t, err)

	repo.AssertExpectations(t)
}

func TestAccountService_CloseAccount(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	accountID := uuid.New()
	ctx := context.Background()

	account := &model.Account{
		ID:      accountID,
		Balance: 0.00,
		Status:  model.AccountStatusActive,
	}

	// Mock repository
	repo.On("GetByID", ctx, accountID).Return(account, nil)
	repo.On("Update", ctx, account).Return(nil)

	// Execute
	err := service.CloseAccount(ctx, accountID)

	// Assert
	assert.NoError(t, err)
	assert.Equal(t, model.AccountStatusClosed, account.Status)

	repo.AssertExpectations(t)
}

func TestAccountService_GetAccountsByType(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	userID := uuid.New()
	accountType := model.AccountTypeChecking
	ctx := context.Background()

	accounts := []*model.Account{
		{
			ID:   uuid.New(),
			Name: "Checking 1",
			Type: accountType,
		},
		{
			ID:   uuid.New(),
			Name: "Checking 2",
			Type: accountType,
		},
	}

	// Mock repository
	repo.On("GetByType", ctx, userID, accountType).Return(accounts, nil)

	// Execute
	result, err := service.GetAccountsByType(ctx, userID, accountType)

	// Assert
	assert.NoError(t, err)
	assert.Len(t, result, 2)
	assert.Equal(t, accountType, result[0].Type)

	repo.AssertExpectations(t)
}

func TestAccountService_GetActiveAccounts(t *testing.T) {
	// Setup
	repo := new(MockAccountRepository)
	producer := new(MockKafkaProducer)
	logger, _ := zap.NewProduction()
	service := NewAccountService(repo, producer, logger)

	userID := uuid.New()
	ctx := context.Background()

	accounts := []*model.Account{
		{
			ID:     uuid.New(),
			Name:   "Active Account 1",
			Status: model.AccountStatusActive,
		},
		{
			ID:     uuid.New(),
			Name:   "Active Account 2",
			Status: model.AccountStatusActive,
		},
	}

	// Mock repository
	repo.On("GetActiveAccounts", ctx, userID).Return(accounts, nil)

	// Execute
	result, err := service.GetActiveAccounts(ctx, userID)

	// Assert
	assert.NoError(t, err)
	assert.Len(t, result, 2)
	assert.Equal(t, model.AccountStatusActive, result[0].Status)
	assert.Equal(t, model.AccountStatusActive, result[1].Status)

	repo.AssertExpectations(t)
}
