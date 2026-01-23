package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Freight Quote entity for shipping rate quotes.
 */
@Entity
@Table(name = "freight_quotes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreightQuote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rfq_id")
    private Long rfqId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "requested_by")
    private Long requestedBy;

    // Route
    @Column(name = "origin_port")
    private String originPort;

    @Column(name = "origin_country")
    private String originCountry;

    @Column(name = "destination_port")
    private String destinationPort;

    @Column(name = "destination_country")
    private String destinationCountry;

    // Shipment details
    @Column(name = "transport_mode", nullable = false)
    private String transportMode; // SEA, AIR, RAIL, ROAD

    @Column(name = "container_type")
    private String containerType; // 20FT, 40FT, 40HC, LCL

    @Column(name = "weight_kg", precision = 12, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "volume_cbm", precision = 12, scale = 3)
    private BigDecimal volumeCbm;

    @Column(name = "is_hazardous")
    private Boolean isHazardous = false;

    @Column(name = "commodity_description", columnDefinition = "TEXT")
    private String commodityDescription;

    // Quote details
    @Column(name = "carrier_name")
    private String carrierName;

    @Column(name = "carrier_code")
    private String carrierCode;

    @Column(name = "quoted_price", precision = 12, scale = 2)
    private BigDecimal quotedPrice;

    @Column(name = "currency")
    private String currency = "USD";

    @Column(name = "transit_days")
    private Integer transitDays;

    @Column(name = "valid_until")
    private LocalDateTime validUntil;

    // Provider
    @Column(name = "quote_provider")
    private String quoteProvider;

    @Column(name = "provider_quote_id")
    private String providerQuoteId;

    // Status
    @Column(name = "status")
    private String status = "ACTIVE"; // ACTIVE, EXPIRED, BOOKED, CANCELLED

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
