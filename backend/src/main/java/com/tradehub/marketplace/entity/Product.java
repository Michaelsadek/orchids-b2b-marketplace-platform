package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private ProductCategory category;
    
    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    @Builder.Default
    private List<String> images = new ArrayList<>();
    
    @ElementCollection
    @CollectionTable(name = "product_videos", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "video_url")
    @Builder.Default
    private List<String> videos = new ArrayList<>();
    
    @Column(name = "price_min", precision = 12, scale = 2)
    private BigDecimal priceMin;
    
    @Column(name = "price_max", precision = 12, scale = 2)
    private BigDecimal priceMax;
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";
    
    private Integer moq;
    
    @Column(name = "origin_country")
    private String originCountry;
    
    @Column(name = "hs_code")
    private String hsCode;
    
    @ElementCollection
    @CollectionTable(name = "product_specifications", joinColumns = @JoinColumn(name = "product_id"))
    @MapKeyColumn(name = "spec_key")
    @Column(name = "spec_value")
    @Builder.Default
    private Map<String, String> specifications = new HashMap<>();
    
    @Column(name = "is_promoted")
    @Builder.Default
    private boolean isPromoted = false;
    
    @Column(name = "promoted_until")
    private LocalDateTime promotedUntil;
    
    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;
    
    @Column(name = "view_count")
    @Builder.Default
    private Integer viewCount = 0;

    // Backwards-compatible getter/setter used by older services
    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean active) {
        this.isActive = active;
    }

    // Standard boolean accessor expected by some callers
    public boolean isActive() {
        return isActive;
    }

    // Allow boxed Boolean in some service callsites
    public void setActive(Boolean active) {
        this.isActive = active != null && active;
    }

}
