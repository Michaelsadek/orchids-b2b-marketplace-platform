package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.VerificationStatus;
import com.teleport.marketplace.repository.FraudFlagRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@SuppressWarnings({ "unused", "null" })
@Service
@Slf4j
public class FraudRiskScoringService {
    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private DeviceFingerprintService deviceFingerprintService;

    @Autowired
    private SanctionsScreeningService sanctionsScreeningService;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private BankVerificationService bankVerificationService;

    public int calculateRiskScore(User user, String ip, String ua) {
        int score = 0;

        // 1. Base score from existing flags
        long flagCount = fraudFlagRepository.findAllByUser(user).stream()
                .filter(f -> !f.getIsResolved())
                .count();
        score += (int) (flagCount * 20);

        // 2. Device Fingerprint Signals
        if (deviceFingerprintService.isHighRiskDevice(user.getId())) {
            score += 40;
        }

        // 3. Sanctions Screening
        // Note: Sanctions matches usually result in immediate blocking (score 100),
        // but recent potential matches add to risk
        if (sanctionsScreeningService.getPendingReviews().stream()
                .anyMatch(c -> "USER".equals(c.getEntityType()) && c.getEntityId().equals(user.getId()))) {
            score += 50;
        }

        // 4. IP Analysis (if not covered by device fingerprint)
        if (ip != null && isProxyOrVpn(ip)) {
            score += 20;
        }

        // 5. Account Age & Activity
        if (user.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(1))) {
            // New accounts are slightly higher risk
            score += 10;
        }

        // 6. Bank Verification Signals
        try {
            Long companyId = user.getCompany() != null ? user.getCompany().getId() : null;
            var summary = bankVerificationService.getPaymentSourceSummary(user.getId(), companyId);
            if (summary.hasRiskFlags || "HIGH".equals(summary.riskLevel)) {
                score += 30;
            }
        } catch (Exception e) {
            log.warn("Failed to check bank verification risk for user {}", user.getId());
        }

        return Math.min(score, 100);
    }

    private boolean isProxyOrVpn(String ip) {
        // Fallback checks if device fingerprint service didn't catch it
        // This could be a lightweight local check relative to the full service
        return false;
    }

    @Transactional
    public void flagUser(User user, FraudFlag.Severity severity, String reason, String description) {
        // Prevent duplicate flags for same reason on same day?
        // simple implementation for now

        FraudFlag flag = FraudFlag.builder()
                .user(user)
                .severity(severity)
                .reasonCode(reason)
                .description(description)
                .isResolved(false)
                .build();

        fraudFlagRepository.save(flag);

        // Recalculate score
        int newScore = calculateRiskScore(user, null, null);

        // Add weight of the new flag itself
        if (severity == FraudFlag.Severity.LOW)
            newScore += 10;
        if (severity == FraudFlag.Severity.MEDIUM)
            newScore += 30;
        if (severity == FraudFlag.Severity.HIGH)
            newScore += 50;
        if (severity == FraudFlag.Severity.CRITICAL)
            newScore = 100;

        newScore = Math.min(newScore, 100);
        user.setRiskScore(newScore);

        // Auto-action based on score
        if (newScore >= 80 || severity == FraudFlag.Severity.CRITICAL) {
            log.warn("Auto-suspending user {} due to risk score {}", user.getId(), newScore);
            user.setVerificationStatus(VerificationStatus.SUSPENDED);
            user.setIsActive(false);
        } else if (newScore >= 60) {
            // Require enhanced verification?
            // user.setVerificationStatus(VerificationStatus.PENDING_REVIEW);
        }

        userRepository.save(user);
        auditLogService.log(null, "FRAUD_FLAG_RAISED", "USER", user.getId(),
                "Risk: " + newScore + " - " + reason + ": " + description, null, null);
    }
}
