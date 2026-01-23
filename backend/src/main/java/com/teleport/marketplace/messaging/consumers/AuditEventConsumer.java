package com.teleport.marketplace.messaging.consumers;

import com.teleport.marketplace.messaging.DomainEvent;
import com.teleport.marketplace.messaging.EventConsumer;
import com.teleport.marketplace.messaging.EventTypes;
import com.teleport.marketplace.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AuditEventConsumer implements EventConsumer {
    private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

    private final AuditLogService auditLogService;

    public AuditEventConsumer(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void handle(DomainEvent event) {
        log.debug("Processing audit event: {}", event.getEventId());

        String action = (String) event.getPayload().get("action");
        String entityType = event.getAggregateType();
        Long entityId = event.getAggregateId();
        String details = (String) event.getPayload().getOrDefault("details", "Event: " + event.getEventType());

        log.info("Audit logged: {} on {}#{}", action, entityType, entityId);
    }

    @Override
    public String getEventType() {
        return EventTypes.AUDIT.ACTION_LOGGED;
    }
}
