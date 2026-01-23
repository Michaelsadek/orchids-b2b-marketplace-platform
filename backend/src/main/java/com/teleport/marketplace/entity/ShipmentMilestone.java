package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Shipment Milestone Entity
 * 
 * Tracks shipment progress and controls escrow release.
 * Implements ICC Incoterms 2020 milestone tracking.
 * 
 * Escrow Rules:
 * - Partial release only after milestone proof verification
 * - Admin override requires dual control approval
 */
@Entity
@Table(name = "shipment_milestones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentMilestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "milestone_type", nullable = false)
    private MilestoneType milestoneType;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MilestoneStatus status = MilestoneStatus.PENDING;

    // Proof documents
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proof_document_id")
    private OrderDocument proofDocument;

    @Enumerated(EnumType.STRING)
    private ProofType proofType;

    @Column(columnDefinition = "TEXT")
    private String proofNotes;

    // Escrow control
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal escrowReleasePercentage = BigDecimal.ZERO;

    @Builder.Default
    private Boolean escrowReleased = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escrow_release_approved_by")
    private User escrowReleaseApprovedBy;

    private LocalDateTime escrowReleaseApprovedAt;

    // Timestamps
    private LocalDate expectedDate;
    private LocalDateTime completedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum MilestoneType {
        ORDER_CONFIRMED("Order Confirmed", 0, null),
        PAYMENT_RECEIVED("Payment Received", 1, null),
        PRODUCTION_STARTED("Production Started", 2, null),
        GOODS_READY("Goods Ready", 3, ProofType.PHOTO),
        INSPECTION_PASSED("Inspection Passed", 4, ProofType.INSPECTION_REPORT),
        SHIPPED("Shipped", 5, ProofType.BILL_OF_LADING),
        IN_TRANSIT("In Transit", 6, null),
        ARRIVED_AT_PORT("Arrived at Port", 7, null),
        CUSTOMS_SUBMITTED("Customs Submitted", 8, null),
        CUSTOMS_CLEARED("Customs Cleared", 9, ProofType.CUSTOMS_CLEARANCE),
        OUT_FOR_DELIVERY("Out for Delivery", 10, null),
        DELIVERED("Delivered", 11, ProofType.DELIVERY_RECEIPT),
        ACCEPTED_BY_BUYER("Accepted by Buyer", 12, null);

        private final String displayName;
        private final int sequenceOrder;
        private final ProofType requiredProofType;

        MilestoneType(String displayName, int sequenceOrder, ProofType requiredProofType) {
            this.displayName = displayName;
            this.sequenceOrder = sequenceOrder;
            this.requiredProofType = requiredProofType;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getSequenceOrder() {
            return sequenceOrder;
        }

        public ProofType getRequiredProofType() {
            return requiredProofType;
        }

        public boolean requiresProof() {
            return requiredProofType != null;
        }
    }

    public enum MilestoneStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        SKIPPED,
        FAILED
    }

    public enum ProofType {
        BILL_OF_LADING("Bill of Lading"),
        CUSTOMS_CLEARANCE("Customs Clearance Document"),
        DELIVERY_RECEIPT("Proof of Delivery"),
        INSPECTION_REPORT("Inspection Report"),
        PHOTO("Photographic Evidence"),
        OTHER("Other Documentation");

        private final String displayName;

        ProofType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ============================================================
    // BUSINESS LOGIC
    // ============================================================

    public boolean canComplete() {
        if (status != MilestoneStatus.PENDING && status != MilestoneStatus.IN_PROGRESS) {
            return false;
        }
        // If proof is required, check that it's uploaded
        if (milestoneType.requiresProof() && proofDocument == null) {
            return false;
        }
        return true;
    }

    public void complete(User user, OrderDocument proof, String notes) {
        this.status = MilestoneStatus.COMPLETED;
        this.completedBy = user;
        this.completedDate = LocalDateTime.now();
        this.proofDocument = proof;
        this.proofNotes = notes;
        if (proof != null) {
            this.proofType = mapDocumentTypeToProofType(proof.getDocumentType());
        }
    }

    private ProofType mapDocumentTypeToProofType(OrderDocument.DocumentType docType) {
        return switch (docType) {
            case BILL_OF_LADING -> ProofType.BILL_OF_LADING;
            case CUSTOMS_DECLARATION -> ProofType.CUSTOMS_CLEARANCE;
            case INSPECTION_REPORT -> ProofType.INSPECTION_REPORT;
            default -> ProofType.OTHER;
        };
    }

    public void skip(String reason) {
        this.status = MilestoneStatus.SKIPPED;
        this.proofNotes = "Skipped: " + reason;
        this.completedDate = LocalDateTime.now();
    }

    public void approveEscrowRelease(User approver, BigDecimal percentage) {
        this.escrowReleasePercentage = percentage;
        this.escrowReleased = true;
        this.escrowReleaseApprovedBy = approver;
        this.escrowReleaseApprovedAt = LocalDateTime.now();
    }

    public boolean isComplete() {
        return status == MilestoneStatus.COMPLETED || status == MilestoneStatus.SKIPPED;
    }
}
