package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipment_status_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentStatusHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentMilestone milestone;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private Shipment.ShipmentStatus previousStatus;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private Shipment.ShipmentStatus newStatus;
    
    private String location;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public enum ShipmentMilestone {
        ORDER_CONFIRMED,
        PAYMENT_RECEIVED,
        PROCESSING,
        PACKED,
        PICKED_UP,
        IN_TRANSIT,
        CUSTOMS_CLEARANCE_ORIGIN,
        CUSTOMS_CLEARANCE_DESTINATION,
        OUT_FOR_DELIVERY,
        DELIVERED,
        EXCEPTION,
        RETURNED
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (timestamp == null) timestamp = LocalDateTime.now();
    }
}
