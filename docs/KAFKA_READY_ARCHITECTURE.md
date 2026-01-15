# Kafka-Ready Async Architecture Design
## TradeHub B2B Marketplace

## 1. Architecture Overview

The platform uses an **event-driven architecture** within the monolith, providing:
- Decoupled components via domain events
- Asynchronous processing of heavy tasks
- Kafka-compatible interfaces for future migration

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Spring Boot Monolith                            │
├────────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  ┌─────────────┐    ┌──────────────────┐    ┌─────────────────────┐   │
│  │  Controller │───▶│     Service      │───▶│   EventPublisher    │   │
│  └─────────────┘    └──────────────────┘    └──────────┬──────────┘   │
│                                                        │              │
│                                                        ▼              │
│  ┌────────────────────────────────────────────────────────────────┐   │
│  │                    Internal Event Bus                          │   │
│  │            (Spring ApplicationEventPublisher)                  │   │
│  │                                                                │   │
│  │   Future: Replace with Kafka Producer                          │   │
│  └────────────────────────────────────────────────────────────────┘   │
│                                │                                      │
│         ┌──────────────────────┼──────────────────────┐               │
│         ▼                      ▼                      ▼               │
│  ┌──────────────┐    ┌──────────────────┐    ┌──────────────────┐    │
│  │ Notification │    │  Audit Logger    │    │  Trade Score     │    │
│  │   Consumer   │    │    Consumer      │    │   Calculator     │    │
│  └──────────────┘    └──────────────────┘    └──────────────────┘    │
│         │                      │                      │               │
│         ▼                      ▼                      ▼               │
│  ┌──────────────┐    ┌──────────────────┐    ┌──────────────────┐    │
│  │ Email/SMS    │    │   Audit DB       │    │   Score DB       │    │
│  └──────────────┘    └──────────────────┘    └──────────────────┘    │
│                                                                        │
└────────────────────────────────────────────────────────────────────────┘
```

## 2. Event Schema Definitions

### 2.1 Base Event Structure
```json
{
  "eventId": "uuid-v4",
  "eventType": "rfq.created",
  "aggregateType": "RFQ",
  "aggregateId": 12345,
  "timestamp": "2026-01-04T10:30:00Z",
  "source": "tradehub-marketplace",
  "payload": { },
  "metadata": {
    "correlationId": "uuid-v4",
    "userId": "123",
    "traceId": "trace-123"
  }
}
```

### 2.2 Event Types by Domain

| Domain | Event Type | Trigger | Consumers |
|--------|-----------|---------|-----------|
| **RFQ** | `rfq.created` | New RFQ submitted | Notification, Matching |
| **RFQ** | `rfq.bid.received` | Bid submitted | Notification, Audit |
| **Shipment** | `shipment.status.changed` | Status update | Notification, WebSocket |
| **User** | `user.registered` | New registration | Email, Trade Score |
| **Escrow** | `escrow.funded` | Payment received | Notification, Audit |
| **Document** | `document.uploaded` | File uploaded | Virus Scan, Audit |

## 3. Producer/Consumer Design

### 3.1 Event Publishing Pattern
```java
// Service Layer - Publishing Events
@Service
public class RFQService {
    private final EventPublisher eventPublisher;
    
    @Transactional
    public RFQ createRFQ(CreateRFQRequest request, User user) {
        RFQ rfq = rfqRepository.save(buildRFQ(request, user));
        
        // Publish event asynchronously
        eventPublisher.publish(DomainEvent.create(
            EventTypes.RFQ.CREATED,
            "RFQ",
            rfq.getId(),
            Map.of(
                "title", rfq.getTitle(),
                "importerEmail", user.getEmail(),
                "category", rfq.getProductCategory()
            )
        ));
        
        return rfq;
    }
}
```

### 3.2 Event Consumption Pattern
```java
// Consumer - Handles Events Asynchronously
@Component
public class RfqNotificationConsumer implements EventConsumer {
    
    @Override
    public void handle(DomainEvent event) {
        // Process event (send email, update cache, etc.)
    }
    
