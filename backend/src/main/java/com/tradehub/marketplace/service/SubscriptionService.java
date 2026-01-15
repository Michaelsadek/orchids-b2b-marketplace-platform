package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.Company;
import com.tradehub.marketplace.entity.CompanySubscription;
import com.tradehub.marketplace.entity.SubscriptionPlan;
import com.tradehub.marketplace.repository.CompanySubscriptionRepository;
import com.tradehub.marketplace.repository.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final CompanySubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;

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

        return subscriptionRepository.save(subscription);
    }

    public boolean canCreateRFQ(Company company) {
        CompanySubscription sub = getCurrentSubscription(company).orElse(null);
        if (sub == null || sub.getStatus() != CompanySubscription.SubscriptionStatus.ACTIVE) {
            // Assume FREE plan if no sub found (fallback logic or auto-assign on
            // registration)
            sub = getAutoAssignedFreePlan(company);
        }

        // Mocking rfq count check - in reality, we'd query RFQRepository for count in
        // current period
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
