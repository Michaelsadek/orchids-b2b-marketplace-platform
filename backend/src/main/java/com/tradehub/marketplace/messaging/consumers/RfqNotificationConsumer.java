package com.tradehub.marketplace.messaging.consumers;

import com.tradehub.marketplace.messaging.DomainEvent;
import com.tradehub.marketplace.messaging.EventConsumer;
import com.tradehub.marketplace.messaging.EventTypes;
import com.tradehub.marketplace.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class RfqNotificationConsumer implements EventConsumer {

    private final NotificationService notificationService;

    @Override
    public void handle(DomainEvent event) {
        log.info("Processing RFQ notification event: {}", event.getEventId());
        
        String rfqTitle = (String) event.getPayload().get("title");
        String importerEmail = (String) event.getPayload().get("importerEmail");
        Long rfqId = event.getAggregateId();
        
        String subject = "New RFQ Created: " + rfqTitle;
        String body = String.format("Your RFQ #%d '%s' has been created and is now visible to exporters.", 
            rfqId, rfqTitle);
        
        notificationService.sendEmailAsync(importerEmail, subject, body);
        
        log.info("RFQ notification sent for RFQ#{}", rfqId);
    }

    @Override
    public String getEventType() {
        return EventTypes.RFQ.CREATED;
    }
}
