package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Registration for a trade event.
 */
@Entity
@Table(name = "trade_event_registrations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeEventRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "company_id")
    private Long companyId;

    @Column(name = "registration_type")
    private String registrationType; // ATTENDEE, EXHIBITOR, SPEAKER

    @Column(name = "status")
    @Builder.Default
    private String status = "CONFIRMED"; // CONFIRMED, CANCELLED, WAITLISTED

    @Column(name = "ticket_code")
    private String ticketCode;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
