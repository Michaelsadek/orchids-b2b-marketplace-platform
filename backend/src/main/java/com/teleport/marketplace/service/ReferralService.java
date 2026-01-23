package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.Referral;
import com.teleport.marketplace.repository.ReferralRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
public class ReferralService {

    private final ReferralRepository referralRepository;

    public String generateReferralCode(Company company) {
        // Simple code generation
        return "REF-" + company.getId() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Transactional
    public void processReferral(String code, Company referredCompany) {
        referralRepository.findByReferralCode(code).ifPresent(referral -> {
            if (referral.getStatus() == Referral.ReferralStatus.PENDING) {
                referral.setReferred(referredCompany);
                referral.setStatus(Referral.ReferralStatus.CONVERTED);
                referral.setConversionDate(LocalDateTime.now());
                referral.setRewardAmount(BigDecimal.valueOf(50.00)); // Incentive reward
                referralRepository.save(referral);

                // Logic to credit referrer could go here (e.g. Stripe credit)
            }
        });
    }

    public void createInitialReferral(Company referrer) {
        Referral referral = Referral.builder()
                .referrer(referrer)
                .referralCode(generateReferralCode(referrer))
                .status(Referral.ReferralStatus.PENDING)
                .build();
        referralRepository.save(referral);
    }
}
