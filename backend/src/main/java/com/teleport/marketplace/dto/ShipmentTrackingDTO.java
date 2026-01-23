package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.Shipment;
import com.teleport.marketplace.entity.ShipmentStatusHistory;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class ShipmentTrackingDTO {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShipmentTimelineDTO {
        private Long shipmentId;
        private String trackingNumber;
        private String origin;
        private String destination;
        private Shipment.ShippingMode mode;
        private Shipment.ShipmentStatus currentStatus;
        private ShipmentStatusHistory.ShipmentMilestone currentMilestone;
        private List<TimelineEventDTO> events;
        private Integer progressPercentage;
        private String estimatedDelivery;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimelineEventDTO {
        private Long id;
        private ShipmentStatusHistory.ShipmentMilestone milestone;
        private String milestoneLabel;
        private Shipment.ShipmentStatus status;
        private String location;
        private String notes;
        private String updatedByName;
        private LocalDateTime timestamp;
        private Boolean isCompleted;
        private Boolean isCurrent;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UpdateShipmentMilestoneRequest {
        private ShipmentStatusHistory.ShipmentMilestone milestone;
        private Shipment.ShipmentStatus newStatus;
        private String location;
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShipmentNotification {
        private Long shipmentId;
        private String trackingNumber;
        private ShipmentStatusHistory.ShipmentMilestone milestone;
        private String message;
        private LocalDateTime timestamp;
    }
}
