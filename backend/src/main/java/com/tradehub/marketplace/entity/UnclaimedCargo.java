package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
    
    @ElementCollection
    @CollectionTable(name = "unclaimed_cargo_images", joinColumns = @JoinColumn(name = "cargo_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();
    
    @Column(name = "original_value", precision = 12, scale = 2)
    private BigDecimal originalValue;
    
    @Column(name = "discounted_price", precision = 12, scale = 2)
    private BigDecimal discountedPrice;
    
    @Column(length = 3)
    private String currency = "USD";
    
    @Column(precision = 10, scale = 2)
    private BigDecimal weight;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal volume;
    
    private String location;
    
    @Column(name = "available_until")
    private LocalDate availableUntil;
    
    @Column(name = "is_sold")
    private boolean isSold = false;
}
