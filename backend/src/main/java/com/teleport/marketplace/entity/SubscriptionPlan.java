package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "subscription_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPlan extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name; // e.g., FREE, PRO, ENTERPRISE

    @Column(nullable = false)
    private BigDecimal monthlyPrice;

    @Column(nullable = false)
    private BigDecimal yearlyPrice;

    @Column(nullable = false)
    private Integer rfqLimit;

    @Column(nullable = false)
    private Integer productLimit;

    @Column(nullable = false)
    private Double commissionRate; // e.g., 5.0 for 5%

    @Column(columnDefinition = "TEXT")
    private String featuresJson;

    @Builder.Default
    @Column(name = "is_active")
    private boolean isActive = true;
}
