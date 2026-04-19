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

// InstitutionRepository defines the interface for institution data operations
type InstitutionRepository interface {
	Create(ctx context.Context, institution *model.Institution) error
	GetByID(ctx context.Context, id uuid.UUID) (*model.Institution, error)
	GetByUserID(ctx context.Context, userID uuid.UUID) ([]*model.Institution, error)
	Update(ctx context.Context, institution *model.Institution) error
	Delete(ctx context.Context, id uuid.UUID) error
}

type institutionRepository struct {
	db *sql.DB
}

// NewInstitutionRepository creates a new institution repository
func NewInstitutionRepository(db *sql.DB) InstitutionRepository {
	return &institutionRepository{db: db}
}

func (r *institutionRepository) Create(ctx context.Context, institution *model.Institution) error {
	query := `
		INSERT INTO account_service.institutions (
			id, user_id, name, website, phone, address, logo_url, created_at, updated_at
		) VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9)
	`

	_, err := r.db.ExecContext(ctx, query,
		institution.ID,
		institution.UserID,
		institution.Name,
		institution.Website,
		institution.Phone,
		institution.Address,
		institution.LogoURL,
		institution.CreatedAt,
		institution.UpdatedAt,
	)

	if err != nil {
		return fmt.Errorf("failed to create institution: %w", err)
	}

	return nil
}

func (r *institutionRepository) GetByID(ctx context.Context, id uuid.UUID) (*model.Institution, error) {
	query := `
		SELECT id, user_id, name, website, phone, address, logo_url, created_at, updated_at
		FROM account_service.institutions
		WHERE id = $1
	`

	institution := &model.Institution{}
	err := r.db.QueryRowContext(ctx, query, id).Scan(
		&institution.ID,
		&institution.UserID,
		&institution.Name,
		&institution.Website,
		&institution.Phone,
		&institution.Address,
		&institution.LogoURL,
		&institution.CreatedAt,
		&institution.UpdatedAt,
	)

	if err == pgx.ErrNoRows {
		return nil, nil
	}
	if err != nil {
		return nil, fmt.Errorf("failed to get institution: %w", err)
	}

	return institution, nil
}

func (r *institutionRepository) GetByUserID(ctx context.Context, userID uuid.UUID) ([]*model.Institution, error) {
	query := `
		SELECT id, user_id, name, website, phone, address, logo_url, created_at, updated_at
		FROM account_service.institutions
		WHERE user_id = $1
		ORDER BY name ASC
	`

	rows, err := r.db.QueryContext(ctx, query, userID)
	if err != nil {
		return nil, fmt.Errorf("failed to query institutions: %w", err)
	}
	defer rows.Close()

	var institutions []*model.Institution
	for rows.Next() {
		institution := &model.Institution{}
		err := rows.Scan(
			&institution.ID,
			&institution.UserID,
			&institution.Name,
			&institution.Website,
			&institution.Phone,
			&institution.Address,
			&institution.LogoURL,
			&institution.CreatedAt,
			&institution.UpdatedAt,
		)
		if err != nil {
			return nil, fmt.Errorf("failed to scan institution: %w", err)
		}
		institutions = append(institutions, institution)
	}

	if err := rows.Err(); err != nil {
		return nil, fmt.Errorf("error iterating institutions: %w", err)
	}

	return institutions, nil
}

func (r *institutionRepository) Update(ctx context.Context, institution *model.Institution) error {
	query := `
		UPDATE account_service.institutions
		SET name = $2, website = $3, phone = $4, address = $5, logo_url = $6, updated_at = $7
		WHERE id = $1
	`

	_, err := r.db.ExecContext(ctx, query,
		institution.ID,
		institution.Name,
		institution.Website,
		institution.Phone,
		institution.Address,
		institution.LogoURL,
		time.Now(),
	)

	if err != nil {
		return fmt.Errorf("failed to update institution: %w", err)
	}

	return nil
}

func (r *institutionRepository) Delete(ctx context.Context, id uuid.UUID) error {
	query := `DELETE FROM account_service.institutions WHERE id = $1`

	_, err := r.db.ExecContext(ctx, query, id)
	if err != nil {
		return fmt.Errorf("failed to delete institution: %w", err)
	}

	return nil
}
