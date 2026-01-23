package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.Notification;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationResponse {
        private Long id;
        private Long userId;
        private Notification.NotificationType notificationType;
        private String title;
        private String message;
        private String titleAr;
        private String messageAr;
        private Notification.RelatedToType relatedTo;
        private Long relatedId;
        private String actionUrl;
        private Boolean isRead;
        private LocalDateTime readAt;
        private Notification.Priority priority;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationListResponse {
        private List<NotificationResponse> notifications;
        private Long unreadCount;
        private Integer totalPages;
        private Long totalElements;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateNotificationRequest {
        private Long userId;
        private Notification.NotificationType notificationType;
        private String title;
        private String message;
        private String titleAr;
        private String messageAr;
        private Notification.RelatedToType relatedTo;
        private Long relatedId;
        private String actionUrl;
        private Notification.Priority priority;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationPreferences {
        private Boolean emailNotifications;
        private Boolean newRfqNotifications;
        private Boolean bidNotifications;
        private Boolean shipmentNotifications;
        private Boolean disputeNotifications;
        private Boolean marketingNotifications;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ActivityItem {
        private String type;
        private String title;
        private String description;
        private String actionUrl;
        private String iconType;
        private LocalDateTime timestamp;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ActivityFeed {
        private List<ActivityItem> activities;
        private Boolean hasMore;
        private LocalDateTime lastActivityAt;
    }
}
