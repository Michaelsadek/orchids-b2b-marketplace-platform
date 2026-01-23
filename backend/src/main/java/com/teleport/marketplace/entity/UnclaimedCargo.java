package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({ "all" })
@Entity
@Table(name = "unclaimed_cargo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnclaimedCargo extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_company_id", nullable = false)
    private Company shippingCompany;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;

    @Column(name = "commodity_code")
    private String commodityCode; // HS code

    @Column(name = "condition")
    private String condition; // NEW, LIKE_NEW, DAMAGED, UNKNOWN

    @Column(name = "condition_notes", columnDefinition = "TEXT")
    private String conditionNotes;

    @ElementCollection
    @CollectionTable(name = "unclaimed_cargo_images", joinColumns = @JoinColumn(name = "cargo_id"))
    @Column(name = "image_url")
    @Builder.Default
    private List<String> images = new ArrayList<>();

    @Column(name = "original_value", precision = 12, scale = 2)
    private BigDecimal originalValue;

    @Column(name = "discounted_price", precision = 12, scale = 2)
    private BigDecimal discountedPrice;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "is_negotiable")
    @Builder.Default
    private Boolean isNegotiable = true;

    @Column(precision = 10, scale = 2)
    private BigDecimal weight;

    @Column(name = "weight_unit")
    private String weightUnit; // KG, LB

    @Column(precision = 10, scale = 2)
    private BigDecimal volume;

    @Column(name = "volume_unit")
    private String volumeUnit; // CBM, CFT

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "quantity_unit")
    private String quantityUnit; // PALLETS, BOXES, CONTAINERS

    private String location; // General location string

    @Column(name = "port_name")
    private String portName;

    @Column(name = "warehouse_name")
    private String warehouseName;

    @Column(name = "days_at_location")
    private Integer daysAtLocation;

    @Column(name = "demurrage_per_day", precision = 10, scale = 2)
    private BigDecimal demurragePerDay;

    @Column(name = "available_until")
    private LocalDate availableUntil;

    @Column(name = "is_sold")
    @Builder.Default
    private boolean isSold = false;

    public void setIsSold(boolean isSold) {
        this.isSold = isSold;
    }

    @Column(name = "status")
    @Builder.Default
    private String status = "AVAILABLE"; // AVAILABLE, RESERVED, SOLD, WITHDRAWN

    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    @Column(name = "inquiry_count")
    @Builder.Default
    private Integer inquiryCount = 0;
}
