package service

import (
	"context"
	"errors"
	"fmt"

	"github.com/google/uuid"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
	"github.com/ecommerce/finance/account-service/internal/repository"
)

// Common errors
var (
	ErrInstitutionNotFound = errors.New("institution not found")
	ErrInvalidInstitution  = errors.New("invalid institution data")
)

// InstitutionService defines the interface for institution business logic
type InstitutionService interface {
	CreateInstitution(ctx context.Context, req *CreateInstitutionRequest) (*model.Institution, error)
	GetInstitution(ctx context.Context, id uuid.UUID) (*model.Institution, error)
	ListInstitutions(ctx context.Context, userID uuid.UUID) ([]*model.Institution, error)
	UpdateInstitution(ctx context.Context, id uuid.UUID, req *UpdateInstitutionRequest) (*model.Institution, error)
	DeleteInstitution(ctx context.Context, id uuid.UUID) error
}

// CreateInstitutionRequest represents a request to create an institution
type CreateInstitutionRequest struct {
	UserID  uuid.UUID `json:"user_id"`
	Name    string    `json:"name"`
	Website string    `json:"website,omitempty"`
	Phone   string    `json:"phone,omitempty"`
	Address string    `json:"address,omitempty"`
	LogoURL string    `json:"logo_url,omitempty"`
}

// UpdateInstitutionRequest represents a request to update an institution
type UpdateInstitutionRequest struct {
	Name    string `json:"name,omitempty"`
	Website string `json:"website,omitempty"`
	Phone   string `json:"phone,omitempty"`
	Address string `json:"address,omitempty"`
	LogoURL string `json:"logo_url,omitempty"`
}

type institutionService struct {
	repo   repository.InstitutionRepository
	logger *zap.Logger
}

// NewInstitutionService creates a new institution service
func NewInstitutionService(repo repository.InstitutionRepository, logger *zap.Logger) InstitutionService {
	return &institutionService{
		repo:   repo,
		logger: logger,
	}
}

func (s *institutionService) CreateInstitution(ctx context.Context, req *CreateInstitutionRequest) (*model.Institution, error) {
	// Validate request
	if err := s.validateCreateRequest(req); err != nil {
		return nil, err
	}

	// Create institution
	institution := model.NewInstitution(req.UserID, req.Name)
	institution.Website = req.Website
	institution.Phone = req.Phone
	institution.Address = req.Address
	institution.LogoURL = req.LogoURL

	if err := s.repo.Create(ctx, institution); err != nil {
		s.logger.Error("Failed to create institution", zap.Error(err), zap.Any("request", req))
		return nil, fmt.Errorf("failed to create institution: %w", err)
	}

	s.logger.Info("Institution created successfully", zap.String("institution_id", institution.ID.String()), zap.String("user_id", req.UserID.String()))
	return institution, nil
}

func (s *institutionService) GetInstitution(ctx context.Context, id uuid.UUID) (*model.Institution, error) {
	institution, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return nil, fmt.Errorf("failed to get institution: %w", err)
	}
	if institution == nil {
		return nil, ErrInstitutionNotFound
	}

	return institution, nil
}

func (s *institutionService) ListInstitutions(ctx context.Context, userID uuid.UUID) ([]*model.Institution, error) {
	institutions, err := s.repo.GetByUserID(ctx, userID)
	if err != nil {
		return nil, fmt.Errorf("failed to list institutions: %w", err)
	}

	return institutions, nil
}

func (s *institutionService) UpdateInstitution(ctx context.Context, id uuid.UUID, req *UpdateInstitutionRequest) (*model.Institution, error) {
	// Get existing institution
	institution, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return nil, fmt.Errorf("failed to get institution: %w", err)
	}
	if institution == nil {
		return nil, ErrInstitutionNotFound
	}

	// Update fields
	if req.Name != "" {
		institution.Name = req.Name
	}
	if req.Website != "" {
		institution.Website = req.Website
	}
	if req.Phone != "" {
		institution.Phone = req.Phone
	}
	if req.Address != "" {
		institution.Address = req.Address
	}
	if req.LogoURL != "" {
		institution.LogoURL = req.LogoURL
	}

	if err := s.repo.Update(ctx, institution); err != nil {
		s.logger.Error("Failed to update institution", zap.Error(err), zap.String("institution_id", id.String()))
		return nil, fmt.Errorf("failed to update institution: %w", err)
	}

	s.logger.Info("Institution updated successfully", zap.String("institution_id", id.String()))
	return institution, nil
}

func (s *institutionService) DeleteInstitution(ctx context.Context, id uuid.UUID) error {
	// Check if institution exists
	institution, err := s.repo.GetByID(ctx, id)
	if err != nil {
		return fmt.Errorf("failed to get institution: %w", err)
	}
	if institution == nil {
		return ErrInstitutionNotFound
	}

	if err := s.repo.Delete(ctx, id); err != nil {
		s.logger.Error("Failed to delete institution", zap.Error(err), zap.String("institution_id", id.String()))
		return fmt.Errorf("failed to delete institution: %w", err)
	}

	s.logger.Info("Institution deleted successfully", zap.String("institution_id", id.String()))
	return nil
}

func (s *institutionService) validateCreateRequest(req *CreateInstitutionRequest) error {
	if req.UserID == uuid.Nil {
		return errors.New("user_id is required")
	}
	if req.Name == "" {
		return errors.New("name is required")
	}
	if len(req.Name) < 2 || len(req.Name) > 100 {
		return errors.New("name must be between 2 and 100 characters")
	}
	return nil
}
