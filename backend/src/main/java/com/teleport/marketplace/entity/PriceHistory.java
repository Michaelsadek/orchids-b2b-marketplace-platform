package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    
    @Column(name = "product_category")
    private String productCategory;
    
    @Column(name = "hs_code")
    private String hsCode;
    
    @Column(name = "origin_country")
    private String originCountry;
    
    @Column(name = "destination_country")
    private String destinationCountry;
    
    @Column(name = "price", precision = 12, scale = 2, nullable = false)
    private BigDecimal price;
    
    @Column(length = 3)
    private String currency;
    
    private Integer quantity;
    
    private String unit;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "price_type")
    private PriceType priceType;
    
    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;
    
    @Column(name = "source_type")
    @Enumerated(EnumType.STRING)
    private SourceType sourceType;
    
    @Column(name = "source_id")
    private Long sourceId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public enum PriceType {
        RFQ_TARGET,
        BID_PRICE,
        TRANSACTION_PRICE,
        LISTED_PRICE
    }
    
    public enum SourceType {
        RFQ,
        BID,
        PRODUCT_LISTING,
        TRANSACTION
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (recordDate == null) recordDate = LocalDate.now();
        if (currency == null) currency = "USD";
    }
}
