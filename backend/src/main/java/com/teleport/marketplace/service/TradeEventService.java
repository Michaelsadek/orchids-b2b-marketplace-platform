package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.TradeEvent;
import com.teleport.marketplace.entity.TradeEventRegistration;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.TradeEventRepository;
import com.teleport.marketplace.repository.TradeEventRegistrationRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for the Trade Event Calendar.
 * Manages event listings, search, and user registration.
 */
@Service
public class TradeEventService {
    
    private static final Logger log = LoggerFactory.getLogger(TradeEventService.class);
    
    @Autowired
    private TradeEventRepository eventRepository;
    
    @Autowired
    private TradeEventRegistrationRepository registrationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuditLogService auditLogService;
    
    /**
     * Get upcoming events.
     */
    public Page<TradeEvent> getUpcomingEvents(Pageable pageable) {
        return eventRepository.findUpcomingEvents(LocalDate.now(), pageable);
    }
    
    /**
     * Search events.
     */
    public Page<TradeEvent> searchEvents(String query, String category, String country, String industry, Pageable pageable) {
        return eventRepository.searchEvents(query, category, country, industry, LocalDate.now(), pageable);
    }
    
    /**
     * Get featured events.
     */
    public Page<TradeEvent> getFeaturedEvents(Pageable pageable) {
        return eventRepository.findByIsFeaturedTrue(pageable);
    }
    
    /**
     * Get event details.
     */
    public TradeEvent getEvent(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }
    
    /**
     * Register for an event.
     */
    @Transactional
    public TradeEventRegistration registerForEvent(Long eventId, Long userId, Long companyId, String type) {
        TradeEvent event = getEvent(eventId);
        
        Optional<TradeEventRegistration> existing = registrationRepository.findByEventIdAndUserId(eventId, userId);
        if (existing.isPresent()) {
            return existing.get();
        }
        
        // Generate ticket code
        String ticketCode = "EVT-" + eventId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        TradeEventRegistration registration = TradeEventRegistration.builder()
                .eventId(eventId)
                .userId(userId)
                .companyId(companyId)
                .registrationType(type != null ? type : "ATTENDEE")
                .status("CONFIRMED")
                .ticketCode(ticketCode)
                .build();
        
        TradeEventRegistration saved = registrationRepository.save(registration);
        
        // Update stats
        event.setAttendeeCount(event.getAttendeeCount() + 1);
        eventRepository.save(event);
        
        User user = userRepository.findById(userId).orElse(null);
        auditLogService.log(user, "EVENT_REGISTRATION", "TRADE_EVENT", eventId,
                "Registered for event: " + event.getTitle(), null, null);
        
        log.info("User {} registered for event {}", userId, eventId);
        
        return saved;
    }
    
    /**
     * Check if user is registered.
     */
    public boolean isRegistered(Long eventId, Long userId) {
        return registrationRepository.existsByEventIdAndUserId(eventId, userId);
    }
    
    /**
     * Cancel registration.
     */
    @Transactional
    public void cancelRegistration(Long eventId, Long userId) {
        TradeEventRegistration registration = registrationRepository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));
        
        registration.setStatus("CANCELLED");
        registrationRepository.save(registration);
        
        // Update stats
        TradeEvent event = getEvent(eventId);
        if (event.getAttendeeCount() > 0) {
            event.setAttendeeCount(event.getAttendeeCount() - 1);
            eventRepository.save(event);
        }
        
        log.info("User {} cancelled registration for event {}", userId, eventId);
    }
    
    /**
     * Admin: Create/Update event.
     */
    @Transactional
    public TradeEvent saveEvent(TradeEvent event) {
        return eventRepository.save(event);
    }
}
