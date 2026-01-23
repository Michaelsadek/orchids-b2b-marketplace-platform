package com.teleport.marketplace.messaging;

public interface EventConsumer {
    void handle(DomainEvent event);
    String getEventType();
}
