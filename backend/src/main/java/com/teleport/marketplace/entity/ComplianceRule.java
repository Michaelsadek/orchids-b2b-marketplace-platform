package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "compliance_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "origin_country")
    private String originCountry;
    
    @Column(name = "destination_country")
    private String destinationCountry;
    
    @Column(name = "product_category")
    private String productCategory;
    
    @Column(name = "hs_code_pattern")
    private String hsCodePattern;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RuleType ruleType;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ElementCollection
    @CollectionTable(name = "compliance_required_documents", joinColumns = @JoinColumn(name = "rule_id"))
    @Column(name = "document_type")
    @Builder.Default
    private List<String> requiredDocuments = new ArrayList<>();
    
    @Column(name = "license_required")
    private Boolean licenseRequired;
    
    @Column(name = "license_type")
    private String licenseType;
    
    @Column(name = "permit_required")
    private Boolean permitRequired;
    
    @Column(name = "permit_type")
    private String permitType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "severity_level")
    private SeverityLevel severityLevel;
    
    @Column(name = "is_active")
    private Boolean isActive;
    
    @Column(name = "effective_from")
    private LocalDateTime effectiveFrom;
    
    @Column(name = "effective_until")
    private LocalDateTime effectiveUntil;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum RuleType {
        DOCUMENT_REQUIREMENT,
        RESTRICTION,
        LICENSE_REQUIREMENT,
        PERMIT_REQUIREMENT,
        QUOTA,
        EMBARGO,
        SANCTION,
        TARIFF,
        CERTIFICATION
    }
    
    public enum SeverityLevel {
        INFO,
        WARNING,
        CRITICAL,
        BLOCKING
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = true;
        if (licenseRequired == null) licenseRequired = false;
        if (permitRequired == null) permitRequired = false;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
