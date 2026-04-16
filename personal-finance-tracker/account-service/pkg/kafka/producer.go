package kafka

import (
	"context"
	"encoding/json"
	"fmt"

	"github.com/confluentinc/confluent-kafka-go/v2/kafka"
	"go.uber.org/zap"

	"github.com/ecommerce/finance/account-service/internal/model"
)

// Producer defines the interface for Kafka message production
type Producer interface {
	PublishAccountCreated(ctx context.Context, account *model.Account) error
	Close()
}

type producer struct {
	producer *kafka.Producer
	logger   *zap.Logger
}

// NewProducer creates a new Kafka producer
func NewProducer(brokers string) (Producer, error) {
	p, err := kafka.NewProducer(&kafka.ConfigMap{
		"bootstrap.servers": brokers,
	})
	if err != nil {
		return nil, fmt.Errorf("failed to create kafka producer: %w", err)
	}

	logger, _ := zap.NewProduction()
	
	return &producer{
		producer: p,
		logger:   logger,
	}, nil
}

func (p *producer) PublishAccountCreated(ctx context.Context, account *model.Account) error {
	event := AccountCreatedEvent{
		EventType: "account.created",
		AccountID: account.ID.String(),
		UserID:    account.UserID.String(),
		Type:      string(account.Type),
		Balance:   account.Balance,
		Currency:  account.Currency,
		Timestamp: account.CreatedAt,
	}

	return p.publish(ctx, "accounts.created", event)
}

func (p *producer) publish(ctx context.Context, topic string, event interface{}) error {
	data, err := json.Marshal(event)
	if err != nil {
		return fmt.Errorf("failed to marshal event: %w", err)
	}

	deliveryChan := make(chan kafka.Event)
	defer close(deliveryChan)

	err = p.producer.Produce(&kafka.Message{
		TopicPartition: kafka.TopicPartition{Topic: &topic, Partition: kafka.PartitionAny},
		Value:          data,
	}, deliveryChan)

	if err != nil {
		return fmt.Errorf("failed to produce message: %w", err)
	}

	// Wait for delivery report
	e := <-deliveryChan
	m := e.(*kafka.Message)

	if m.TopicPartition.Error != nil {
		return fmt.Errorf("delivery failed: %w", m.TopicPartition.Error)
	}

	p.logger.Info("Message delivered",
		zap.String("topic", *m.TopicPartition.Topic),
		zap.Int32("partition", m.TopicPartition.Partition))

	return nil
}

func (p *producer) Close() {
	p.producer.Flush(15 * 1000) // Wait up to 15 seconds for message delivery
	p.producer.Close()
}

// AccountCreatedEvent represents an account creation event
type AccountCreatedEvent struct {
	EventType string  `json:"event_type"`
	AccountID string  `json:"account_id"`
	UserID    string  `json:"user_id"`
	Type      string  `json:"type"`
	Balance   float64 `json:"balance"`
	Currency  string  `json:"currency"`
	Timestamp interface{} `json:"timestamp"`
}
