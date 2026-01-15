package com.tradehub.marketplace.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class DomainEvent {

    private String eventId;
    private String eventType;
    private String aggregateType;
    private Long aggregateId;
    private Instant timestamp;
    private String source;
    private Map<String, Object> payload;
    private Map<String, String> metadata;

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public void setAggregateType(String aggregateType) {
        this.aggregateType = aggregateType;
    }

    public Long getAggregateId() {
        return aggregateId;
    }

    public void setAggregateId(Long aggregateId) {
        this.aggregateId = aggregateId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }

    public static DomainEventBuilder builder() {
        return new DomainEventBuilder();
    }

    public static class DomainEventBuilder {
        private DomainEvent event = new DomainEvent();

        public DomainEventBuilder eventId(String id) {
            event.eventId = id;
            return this;
        }

        public DomainEventBuilder eventType(String t) {
            event.eventType = t;
            return this;
        }

        public DomainEventBuilder aggregateType(String t) {
            event.aggregateType = t;
            return this;
        }

        public DomainEventBuilder aggregateId(Long id) {
            event.aggregateId = id;
            return this;
        }

        public DomainEventBuilder timestamp(Instant t) {
            event.timestamp = t;
            return this;
        }

        public DomainEventBuilder source(String s) {
            event.source = s;
            return this;
        }

        public DomainEventBuilder payload(Map<String, Object> p) {
            event.payload = p;
            return this;
        }

        public DomainEvent build() {
            return event;
        }
    }
}
