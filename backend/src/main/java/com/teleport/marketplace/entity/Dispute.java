package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@SuppressWarnings({ "all" })
@Entity
@Table(name = "disputes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dispute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "escrow_id", nullable = false)
    private EscrowTransaction escrow;

    @ManyToOne
    @JoinColumn(name = "raised_by_id", nullable = false)
    private User raisedBy;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DisputeStatus status = DisputeStatus.OPEN;

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    public enum DisputeStatus {
        OPEN, UNDER_REVIEW, RESOLVED_RELEASED, RESOLVED_REFUNDED, RESOLVED, ESCALATED
    }

    public enum DisputeResolution {
        REFUND, RELEASE, SPLIT
    }

    public enum DisputeType {
        NON_DELIVERY, DAMAGED_GOODS, PAYMENT_ISSUE, OTHER
    }

    public enum RelatedToType {
        RFQ, ORDER, SHIPMENT
    }

    @ManyToOne
    private Company againstCompany;

    @Enumerated(EnumType.STRING)
    private RelatedToType relatedTo; // RFQ, ORDER, etc.
    private Long relatedId;

    @Enumerated(EnumType.STRING)
    private DisputeType disputeType;

    private String title;

    @Enumerated(EnumType.STRING)
    private DisputeResolution resolution;

    @ManyToOne
    private User resolvedBy;

    // Helper method aliases
    public User getOpenedBy() {
        return raisedBy;
    }

    public String getDescription() {
        return reason;
    }

    // Placeholder for messages/files if they are separate entities or element
    // collections
    @OneToMany(mappedBy = "dispute", fetch = FetchType.LAZY)
    private java.util.List<DisputeMessage> messages;

    @OneToMany(mappedBy = "dispute", fetch = FetchType.LAZY)
    private java.util.List<DisputeFile> files;

    public java.util.List<DisputeMessage> getMessages() {
        return messages != null ? messages : new java.util.ArrayList<>();
    }

    public java.util.List<DisputeFile> getFiles() {
        return files != null ? files : new java.util.ArrayList<>();
    }

    public LocalDateTime getUpdatedAt() {
        return resolveResolvedAt();
    } // Fallback

    private LocalDateTime resolveResolvedAt() {
        return resolvedAt;
    }
}
