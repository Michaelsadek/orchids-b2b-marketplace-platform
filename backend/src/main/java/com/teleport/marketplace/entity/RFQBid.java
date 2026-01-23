package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "rfq_bids")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RFQBid extends BaseEntity {

    public enum BidStatus {
        PENDING, ACCEPTED, REJECTED
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfq_id", nullable = false)
    private RFQ rfq;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exporter_id", nullable = false)
    private User exporter;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "delivery_time")
    private String deliveryTime;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private BidStatus status = BidStatus.PENDING;

    public Company getExporterCompany() {
        return this.exporter != null ? this.exporter.getCompany() : null;
    }
}
