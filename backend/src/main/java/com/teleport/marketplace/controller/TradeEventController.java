package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.TradeEvent;
import com.teleport.marketplace.entity.TradeEventRegistration;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.TradeEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Trade Event Calendar", description = "Endpoints for trade shows and networking events")
public class TradeEventController {

    @Autowired
    private TradeEventService eventService;

    @Operation(summary = "Get upcoming events")
    @GetMapping
    public ResponseEntity<Page<TradeEvent>> getUpcomingEvents(
            @PageableDefault(size = 20, sort = "startDate", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(eventService.getUpcomingEvents(pageable));
    }

    @Operation(summary = "Search events")
    @GetMapping("/search")
    public ResponseEntity<Page<TradeEvent>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String industry,
            @PageableDefault(size = 20, sort = "startDate", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<TradeEvent> results = eventService.searchEvents(query, category, country, industry, pageable);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Get featured events")
    @GetMapping("/featured")
    public ResponseEntity<Page<TradeEvent>> getFeatured(
            @PageableDefault(size = 5) Pageable pageable) {
        return ResponseEntity.ok(eventService.getFeaturedEvents(pageable));
    }

    @Operation(summary = "Get event details")
    @GetMapping("/{id}")
    public ResponseEntity<TradeEvent> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    @Operation(summary = "Register for event")
    @PostMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TradeEventRegistration> register(
            @PathVariable Long id,
            @RequestBody RegistrationRequest request,
            @CurrentUser UserDetailsImpl currentUser) {

        // Long companyId = currentUser.getCompanyId(); // TODO: get real ID
        Long companyId = null;

        TradeEventRegistration registration = eventService.registerForEvent(
                id, currentUser.getId(), companyId, request.getType());

        return ResponseEntity.ok(registration);
    }

    @Operation(summary = "Cancel registration")
    @DeleteMapping("/{id}/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> cancelRegistration(
            @PathVariable Long id,
            @CurrentUser UserDetailsImpl currentUser) {

        eventService.cancelRegistration(id, currentUser.getId());
        return ResponseEntity.ok().build();
    }

    @Data
    public static class RegistrationRequest {
        private String type; // ATTENDEE, EXHIBITOR
    }
}
