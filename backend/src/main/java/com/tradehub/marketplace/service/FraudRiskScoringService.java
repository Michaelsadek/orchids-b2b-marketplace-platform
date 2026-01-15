package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.FraudFlag;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.entity.VerificationStatus;
import com.tradehub.marketplace.repository.FraudFlagRepository;
import com.tradehub.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraudRiskScoringService {
    @Autowired
    private FraudFlagRepository fraudFlagRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    public int calculateRiskScore(User user, String ip, String ua) {
        int score = 0;
        
        // Example logic: higher risk if many flags exist
        long flagCount = fraudFlagRepository.findAllByUser(user).stream()
                .filter(f -> !f.getIsResolved())
                .count();
        
        score += (int) (flagCount * 20);

        // Risk based on IP (simplified)
        if (isProxyOrVpn(ip)) {
            score += 30;
        }

        return Math.min(score, 100);
    }

    private boolean isProxyOrVpn(String ip) {
        // Integration with external fraud intelligence service would go here
        return false; 
    }

    @Transactional
    public void flagUser(User user, FraudFlag.Severity severity, String reason, String description) {
        FraudFlag flag = FraudFlag.builder()
                .user(user)
                .severity(severity)
                .reasonCode(reason)
                .description(description)
                .isResolved(false)
                .build();
        
        fraudFlagRepository.save(flag);
        
        int newScore = calculateRiskScore(user, null, null);
        user.setRiskScore(newScore);
        
        if (newScore >= 80 || severity == FraudFlag.Severity.CRITICAL) {
            user.setVerificationStatus(VerificationStatus.SUSPENDED);
            user.setIsActive(false);
        }
        
        userRepository.save(user);
        auditLogService.log(null, "FRAUD_FLAG_RAISED", "USER", user.getId(), reason + ": " + description, null, null);
    }
}
