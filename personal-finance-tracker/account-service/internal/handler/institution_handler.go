package handler

import (
	"errors"
	"net/http"

	"github.com/google/uuid"
	"github.com/labstack/echo/v4"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
	"github.com/ecommerce/finance/account-service/internal/service"
)

// InstitutionHandler handles HTTP requests for institution operations
type InstitutionHandler struct {
	service service.InstitutionService
	logger  *zap.Logger
}

// NewInstitutionHandler creates a new institution handler
func NewInstitutionHandler(service service.InstitutionService, logger *zap.Logger) *InstitutionHandler {
	return &InstitutionHandler{
		service: service,
		logger:  logger,
	}
}

// RegisterRoutes registers the institution routes
func (h *InstitutionHandler) RegisterRoutes(g *echo.Group) {
	institutions := g.Group("/institutions")
	institutions.POST("", h.CreateInstitution)
	institutions.GET("", h.ListInstitutions)
	institutions.GET("/:id", h.GetInstitution)
	institutions.PUT("/:id", h.UpdateInstitution)
	institutions.DELETE("/:id", h.DeleteInstitution)
}

// CreateInstitution handles POST /api/v1/institutions
func (h *InstitutionHandler) CreateInstitution(c echo.Context) error {
	req := new(service.CreateInstitutionRequest)
	if err := c.Bind(req); err != nil {
		h.logger.Warn("Invalid request body", zap.Error(err))
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_request",
			Message: "Invalid request body",
		})
	}

	institution, err := h.service.CreateInstitution(c.Request().Context(), req)
	if err != nil {
		h.logger.Error("Failed to create institution", zap.Error(err))
		return h.errorResponse(c, err)
	}

	h.logger.Info("Institution created", zap.String("institution_id", institution.ID.String()))
	return c.JSON(http.StatusCreated, InstitutionResponse{
		Success: true,
		Data:    h.toInstitutionDTO(institution),
	})
}

// GetInstitution handles GET /api/v1/institutions/:id
func (h *InstitutionHandler) GetInstitution(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid institution ID",
		})
	}

	institution, err := h.service.GetInstitution(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrInstitutionNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Institution not found",
			})
		}
		h.logger.Error("Failed to get institution", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve institution",
		})
	}

	return c.JSON(http.StatusOK, InstitutionResponse{
		Success: true,
		Data:    h.toInstitutionDTO(institution),
	})
}

// ListInstitutions handles GET /api/v1/institutions
func (h *InstitutionHandler) ListInstitutions(c echo.Context) error {
	userIDStr := c.QueryParam("user_id")
	if userIDStr == "" {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "missing_user_id",
			Message: "user_id query parameter is required",
		})
	}

	userID, err := uuid.Parse(userIDStr)
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_user_id",
			Message: "Invalid user_id format",
		})
	}

	institutions, err := h.service.ListInstitutions(c.Request().Context(), userID)
	if err != nil {
		h.logger.Error("Failed to list institutions", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve institutions",
		})
	}

	return c.JSON(http.StatusOK, InstitutionsResponse{
		Success: true,
		Data:    h.toInstitutionsDTO(institutions),
	})
}

// UpdateInstitution handles PUT /api/v1/institutions/:id
func (h *InstitutionHandler) UpdateInstitution(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid institution ID",
		})
	}

	req := new(service.UpdateInstitutionRequest)
	if err := c.Bind(req); err != nil {
		h.logger.Warn("Invalid request body", zap.Error(err))
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_request",
			Message: "Invalid request body",
		})
	}

	institution, err := h.service.UpdateInstitution(c.Request().Context(), id, req)
	if err != nil {
		if errors.Is(err, service.ErrInstitutionNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Institution not found",
			})
		}
		h.logger.Error("Failed to update institution", zap.Error(err))
		return h.errorResponse(c, err)
	}

	h.logger.Info("Institution updated", zap.String("institution_id", id.String()))
	return c.JSON(http.StatusOK, InstitutionResponse{
		Success: true,
		Data:    h.toInstitutionDTO(institution),
	})
}

// DeleteInstitution handles DELETE /api/v1/institutions/:id
func (h *InstitutionHandler) DeleteInstitution(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid institution ID",
		})
	}

	err = h.service.DeleteInstitution(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrInstitutionNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Institution not found",
			})
		}
		h.logger.Error("Failed to delete institution", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to delete institution",
		})
	}

	h.logger.Info("Institution deleted", zap.String("institution_id", id.String()))
	return c.JSON(http.StatusNoContent, nil)
}

func (h *InstitutionHandler) errorResponse(c echo.Context, err error) error {
	if errors.Is(err, service.ErrInstitutionNotFound) {
		return c.JSON(http.StatusNotFound, ErrorResponse{
			Error:   "not_found",
			Message: "Institution not found",
		})
	}
	return c.JSON(http.StatusInternalServerError, ErrorResponse{
		Error:   "internal_error",
		Message: "An internal error occurred",
	})
}

// DTOs

// InstitutionResponse represents an institution response
type InstitutionResponse struct {
	Success bool            `json:"success"`
	Data    *InstitutionDTO `json:"data"`
}

// InstitutionsResponse represents a list of institutions response
type InstitutionsResponse struct {
	Success bool              `json:"success"`
	Data    []*InstitutionDTO `json:"data"`
}

// InstitutionDTO represents an institution data transfer object
type InstitutionDTO struct {
	ID        uuid.UUID `json:"id"`
	UserID    uuid.UUID `json:"user_id"`
	Name      string    `json:"name"`
	Website   string    `json:"website,omitempty"`
	Phone     string    `json:"phone,omitempty"`
	Address   string    `json:"address,omitempty"`
	LogoURL   string    `json:"logo_url,omitempty"`
	CreatedAt string    `json:"created_at"`
	UpdatedAt string    `json:"updated_at"`
}

func (h *InstitutionHandler) toInstitutionDTO(institution *model.Institution) *InstitutionDTO {
	return &InstitutionDTO{
		ID:        institution.ID,
		UserID:    institution.UserID,
		Name:      institution.Name,
		Website:   institution.Website,
		Phone:     institution.Phone,
		Address:   institution.Address,
		LogoURL:   institution.LogoURL,
		CreatedAt: institution.CreatedAt.Format("2006-01-02T15:04:05Z"),
		UpdatedAt: institution.UpdatedAt.Format("2006-01-02T15:04:05Z"),
	}
}

func (h *InstitutionHandler) toInstitutionsDTO(institutions []*model.Institution) []*InstitutionDTO {
	result := make([]*InstitutionDTO, len(institutions))
	for i, institution := range institutions {
		result[i] = h.toInstitutionDTO(institution)
	}
	return result
}

// ErrorResponse represents an error response
type ErrorResponse struct {
	Error   string `json:"error"`
	Message string `json:"message"`
}
