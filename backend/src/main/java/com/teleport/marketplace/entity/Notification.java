package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    private NotificationType notificationType;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "title_ar")
    private String titleAr;
    
    @Column(name = "message_ar", columnDefinition = "TEXT")
    private String messageAr;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "related_to")
    private RelatedToType relatedTo;
    
    @Column(name = "related_id")
    private Long relatedId;
    
    @Column(name = "action_url")
    private String actionUrl;
    
    @Column(name = "is_read")
    private Boolean isRead;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
    
    @Column(name = "is_email_sent")
    private Boolean isEmailSent;
    
    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;
    
    @Enumerated(EnumType.STRING)
    private Priority priority;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public enum NotificationType {
        NEW_RFQ,
        NEW_BID,
        BID_ACCEPTED,
        BID_REJECTED,
        SHIPMENT_UPDATE,
        SHIPMENT_DELIVERED,
        DISPUTE_OPENED,
        DISPUTE_UPDATE,
        DISPUTE_RESOLVED,
        MESSAGE_RECEIVED,
        DOCUMENT_UPLOADED,
        PAYMENT_RECEIVED,
        PAYMENT_RELEASED,
        COMPANY_VERIFIED,
        BADGE_AWARDED,
        COMPLIANCE_ALERT,
        SYSTEM_ANNOUNCEMENT
    }
    
    public enum RelatedToType {
        RFQ,
        BID,
        SHIPMENT,
        DISPUTE,
        MESSAGE,
        COMPANY,
        PRODUCT,
        PAYMENT,
        DOCUMENT
    }
    
    public enum Priority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
        if (isEmailSent == null) isEmailSent = false;
        if (priority == null) priority = Priority.NORMAL;
    }
}
