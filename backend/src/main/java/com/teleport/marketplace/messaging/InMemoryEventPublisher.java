package com.teleport.marketplace.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class InMemoryEventPublisher implements EventPublisher {

    private final ApplicationEventPublisher springEventPublisher;
    private final Map<String, List<EventConsumer>> consumers = new ConcurrentHashMap<>();

    @Override
    @Async("taskExecutor")
    public void publish(DomainEvent event) {
        log.info("Publishing event: {} for aggregate: {}#{}", 
            event.getEventType(), event.getAggregateType(), event.getAggregateId());
        
        springEventPublisher.publishEvent(event);
        
        notifyConsumers(event);
    }

    @Override
    @Async("taskExecutor")
    public void publish(String topic, DomainEvent event) {
        log.info("Publishing event to topic [{}]: {} for aggregate: {}#{}", 
            topic, event.getEventType(), event.getAggregateType(), event.getAggregateId());
        
        springEventPublisher.publishEvent(event);
        
        notifyConsumers(event);
    }

    private void notifyConsumers(DomainEvent event) {
        List<EventConsumer> eventConsumers = consumers.get(event.getEventType());
        if (eventConsumers != null) {
            for (EventConsumer consumer : eventConsumers) {
                try {
                    consumer.handle(event);
                } catch (Exception e) {
                    log.error("Error processing event {} by consumer: {}", 
                        event.getEventId(), consumer.getClass().getSimpleName(), e);
                }
            }
        }
    }

    public void registerConsumer(EventConsumer consumer) {
        consumers.computeIfAbsent(consumer.getEventType(), k -> new java.util.ArrayList<>())
            .add(consumer);
        log.info("Registered consumer {} for event type: {}", 
            consumer.getClass().getSimpleName(), consumer.getEventType());
    }
}
