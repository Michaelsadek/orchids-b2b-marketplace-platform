package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Trust Score History Entity
 * 
 * Tracks all changes to company trust scores for audit and analytics.
 * Part of the Trust & Risk Scoring system (OECD Digital Trust guidelines).
 */
@Entity
@Table(name = "trust_score_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrustScoreHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "score_before", nullable = false)
    private Integer scoreBefore;

    @Column(name = "score_after", nullable = false)
    private Integer scoreAfter;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_reason", nullable = false)
    private ChangeReason changeReason;

    @Column(name = "change_amount", nullable = false)
    private Integer changeAmount;

    private String referenceType;
    private Long referenceId;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum ChangeReason {
        DOCUMENT_VERIFIED(10, "Legal document verified"),
        DOCUMENT_REJECTED(-5, "Legal document rejected"),
        TRANSACTION_COMPLETED(5, "Transaction completed successfully"),
        TRANSACTION_CANCELLED(-2, "Transaction cancelled"),
        DISPUTE_OPENED(-10, "Dispute opened against company"),
        DISPUTE_WON(5, "Dispute resolved in company's favor"),
        DISPUTE_LOST(-20, "Dispute resolved against company"),
        ON_TIME_DELIVERY(3, "Order delivered on time"),
        LATE_DELIVERY(-5, "Order delivered late"),
        POSITIVE_REVIEW(2, "Positive review received"),
        NEGATIVE_REVIEW(-3, "Negative review received"),
        COMPLIANCE_VIOLATION(-25, "Compliance violation detected"),
        MANUAL_ADJUSTMENT(0, "Manual adjustment by admin");

        private final int defaultChange;
        private final String description;

        ChangeReason(int defaultChange, String description) {
            this.defaultChange = defaultChange;
            this.description = description;
        }

        public int getDefaultChange() {
            return defaultChange;
        }

        public String getDescription() {
            return description;
        }
    }

    // ============================================================
    // FACTORY METHODS
    // ============================================================

    public static TrustScoreHistory create(
            Company company,
            ChangeReason reason,
            String refType,
            Long refId,
            User createdBy) {

        int currentScore = company.getTrustScore() != null ? company.getTrustScore() : 0;
        int change = reason.getDefaultChange();
        int newScore = Math.max(0, Math.min(100, currentScore + change)); // Clamp 0-100

        return TrustScoreHistory.builder()
                .company(company)
                .scoreBefore(currentScore)
                .scoreAfter(newScore)
                .changeReason(reason)
                .changeAmount(change)
                .referenceType(refType)
                .referenceId(refId)
                .createdBy(createdBy)
                .build();
    }

    public static TrustScoreHistory createManual(
            Company company,
            int changeAmount,
            String notes,
            User admin) {

        int currentScore = company.getTrustScore() != null ? company.getTrustScore() : 0;
        int newScore = Math.max(0, Math.min(100, currentScore + changeAmount));

        return TrustScoreHistory.builder()
                .company(company)
                .scoreBefore(currentScore)
                .scoreAfter(newScore)
                .changeReason(ChangeReason.MANUAL_ADJUSTMENT)
                .changeAmount(changeAmount)
                .notes(notes)
                .createdBy(admin)
                .build();
    }
}
