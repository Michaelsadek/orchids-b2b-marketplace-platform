package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_milestones")
public class PaymentMilestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escrow_id", nullable = false)
    private EscrowPayment escrowPayment;

    @Enumerated(EnumType.STRING)
    @Column(name = "milestone_type", nullable = false)
    private MilestoneType milestoneType;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "percentage", precision = 5, scale = 2)
    private BigDecimal percentage;

    @Column(name = "sequence_order")
    private Integer sequenceOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MilestoneStatus status;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "released_by")
    private User releasedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "required_document_type")
    private String requiredDocumentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private VerificationDocument document;

    @Column(name = "stripe_transfer_id")
    private String stripeTransferId;

    @Column(name = "stripe_transfer_status")
    private String stripeTransferStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum MilestoneType {
        ORDER_CONFIRMED, PRODUCTION_STARTED, PRODUCTION_COMPLETED, QUALITY_CHECK_PASSED, SHIPMENT_DISPATCHED,
        CUSTOMS_CLEARED, DELIVERY_CONFIRMED, INSPECTION_APPROVED
    }

    public enum MilestoneStatus {
        PENDING, IN_PROGRESS, COMPLETED, RELEASED, DISPUTED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscrowPayment getEscrowPayment() {
        return escrowPayment;
    }

    public void setEscrowPayment(EscrowPayment e) {
        this.escrowPayment = e;
    }

    public MilestoneType getMilestoneType() {
        return milestoneType;
    }

    public void setMilestoneType(MilestoneType t) {
        this.milestoneType = t;
    }

    public String getName() {
        return name;
    }

    public void setName(String n) {
        this.name = n;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal a) {
        this.amount = a;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal p) {
        this.percentage = p;
    }

    public Integer getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(Integer o) {
        this.sequenceOrder = o;
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public void setStatus(MilestoneStatus s) {
        this.status = s;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime t) {
        this.completedAt = t;
    }

    public User getCompletedBy() {
        return completedBy;
    }

    public void setCompletedBy(User u) {
        this.completedBy = u;
    }

    public LocalDateTime getReleasedAt() {
        return releasedAt;
    }

    public void setReleasedAt(LocalDateTime t) {
        this.releasedAt = t;
    }

    public User getReleasedBy() {
        return releasedBy;
    }

    public void setReleasedBy(User u) {
        this.releasedBy = u;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String n) {
        this.notes = n;
    }

    public String getRequiredDocumentType() {
        return requiredDocumentType;
    }

    public void setRequiredDocumentType(String t) {
        this.requiredDocumentType = t;
    }

    public VerificationDocument getDocument() {
        return document;
    }

    public void setDocument(VerificationDocument d) {
        this.document = d;
    }

    public String getStripeTransferId() {
        return stripeTransferId;
    }

    public void setStripeTransferId(String id) {
        this.stripeTransferId = id;
    }

    public String getStripeTransferStatus() {
        return stripeTransferStatus;
    }

    public void setStripeTransferStatus(String s) {
        this.stripeTransferStatus = s;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime t) {
        this.updatedAt = t;
    }

    public static PaymentMilestoneBuilder builder() {
        return new PaymentMilestoneBuilder();
    }

    public static class PaymentMilestoneBuilder {
        private PaymentMilestone m = new PaymentMilestone();

        public PaymentMilestoneBuilder id(Long id) {
            m.id = id;
            return this;
        }

        public PaymentMilestoneBuilder escrowPayment(EscrowPayment e) {
            m.escrowPayment = e;
            return this;
        }

        public PaymentMilestoneBuilder milestoneType(MilestoneType t) {
            m.milestoneType = t;
            return this;
        }

        public PaymentMilestoneBuilder name(String n) {
            m.name = n;
            return this;
        }

        public PaymentMilestoneBuilder description(String d) {
            m.description = d;
            return this;
        }

        public PaymentMilestoneBuilder amount(BigDecimal a) {
            m.amount = a;
            return this;
        }

        public PaymentMilestoneBuilder percentage(BigDecimal p) {
            m.percentage = p;
            return this;
        }

        public PaymentMilestoneBuilder sequenceOrder(Integer o) {
            m.sequenceOrder = o;
            return this;
        }

        public PaymentMilestoneBuilder status(MilestoneStatus s) {
            m.status = s;
            return this;
        }

        public PaymentMilestone build() {
            return m;
        }
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null)
            status = MilestoneStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
