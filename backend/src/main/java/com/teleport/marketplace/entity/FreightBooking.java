package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Freight Booking entity for booked shipments.
 */
@Entity
@Table(name = "freight_bookings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreightBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quote_id")
    private Long quoteId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "booked_by")
    private Long bookedBy;

    // Booking details
    @Column(name = "booking_reference")
    private String bookingReference;

    @Column(name = "carrier_booking_id")
    private String carrierBookingId;

    // Financials
    @Column(name = "total_cost", precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "our_commission", precision = 10, scale = 2)
    private BigDecimal ourCommission;

    @Column(name = "commission_rate", precision = 5, scale = 4)
    private BigDecimal commissionRate;

    // Status
    @Column(name = "status")
    private String status = "PENDING"; // PENDING, CONFIRMED, IN_TRANSIT, DELIVERED, CANCELLED

    // Dates
    @Column(name = "pickup_date")
    private LocalDate pickupDate;

    @Column(name = "estimated_arrival")
    private LocalDate estimatedArrival;

    @Column(name = "actual_arrival")
    private LocalDate actualArrival;

    // Documents
    @Column(name = "bill_of_lading")
    private String billOfLading;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
