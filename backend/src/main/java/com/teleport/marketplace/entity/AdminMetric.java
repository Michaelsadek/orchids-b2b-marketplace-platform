package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminMetric extends BaseEntity {

    @Column(name = "metric_name", nullable = false)
    private String name; // e.g., MONTHLY_GMV, ACTIVE_USERS, CONVERSION_RATE

    @Column(name = "metric_value", nullable = false)
    private BigDecimal value;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "period")
    private String period; // e.g., DAILY, WEEKLY, MONTHLY

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadata;
}
