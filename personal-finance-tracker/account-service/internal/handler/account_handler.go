package handler

import (
	"errors"
	"net/http"
	"strconv"

	"github.com/google/uuid"
	"github.com/labstack/echo/v4"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
	"github.com/ecommerce/finance/account-service/internal/service"
)

// AccountHandler handles HTTP requests for account operations
type AccountHandler struct {
	service service.AccountService
	logger  *zap.Logger
}

// NewAccountHandler creates a new account handler
func NewAccountHandler(service service.AccountService, logger *zap.Logger) *AccountHandler {
	return &AccountHandler{
		service: service,
		logger:  logger,
	}
}

// RegisterRoutes registers the account routes
func (h *AccountHandler) RegisterRoutes(g *echo.Group) {
	accounts := g.Group("/accounts")
	accounts.POST("", h.CreateAccount)
	accounts.GET("", h.ListAccounts)
	accounts.GET("/:id", h.GetAccount)
	accounts.PUT("/:id", h.UpdateAccount)
	accounts.DELETE("/:id", h.DeleteAccount)
	accounts.GET("/:id/balance", h.GetBalance)
	accounts.PUT("/:id/balance", h.UpdateBalance)
	accounts.POST("/:id/close", h.CloseAccount)
	accounts.GET("/type/:type", h.GetAccountsByType)
}

// CreateAccount handles POST /api/v1/accounts
func (h *AccountHandler) CreateAccount(c echo.Context) error {
	req := new(service.CreateAccountRequest)
	if err := c.Bind(req); err != nil {
		h.logger.Warn("Invalid request body", zap.Error(err))
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_request",
			Message: "Invalid request body",
		})
	}

	account, err := h.service.CreateAccount(c.Request().Context(), req)
	if err != nil {
		h.logger.Error("Failed to create account", zap.Error(err))
		return h.errorResponse(c, err)
	}

	h.logger.Info("Account created", zap.String("account_id", account.ID.String()))
	return c.JSON(http.StatusCreated, AccountResponse{
		Success: true,
		Data:    h.toAccountDTO(account),
	})
}

// GetAccount handles GET /api/v1/accounts/:id
func (h *AccountHandler) GetAccount(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	account, err := h.service.GetAccount(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		h.logger.Error("Failed to get account", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve account",
		})
	}

	return c.JSON(http.StatusOK, AccountResponse{
		Success: true,
		Data:    h.toAccountDTO(account),
	})
}

// ListAccounts handles GET /api/v1/accounts
func (h *AccountHandler) ListAccounts(c echo.Context) error {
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
			Message: "Invalid user ID",
		})
	}

	accounts, err := h.service.ListAccounts(c.Request().Context(), userID)
	if err != nil {
		h.logger.Error("Failed to list accounts", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve accounts",
		})
	}

	response := make([]AccountDTO, len(accounts))
	for i, account := range accounts {
		response[i] = h.toAccountDTO(account)
	}

	return c.JSON(http.StatusOK, AccountsResponse{
		Success: true,
		Data:    response,
		Count:   len(accounts),
	})
}

// UpdateAccount handles PUT /api/v1/accounts/:id
func (h *AccountHandler) UpdateAccount(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	req := new(service.UpdateAccountRequest)
	if err := c.Bind(req); err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_request",
			Message: "Invalid request body",
		})
	}

	account, err := h.service.UpdateAccount(c.Request().Context(), id, req)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		h.logger.Error("Failed to update account", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to update account",
		})
	}

	return c.JSON(http.StatusOK, AccountResponse{
		Success: true,
		Data:    h.toAccountDTO(account),
	})
}

// DeleteAccount handles DELETE /api/v1/accounts/:id
func (h *AccountHandler) DeleteAccount(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	err = h.service.DeleteAccount(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		h.logger.Error("Failed to delete account", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to delete account",
		})
	}

	return c.JSON(http.StatusOK, map[string]string{
		"message": "Account deleted successfully",
	})
}

// GetBalance handles GET /api/v1/accounts/:id/balance
func (h *AccountHandler) GetBalance(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	account, err := h.service.GetAccount(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve balance",
		})
	}

	return c.JSON(http.StatusOK, BalanceResponse{
		Success: true,
		Data: BalanceDTO{
			AccountID: account.ID.String(),
			Balance:   account.Balance,
			Currency:  account.Currency,
		},
	})
}

