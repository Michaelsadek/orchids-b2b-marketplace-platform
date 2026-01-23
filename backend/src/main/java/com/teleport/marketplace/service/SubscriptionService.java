package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.CompanySubscription;
import com.teleport.marketplace.entity.SubscriptionPlan;
import com.teleport.marketplace.repository.CompanySubscriptionRepository;
import com.teleport.marketplace.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Subscription Service for managing seller subscription tiers and commission
 * rates.
 */
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

    private final CompanySubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;

    /**
     * Get all available subscription plans.
     */
    public List<SubscriptionPlan> getAvailablePlans() {
        return planRepository.findAll();
    }

    public Optional<CompanySubscription> getCurrentSubscription(Company company) {
        return subscriptionRepository.findByCompany(company);
    }

    @Transactional
    public CompanySubscription subscribe(Company company, String planName) {
        SubscriptionPlan plan = planRepository.findByName(planName)
                .orElseThrow(() -> new RuntimeException("Subscription plan not found: " + planName));

        Optional<CompanySubscription> existing = subscriptionRepository.findByCompany(company);

        CompanySubscription subscription;
        if (existing.isPresent()) {
            subscription = existing.get();
            subscription.setPlan(plan);
        } else {
            subscription = CompanySubscription.builder()
                    .company(company)
                    .plan(plan)
                    .build();
        }

        subscription.setStartDate(LocalDateTime.now());
        subscription.setEndDate(LocalDateTime.now().plusMonths(1)); // Default to monthly
        subscription.setStatus(CompanySubscription.SubscriptionStatus.ACTIVE);

        log.info("Company {} subscribed to plan {}", company.getId(), planName);

        return subscriptionRepository.save(subscription);
    }

    /**
     * Get the transaction commission rate for a company based on their
     * subscription.
     */
    public BigDecimal getTransactionCommissionRate(Company company) {
        Optional<CompanySubscription> subOpt = getCurrentSubscription(company);

        if (subOpt.isEmpty()) {
            return new BigDecimal("0.05"); // 5% default for free tier
        }

        SubscriptionPlan plan = subOpt.get().getPlan();
        if (plan == null || plan.getCommissionRate() == null) {
            return new BigDecimal("0.05");
        }

        return BigDecimal.valueOf(plan.getCommissionRate());
    }

    /**
     * Get the freight commission rate for a company.
     */
    public BigDecimal getFreightCommissionRate(Company company) {
        Optional<CompanySubscription> subOpt = getCurrentSubscription(company);

        if (subOpt.isEmpty()) {
            return new BigDecimal("0.10"); // 10% default
        }

        // Freight commission is typically higher than transaction commission
        BigDecimal transactionRate = getTransactionCommissionRate(company);
        return transactionRate.multiply(new BigDecimal("1.5")); // 1.5x transaction rate
    }

    /**
     * Get subscription tier name for display.
     */
    public String getSubscriptionTierName(Company company) {
        Optional<CompanySubscription> subOpt = getCurrentSubscription(company);

        if (subOpt.isEmpty()) {
            return "Free";
        }

        SubscriptionPlan plan = subOpt.get().getPlan();
        return plan != null ? plan.getName() : "Free";
    }

    /**
     * Check if subscription is active.
     */
    public boolean isSubscriptionActive(Company company) {
        Optional<CompanySubscription> subOpt = getCurrentSubscription(company);
        if (subOpt.isEmpty()) {
            return true; // Free tier is always "active"
        }

        CompanySubscription sub = subOpt.get();
        return sub.getStatus() == CompanySubscription.SubscriptionStatus.ACTIVE
                && (sub.getEndDate() == null || sub.getEndDate().isAfter(LocalDateTime.now()));
    }

    public boolean canCreateRFQ(Company company) {
        CompanySubscription sub = getCurrentSubscription(company).orElse(null);
        if (sub == null || sub.getStatus() != CompanySubscription.SubscriptionStatus.ACTIVE) {
            sub = getAutoAssignedFreePlan(company);
        }

        // In production, check RFQ limits based on plan
        return true;
    }

    private CompanySubscription getAutoAssignedFreePlan(Company company) {
        SubscriptionPlan freePlan = planRepository.findByName("FREE")
                .orElseThrow(() -> new RuntimeException("FREE plan not found"));
        return CompanySubscription.builder()
                .company(company)
                .plan(freePlan)
                .status(CompanySubscription.SubscriptionStatus.ACTIVE)
                .build();
    }
}
