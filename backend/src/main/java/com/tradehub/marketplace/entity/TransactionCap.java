package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_caps")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionCap {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Column(name = "daily_limit", precision = 19, scale = 4)
    private BigDecimal dailyLimit;
    
    @Column(name = "monthly_limit", precision = 19, scale = 4)
    private BigDecimal monthlyLimit;
    
    @Column(name = "current_daily_total", precision = 19, scale = 4)
    private BigDecimal currentDailyTotal;
    
    @Column(name = "current_monthly_total", precision = 19, scale = 4)
    private BigDecimal currentMonthlyTotal;
    
    @Column(name = "last_transaction_at")
    private LocalDateTime lastTransactionAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        updatedAt = LocalDateTime.now();
        if (dailyLimit == null) dailyLimit = new BigDecimal("10000.0000");
        if (monthlyLimit == null) monthlyLimit = new BigDecimal("50000.0000");
        if (currentDailyTotal == null) currentDailyTotal = BigDecimal.ZERO;
        if (currentMonthlyTotal == null) currentMonthlyTotal = BigDecimal.ZERO;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
