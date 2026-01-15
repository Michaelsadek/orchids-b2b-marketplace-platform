package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.Company;
import com.tradehub.marketplace.entity.CompanySubscription;
import com.tradehub.marketplace.entity.SubscriptionPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CommissionService {

    private final SubscriptionService subscriptionService;

    @Value("${stripe.platform.fee.percent:2.5}")
    private Double defaultFeePercent;

    public BigDecimal calculateCommission(Company seller, BigDecimal amount) {
        Double rate = subscriptionService.getCurrentSubscription(seller)
                .map(CompanySubscription::getPlan)
                .map(SubscriptionPlan::getCommissionRate)
                .orElse(defaultFeePercent);

        return amount.multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getEscrowFee(BigDecimal amount) {
        // Flat escrow fee or tiered based on volume
        return BigDecimal.valueOf(15.00); // Example flat fee
    }
}
