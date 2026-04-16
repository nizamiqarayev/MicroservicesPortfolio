package kafka

import (
	"context"
	"encoding/json"
	"fmt"

	"github.com/confluentinc/confluent-kafka-go/v2/kafka"
	"go.uber.org/zap"
)

// Consumer defines the interface for Kafka message consumption
type Consumer interface {
	Consume(ctx context.Context, topics []string) error
	Close()
}

type consumer struct {
	consumer *kafka.Consumer
	logger   *zap.Logger
	handler  MessageHandler
}

// MessageHandler defines the interface for handling Kafka messages
type MessageHandler interface {
	HandleAccountCreated(ctx context.Context, message []byte) error
}

// NewConsumer creates a new Kafka consumer
func NewConsumer(brokers string, groupID string, handler MessageHandler) (Consumer, error) {
	c, err := kafka.NewConsumer(&kafka.ConfigMap{
		"bootstrap.servers": brokers,
		"group.id":          groupID,
		"auto.offset.reset": "earliest",
	})
	if err != nil {
		return nil, fmt.Errorf("failed to create kafka consumer: %w", err)
	}

	logger, _ := zap.NewProduction()

	return &consumer{
		consumer: c,
		logger:   logger,
		handler:  handler,
	}, nil
}

func (c *consumer) Consume(ctx context.Context, topics []string) error {
	if err := c.consumer.SubscribeTopics(topics, nil); err != nil {
		return fmt.Errorf("failed to subscribe to topics: %w", err)
	}

	c.logger.Info("Consumer started", zap.Strings("topics", topics))

	for {
		select {
		case <-ctx.Done():
			c.logger.Info("Context cancelled, stopping consumer")
			return ctx.Err()
		default:
			msg, err := c.consumer.ReadMessage(-1)
			if err != nil {
				if err.(kafka.Error).Code() == kafka.ErrTimedOut {
					continue
				}
				c.logger.Error("Consumer error", zap.Error(err))
				continue
			}

			c.logger.Info("Message received",
				zap.String("topic", msg.TopicPartition.Topic),
				zap.Int32("partition", msg.TopicPartition.Partition),
				zap.Int64("offset", msg.TopicPartition.Offset))

			// Handle message based on topic
			if err := c.handleMessage(ctx, msg.Topic, msg.Value); err != nil {
				c.logger.Error("Failed to handle message", zap.Error(err))
			}
		}
	}
}

func (c *consumer) handleMessage(ctx context.Context, topic *string, value []byte) error {
	if topic == nil {
		return fmt.Errorf("topic is nil")
	}

	switch *topic {
	case "accounts.created":
		return c.handler.HandleAccountCreated(ctx, value)
	default:
		c.logger.Warn("Unknown topic", zap.String("topic", *topic))
		return nil
	}
}

func (c *consumer) Close() {
	c.consumer.Close()
}

// GenericMessage represents a generic Kafka message
type GenericMessage struct {
	EventType string `json:"event_type"`
	Data      json.RawMessage `json:"data"`
}
