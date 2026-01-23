package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "market_insights")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketInsight {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "product_category", nullable = false)
    private String productCategory;
    
    @Column(name = "origin_country")
    private String originCountry;
    
    @Column(name = "destination_country")
    private String destinationCountry;
    
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;
    
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false)
    private PeriodType periodType;
    
    @Column(name = "avg_price", precision = 12, scale = 2)
    private BigDecimal avgPrice;
    
    @Column(name = "min_price", precision = 12, scale = 2)
    private BigDecimal minPrice;
    
    @Column(name = "max_price", precision = 12, scale = 2)
    private BigDecimal maxPrice;
    
    @Column(name = "price_change_percent", precision = 5, scale = 2)
    private BigDecimal priceChangePercent;
    
    @Column(name = "rfq_count")
    private Integer rfqCount;
    
    @Column(name = "bid_count")
    private Integer bidCount;
    
    @Column(name = "transaction_count")
    private Integer transactionCount;
    
    @Column(name = "total_volume", precision = 15, scale = 2)
    private BigDecimal totalVolume;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "demand_indicator")
    private DemandIndicator demandIndicator;
    
    @Column(name = "is_premium_content")
    private Boolean isPremiumContent;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum PeriodType {
        DAILY,
        WEEKLY,
        MONTHLY,
        QUARTERLY,
        YEARLY
    }
    
    public enum DemandIndicator {
        VERY_LOW,
        LOW,
        MODERATE,
        HIGH,
        VERY_HIGH
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isPremiumContent == null) isPremiumContent = false;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