// UpdateBalance handles PUT /api/v1/accounts/:id/balance
func (h *AccountHandler) UpdateBalance(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	req := new(UpdateBalanceRequest)
	if err := c.Bind(req); err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_request",
			Message: "Invalid request body",
		})
	}

	err = h.service.UpdateBalance(c.Request().Context(), id, req.Balance)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		h.logger.Error("Failed to update balance", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to update balance",
		})
	}

	return c.JSON(http.StatusOK, map[string]string{
		"message": "Balance updated successfully",
	})
}

// CloseAccount handles POST /api/v1/accounts/:id/close
func (h *AccountHandler) CloseAccount(c echo.Context) error {
	id, err := uuid.Parse(c.Param("id"))
	if err != nil {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_id",
			Message: "Invalid account ID",
		})
	}

	err = h.service.CloseAccount(c.Request().Context(), id)
	if err != nil {
		if errors.Is(err, service.ErrAccountNotFound) {
			return c.JSON(http.StatusNotFound, ErrorResponse{
				Error:   "not_found",
				Message: "Account not found",
			})
		}
		h.logger.Error("Failed to close account", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to close account",
		})
	}

	return c.JSON(http.StatusOK, map[string]string{
		"message": "Account closed successfully",
	})
}

// GetAccountsByType handles GET /api/v1/accounts/type/:type
func (h *AccountHandler) GetAccountsByType(c echo.Context) error {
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
			Message: "Invalid user ID",
		})
	}

	accountType := model.AccountType(c.Param("type"))
	accounts, err := h.service.GetAccountsByType(c.Request().Context(), userID, accountType)
	if err != nil {
		h.logger.Error("Failed to get accounts by type", zap.Error(err))
		return c.JSON(http.StatusInternalServerError, ErrorResponse{
			Error:   "internal_error",
			Message: "Failed to retrieve accounts",
		})
	}

	response := make([]AccountDTO, len(accounts))
	for i, account := range accounts {
		response[i] = h.toAccountDTO(account)
	}

	return c.JSON(http.StatusOK, AccountsResponse{
		Success: true,
		Data:    response,
		Count:   len(accounts),
	})
}

// Helper methods

func (h *AccountHandler) errorResponse(c echo.Context, err error) echo.Response {
	if errors.Is(err, service.ErrInvalidAccountType) {
		return c.JSON(http.StatusBadRequest, ErrorResponse{
			Error:   "invalid_account_type",
			Message: err.Error(),
		})
	}

	return c.JSON(http.StatusInternalServerError, ErrorResponse{
		Error:   "internal_error",
		Message: "An unexpected error occurred",
	})
}

func (h *AccountHandler) toAccountDTO(account *model.Account) AccountDTO {
	return AccountDTO{
		ID:              account.ID.String(),
		UserID:          account.UserID.String(),
		Name:            account.Name,
		Type:            string(account.Type),
		InstitutionName: account.InstitutionName,
		AccountNumber:   maskAccountNumber(account.AccountNumber),
		Balance:         account.Balance,
		Currency:        account.Currency,
		Status:          string(account.Status),
		CreatedAt:       account.CreatedAt.Format("2006-01-02T15:04:05Z07:00"),
		UpdatedAt:       account.UpdatedAt.Format("2006-01-02T15:04:05Z07:00"),
	}
}

func maskAccountNumber(accountNumber string) string {
	if len(accountNumber) <= 4 {
		return accountNumber
	}
	return "****" + accountNumber[len(accountNumber)-4:]
}

// DTOs

type AccountDTO struct {
	ID              string  `json:"id"`
	UserID          string  `json:"user_id"`
	Name            string  `json:"name"`
	Type            string  `json:"type"`
	InstitutionName string  `json:"institution_name"`
	AccountNumber   string  `json:"account_number"`
	Balance         float64 `json:"balance"`
	Currency        string  `json:"currency"`
	Status          string  `json:"status"`
	CreatedAt       string  `json:"created_at"`
	UpdatedAt       string  `json:"updated_at"`
}

type BalanceDTO struct {
	AccountID string  `json:"account_id"`
	Balance   float64 `json:"balance"`
	Currency  string  `json:"currency"`
}

type AccountResponse struct {
	Success bool      `json:"success"`
	Data    AccountDTO `json:"data"`
}

type AccountsResponse struct {
	Success bool       `json:"success"`
	Data    []AccountDTO `json:"data"`
	Count   int        `json:"count"`
}

type BalanceResponse struct {
	Success bool      `json:"success"`
	Data    BalanceDTO `json:"data"`
}

type ErrorResponse struct {
	Error   string `json:"error"`
	Message string `json:"message"`
}

type UpdateBalanceRequest struct {
	Balance float64 `json:"balance"`
}
