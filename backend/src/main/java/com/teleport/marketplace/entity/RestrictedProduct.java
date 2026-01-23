package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restricted_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestrictedProduct {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "hs_code")
    private String hsCode;
    
    @Column(name = "product_category")
    private String productCategory;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "restriction_type", nullable = false)
    private RestrictionType restrictionType;
    
    @ElementCollection
    @CollectionTable(name = "restricted_product_countries", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "country")
    @Builder.Default
    private List<String> restrictedCountries = new ArrayList<>();
    
    @Column(name = "restriction_reason", columnDefinition = "TEXT")
    private String restrictionReason;
    
    @Column(name = "legal_reference")
    private String legalReference;
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum RestrictionType {
        BANNED,
        REQUIRES_LICENSE,
        REQUIRES_PERMIT,
        QUOTA_LIMITED,
        CONDITIONAL
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
