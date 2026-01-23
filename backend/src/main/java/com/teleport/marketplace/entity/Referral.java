package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@SuppressWarnings({"all"})
@Entity
@Table(name = "referrals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Referral extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referrer_company_id", nullable = false)
    private Company referrer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referred_company_id", nullable = false)
    private Company referred;

    @Column(name = "referral_code", nullable = false)
    private String referralCode;

    @Column(name = "reward_amount")
    private BigDecimal rewardAmount;

    @Column(name = "is_reward_paid")
    private boolean rewardPaid = false;

    @Column(name = "conversion_date")
    private LocalDateTime conversionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReferralStatus status;

    public enum ReferralStatus {
        PENDING, CONVERTED, EXPIRED
    }
}
