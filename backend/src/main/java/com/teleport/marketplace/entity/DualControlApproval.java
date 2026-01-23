package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Dual Control Approval Entity
 * 
 * Implements four-eyes principle for sensitive operations.
 * Required for escrow overrides, large refunds, and compliance decisions.
 * 
 * Security: Prevents single admin from executing high-risk operations.
 */
@Entity
@Table(name = "dual_control_approvals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DualControlApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false)
    private OperationType operationType;

    @Column(name = "reference_type", nullable = false)
    private String referenceType;

    @Column(name = "reference_id", nullable = false)
    private Long referenceId;

    // First approval
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "first_approver_id", nullable = false)
    private User firstApprover;

    @Column(name = "first_approved_at", nullable = false)
    private LocalDateTime firstApprovedAt;

    @Column(name = "first_approval_notes", columnDefinition = "TEXT")
    private String firstApprovalNotes;

    // Second approval
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "second_approver_id")
    private User secondApprover;

    private LocalDateTime secondApprovedAt;

    @Column(name = "second_approval_notes", columnDefinition = "TEXT")
    private String secondApprovalNotes;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ApprovalStatus status = ApprovalStatus.PENDING_SECOND;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum OperationType {
        ESCROW_OVERRIDE_RELEASE("Escrow Override Release", 24),
        LARGE_REFUND("Large Refund (>$10,000)", 48),
        ACCOUNT_SUSPENSION("Account Suspension", 24),
        DISPUTE_RESOLUTION("Dispute Resolution", 72),
        TRUST_SCORE_MANUAL_ADJUST("Trust Score Manual Adjustment", 24),
        COMPLIANCE_OVERRIDE("Compliance Override", 12);

        private final String displayName;
        private final int expiryHours;

        OperationType(String displayName, int expiryHours) {
            this.displayName = displayName;
            this.expiryHours = expiryHours;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getExpiryHours() {
            return expiryHours;
        }
    }

    public enum ApprovalStatus {
        PENDING_SECOND,
        APPROVED,
        REJECTED,
        EXPIRED
    }

    // ============================================================
    // BUSINESS LOGIC
    // ============================================================

    public static DualControlApproval initiate(
            OperationType type,
            String refType,
            Long refId,
            User firstApprover,
            String notes) {

        return DualControlApproval.builder()
                .operationType(type)
                .referenceType(refType)
                .referenceId(refId)
                .firstApprover(firstApprover)
                .firstApprovedAt(LocalDateTime.now())
                .firstApprovalNotes(notes)
                .expiresAt(LocalDateTime.now().plusHours(type.getExpiryHours()))
                .status(ApprovalStatus.PENDING_SECOND)
                .build();
    }

    public boolean canSecondApprove(User user) {
        // Second approver must be different from first
        if (firstApprover.getId().equals(user.getId())) {
            return false;
        }
        // Must not be expired
        if (isExpired()) {
            return false;
        }
        // Must be pending
        return status == ApprovalStatus.PENDING_SECOND;
    }

    public void secondApprove(User approver, String notes) {
        if (!canSecondApprove(approver)) {
            throw new IllegalStateException("Cannot approve: invalid state or same approver");
        }
        this.secondApprover = approver;
        this.secondApprovedAt = LocalDateTime.now();
        this.secondApprovalNotes = notes;
        this.status = ApprovalStatus.APPROVED;
    }

    public void reject(User rejecter, String reason) {
        this.secondApprover = rejecter;
        this.secondApprovedAt = LocalDateTime.now();
        this.secondApprovalNotes = reason;
        this.status = ApprovalStatus.REJECTED;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isFullyApproved() {
        return status == ApprovalStatus.APPROVED;
    }

    public void checkExpiry() {
        if (status == ApprovalStatus.PENDING_SECOND && isExpired()) {
            this.status = ApprovalStatus.EXPIRED;
        }
    }
}
