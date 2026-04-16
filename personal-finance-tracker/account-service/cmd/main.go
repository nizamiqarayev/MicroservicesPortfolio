package main

import (
	"context"
	"fmt"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/labstack/echo/v4"
	"github.com/labstack/echo/v4/middleware"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/handler"
	"github.com/ecommerce/finance/account-service/internal/repository"
	"github.com/ecommerce/finance/account-service/internal/service"
	"github.com/ecommerce/finance/account-service/pkg/kafka"
	"github.com/ecommerce/finance/account-service/pkg/postgres"
)

func main() {
	// Initialize logger
	logger, _ := zap.NewProduction()
	defer logger.Sync()

	logger.Info("Starting Account Service...")

	// Initialize database connection
	db, err := postgres.NewPostgresDB(getEnv("DATABASE_URL", "postgres://finance_user:finance_password@localhost:5432/finance_db?sslmode=disable"))
	if err != nil {
		logger.Fatal("Failed to connect to database", zap.Error(err))
	}
	defer db.Close()

	logger.Info("Database connection established")

	// Initialize Kafka producer
	kafkaProducer, err := kafka.NewProducer(getEnv("KAFKA_BROKERS", "localhost:9092"))
	if err != nil {
		logger.Fatal("Failed to create Kafka producer", zap.Error(err))
	}
	defer kafkaProducer.Close()

	logger.Info("Kafka producer initialized")

	// Initialize repository
	accountRepo := repository.NewAccountRepository(db)

	// Initialize service
	accountService := service.NewAccountService(accountRepo, kafkaProducer, logger)

	// Initialize handler
	accountHandler := handler.NewAccountHandler(accountService, logger)

	// Setup Echo framework
	e := echo.New()
	e.Use(middleware.Logger())
	e.Use(middleware.Recover())
	e.Use(middleware.CORS())
	e.Use(middleware.RequestID())

	// Health check endpoint
	e.GET("/health", func(c echo.Context) error {
		return c.JSON(200, map[string]string{
			"status": "healthy",
			"time":   time.Now().Format(time.RFC3339),
		})
	})

	// Register routes
	v1 := e.Group("/api/v1")
	accountHandler.RegisterRoutes(v1)

	// Start server in goroutine
	go func() {
		port := getEnv("PORT", "8081")
		logger.Info("Starting server on port", zap.String("port", port))
		if err := e.Start(":" + port); err != nil {
			logger.Error("Failed to start server", zap.Error(err))
		}
	}()

	// Wait for interrupt signal
	quit := make(chan os.Signal, 1)
	signal.Notify(quit, syscall.SIGINT, syscall.SIGTERM)
	<-quit

	logger.Info("Shutting down server...")

	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()

	if err := e.Shutdown(ctx); err != nil {
		logger.Fatal("Server forced to shutdown", zap.Error(err))
	}

	logger.Info("Account Service stopped")
}

func getEnv(key, defaultValue string) string {
	if value := os.Getenv(key); value != "" {
		return value
	}
	return defaultValue
}
