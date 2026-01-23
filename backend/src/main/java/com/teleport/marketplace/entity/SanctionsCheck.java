package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sanctions screening check results.
 * Stores results of AML/KYC screening against OFAC, EU, UN, and PEP lists.
 */
@Entity
@Table(name = "sanctions_checks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SanctionsCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false)
    private String entityType; // USER, COMPANY

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "entity_name")
    private String entityName;

    @Column(name = "entity_country")
    private String entityCountry;

    @Column(name = "check_type", nullable = false)
    private String checkType; // OFAC, EU, UN, PEP, ADVERSE_MEDIA

    @Column(name = "provider")
    private String provider; // ComplyAdvantage, Refinitiv, etc.

    @Column(name = "result", nullable = false)
    private String result; // CLEAR, POTENTIAL_MATCH, CONFIRMED_MATCH

    @Column(name = "match_score", precision = 5, scale = 2)
    private Double matchScore;

    @Column(name = "match_details", columnDefinition = "jsonb")
    private String matchDetails;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "matched_lists", columnDefinition = "text[]")
    private List<String> matchedLists;

    // Review fields
    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "review_decision")
    private String reviewDecision; // CLEARED, BLOCKED, ESCALATED

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    // Scheduling
    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    @Column(name = "next_check_due")
    private LocalDateTime nextCheckDue;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
