package repository

import (
	"context"
	"database/sql"
	"fmt"
	"time"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"

	"github.com/ecommerce/finance/account-service/internal/model"
)

// AccountRepository defines the interface for account data operations
type AccountRepository interface {
	Create(ctx context.Context, account *model.Account) error
	GetByID(ctx context.Context, id uuid.UUID) (*model.Account, error)
	GetByUserID(ctx context.Context, userID uuid.UUID) ([]*model.Account, error)
	Update(ctx context.Context, account *model.Account) error
	Delete(ctx context.Context, id uuid.UUID) error
	UpdateBalance(ctx context.Context, id uuid.UUID, balance float64) error
	GetByType(ctx context.Context, userID uuid.UUID, accountType model.AccountType) ([]*model.Account, error)
	GetActiveAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error)
}

type accountRepository struct {
	db *sql.DB
}

// NewAccountRepository creates a new account repository
func NewAccountRepository(db *sql.DB) AccountRepository {
	return &accountRepository{db: db}
}

func (r *accountRepository) Create(ctx context.Context, account *model.Account) error {
	query := `
		INSERT INTO account_service.accounts (
			id, user_id, name, type, institution_name, account_number,
			balance, currency, status, metadata, created_at, updated_at
		) VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)
	`

	_, err := r.db.ExecContext(ctx, query,
		account.ID,
		account.UserID,
		account.Name,
		account.Type,
		account.InstitutionName,
		account.AccountNumber,
		account.Balance,
		account.Currency,
		account.Status,
		account.Metadata,
		account.CreatedAt,
		account.UpdatedAt,
	)

	if err != nil {
		return fmt.Errorf("failed to create account: %w", err)
	}

	return nil
}

func (r *accountRepository) GetByID(ctx context.Context, id uuid.UUID) (*model.Account, error) {
	query := `
		SELECT id, user_id, name, type, institution_name, account_number,
		       balance, currency, status, metadata, created_at, updated_at
		FROM account_service.accounts
		WHERE id = $1
	`

	account := &model.Account{}
	err := r.db.QueryRowContext(ctx, query, id).Scan(
		&account.ID,
		&account.UserID,
		&account.Name,
		&account.Type,
		&account.InstitutionName,
		&account.AccountNumber,
		&account.Balance,
		&account.Currency,
		&account.Status,
		&account.Metadata,
		&account.CreatedAt,
		&account.UpdatedAt,
	)

	if err == pgx.ErrNoRows {
		return nil, nil
	}
	if err != nil {
		return nil, fmt.Errorf("failed to get account: %w", err)
	}

	return account, nil
}

func (r *accountRepository) GetByUserID(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	query := `
		SELECT id, user_id, name, type, institution_name, account_number,
		       balance, currency, status, metadata, created_at, updated_at
		FROM account_service.accounts
		WHERE user_id = $1
		ORDER BY created_at DESC
	`

	rows, err := r.db.QueryContext(ctx, query, userID)
	if err != nil {
		return nil, fmt.Errorf("failed to query accounts: %w", err)
	}
	defer rows.Close()

	accounts := make([]*model.Account, 0)
	for rows.Next() {
		account := &model.Account{}
		err := rows.Scan(
			&account.ID,
			&account.UserID,
			&account.Name,
			&account.Type,
			&account.InstitutionName,
			&account.AccountNumber,
			&account.Balance,
			&account.Currency,
			&account.Status,
			&account.Metadata,
			&account.CreatedAt,
			&account.UpdatedAt,
		)
		if err != nil {
			return nil, fmt.Errorf("failed to scan account: %w", err)
		}
		accounts = append(accounts, account)
	}

	return accounts, nil
}

func (r *accountRepository) Update(ctx context.Context, account *model.Account) error {
	query := `
		UPDATE account_service.accounts
		SET name = $1, type = $2, institution_name = $3, account_number = $4,
		    balance = $5, currency = $6, status = $7, metadata = $8, updated_at = $9
		WHERE id = $10
	`

	account.UpdatedAt = time.Now()
	_, err := r.db.ExecContext(ctx, query,
		account.Name,
		account.Type,
		account.InstitutionName,
		account.AccountNumber,
		account.Balance,
		account.Currency,
		account.Status,
		account.Metadata,
		account.UpdatedAt,
		account.ID,
	)

	if err != nil {
		return fmt.Errorf("failed to update account: %w", err)
	}

	return nil
}

func (r *accountRepository) Delete(ctx context.Context, id uuid.UUID) error {
	query := `DELETE FROM account_service.accounts WHERE id = $1`

	_, err := r.db.ExecContext(ctx, query, id)
	if err != nil {
		return fmt.Errorf("failed to delete account: %w", err)
	}

	return nil
}

func (r *accountRepository) UpdateBalance(ctx context.Context, id uuid.UUID, balance float64) error {
	query := `
		UPDATE account_service.accounts
		SET balance = $1, updated_at = $2
		WHERE id = $3
	`

	_, err := r.db.ExecContext(ctx, query, balance, time.Now(), id)
	if err != nil {
		return fmt.Errorf("failed to update balance: %w", err)
	}

	return nil
}

func (r *accountRepository) GetByType(ctx context.Context, userID uuid.UUID, accountType model.AccountType) ([]*model.Account, error) {
	query := `
		SELECT id, user_id, name, type, institution_name, account_number,
		       balance, currency, status, metadata, created_at, updated_at
		FROM account_service.accounts
		WHERE user_id = $1 AND type = $2
		ORDER BY created_at DESC
	`

	rows, err := r.db.QueryContext(ctx, query, userID, accountType)
	if err != nil {
		return nil, fmt.Errorf("failed to query accounts by type: %w", err)
	}
	defer rows.Close()

	accounts := make([]*model.Account, 0)
	for rows.Next() {
		account := &model.Account{}
		err := rows.Scan(
			&account.ID,
			&account.UserID,
			&account.Name,
			&account.Type,
			&account.InstitutionName,
			&account.AccountNumber,
			&account.Balance,
			&account.Currency,
			&account.Status,
			&account.Metadata,
			&account.CreatedAt,
			&account.UpdatedAt,
		)
		if err != nil {
			return nil, fmt.Errorf("failed to scan account: %w", err)
		}
		accounts = append(accounts, account)
	}

	return accounts, nil
}

func (r *accountRepository) GetActiveAccounts(ctx context.Context, userID uuid.UUID) ([]*model.Account, error) {
	query := `
		SELECT id, user_id, name, type, institution_name, account_number,
		       balance, currency, status, metadata, created_at, updated_at
		FROM account_service.accounts
		WHERE user_id = $1 AND status = 'ACTIVE'
		ORDER BY created_at DESC
	`

	rows, err := r.db.QueryContext(ctx, query, userID)
	if err != nil {
		return nil, fmt.Errorf("failed to query active accounts: %w", err)
	}
	defer rows.Close()

	accounts := make([]*model.Account, 0)
	for rows.Next() {
		account := &model.Account{}
		err := rows.Scan(
			&account.ID,
			&account.UserID,
			&account.Name,
			&account.Type,
			&account.InstitutionName,
			&account.AccountNumber,
			&account.Balance,
			&account.Currency,
			&account.Status,
			&account.Metadata,
			&account.CreatedAt,
			&account.UpdatedAt,
		)
		if err != nil {
			return nil, fmt.Errorf("failed to scan account: %w", err)
		}
		accounts = append(accounts, account)
	}

	return accounts, nil
}