    @Override
    public String getEventType() {
        return EventTypes.RFQ.CREATED;
    }
}
```

## 4. Retry & Failure Handling

### 4.1 Retry Strategy
```
┌─────────────────────────────────────────────────────────────┐
│                    Event Processing Flow                    │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  Event Received                                             │
│       │                                                     │
│       ▼                                                     │
│  ┌─────────────┐                                            │
│  │   Process   │──────────Success────────▶ Complete         │
│  └─────────────┘                                            │
│       │                                                     │
│     Failure                                                 │
│       │                                                     │
│       ▼                                                     │
│  ┌─────────────┐                                            │
│  │  Retry #1   │──────────Success────────▶ Complete         │
│  │  (1 sec)    │                                            │
│  └─────────────┘                                            │
│       │                                                     │
│     Failure                                                 │
│       │                                                     │
│       ▼                                                     │
│  ┌─────────────┐                                            │
│  │  Retry #2   │──────────Success────────▶ Complete         │
│  │  (5 sec)    │                                            │
│  └─────────────┘                                            │
│       │                                                     │
│     Failure                                                 │
│       │                                                     │
│       ▼                                                     │
│  ┌─────────────┐                                            │
│  │  Retry #3   │──────────Success────────▶ Complete         │
│  │  (30 sec)   │                                            │
│  └─────────────┘                                            │
│       │                                                     │
│     Failure                                                 │
│       │                                                     │
│       ▼                                                     │
│  ┌─────────────┐                                            │
│  │   Dead      │──────────▶ Manual Review / Alert           │
│  │   Letter    │                                            │
│  └─────────────┘                                            │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 4.2 Idempotency Strategy
- Each event has a unique `eventId` (UUID)
- Consumers track processed event IDs in a database table
- Before processing, check if eventId already exists
- Use database transactions to ensure atomicity

```sql
CREATE TABLE processed_events (
    event_id VARCHAR(36) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_processed_events_type (event_type, processed_at)
);
```

## 5. Kafka Migration Path

### 5.1 Phase 1: Current (In-Memory)
- Use Spring's `ApplicationEventPublisher`
- `@Async` for non-blocking processing
- Single instance deployment

### 5.2 Phase 2: Redis-Backed
- Replace with Redis Pub/Sub or Redis Streams
- Enables multi-instance deployment
- Add persistent event log

### 5.3 Phase 3: Kafka
- Deploy Kafka cluster
- Swap `InMemoryEventPublisher` for `KafkaEventPublisher`
- No changes to consumer logic

```java
// Future Kafka Implementation
@Service
@ConditionalOnProperty(name = "messaging.type", havingValue = "kafka")
public class KafkaEventPublisher implements EventPublisher {
    
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
    
    @Override
    public void publish(DomainEvent event) {
        kafkaTemplate.send(event.getEventType(), event);
    }
    
    @Override
    public void publish(String topic, DomainEvent event) {
        kafkaTemplate.send(topic, event.getAggregateId().toString(), event);
    }
}
```

## 6. Topic/Queue Design for Kafka

| Topic | Partitions | Retention | Consumers |
|-------|------------|-----------|-----------|
| `tradehub.rfq.events` | 6 | 7 days | RFQ Service, Notification |
| `tradehub.shipment.events` | 6 | 7 days | Shipment Service, WebSocket |
| `tradehub.user.events` | 3 | 30 days | User Service, Analytics |
| `tradehub.audit.events` | 3 | 90 days | Audit Service |
| `tradehub.notification.events` | 6 | 3 days | Email, SMS, Push |

## 7. Back-Pressure Handling

### 7.1 Application Level
- Thread pool queue capacity limits
- Reject policy: CallerRunsPolicy (slows down producer)
- Circuit breaker on external services

### 7.2 Future Kafka Level
- Consumer lag monitoring
- Auto-scaling consumers based on lag
- Pause partitions when overwhelmed

---
*Document Version: 1.0 | Last Updated: 2026-01-04*
