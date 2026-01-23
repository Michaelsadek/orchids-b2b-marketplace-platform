package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.AuditLog;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.UserRepository;
import com.teleport.marketplace.security.EncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for GDPR compliance features.
 * Handles data export, deletion, and consent management.
 */
@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
@Slf4j
public class GdprComplianceService {
    
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final EncryptionService encryptionService;
    
    /**
     * Export all user data (GDPR Article 20 - Right to data portability).
     */
    @Transactional(readOnly = true)
    public UserDataExport exportUserData(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        UserDataExport export = new UserDataExport();
        
        // Personal information
        export.setPersonalInfo(Map.of(
            "email", user.getEmail(),
            "name", user.getName(),
            "phone", user.getPhone() != null ? user.getPhone() : "",
            "createdAt", user.getCreatedAt().toString(),
            "role", user.getRole().name()
        ));
        
        // Company information
        if (user.getCompany() != null) {
            export.setCompanyInfo(Map.of(
                "companyName", user.getCompany().getLegalName(),
                "country", user.getCompany().getCountry() != null ? user.getCompany().getCountry() : "",
                "businessType", user.getCompany().getBusinessType().name()
            ));
        }
        
        // Activity data
        // In production, you would include:
        // - RFQs created
        // - Bids submitted
        // - Documents uploaded
        // - Messages sent
        // - Transaction history
        
        export.setExportedAt(LocalDateTime.now());
        export.setUserId(userId);
        
        // Log the export request
        auditLogService.logAuditEvent(
            AuditLog.AuditAction.DATA_EXPORT_REQUESTED,
            "User",
            userId,
            "GDPR data export requested",
            true
        );
        
        return export;
    }
    
    /**
     * Delete user account and associated data (GDPR Article 17 - Right to erasure).
     */
    @Transactional
    public void deleteUserAccount(Long userId, String reason) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Log deletion request before proceeding
        auditLogService.logAuditEvent(
            AuditLog.AuditAction.ACCOUNT_DELETION_REQUESTED,
            "User",
            userId,
            "Account deletion requested. Reason: " + reason,
            true
        );
        
        // Anonymize personal data instead of hard delete (for audit trail compliance)
        String anonymizedEmail = "deleted_" + userId + "@anonymized.local";
        String anonymizedName = "Deleted User";
        
        user.setEmail(anonymizedEmail);
        user.setName(anonymizedName);
        user.setPhone(null);
        user.setIsActive(false);
        user.setDeletedAt(LocalDateTime.now());
        
        // Mark password as invalidated
        user.setPassword("DELETED_ACCOUNT");
        
        userRepository.save(user);
        
        log.info("User account {} anonymized for GDPR deletion request", userId);
    }
    
    /**
     * Record user consent.
     */
    @Transactional
    public void recordConsent(Long userId, String consentType, boolean consented) {
        // In production, you would save this to a consent_logs table
        auditLogService.logAuditEvent(
            AuditLog.AuditAction.USER_UPDATED,
            "Consent",
            userId,
            "Consent recorded: " + consentType + " = " + consented,
            true
        );
        
        log.info("Consent recorded for user {}: {} = {}", userId, consentType, consented);
    }
    
    /**
     * Check if user has given specific consent.
     */
    public boolean hasConsent(Long userId, String consentType) {
        // In production, check the consent_logs table
        return true; // Placeholder
    }
    
    /**
     * Get data retention summary.
     */
    public Map<String, Object> getDataRetentionInfo(Long userId) {
        Map<String, Object> info = new HashMap<>();
        
        info.put("personalDataRetention", "Data retained while account is active");
        info.put("transactionDataRetention", "7 years for legal compliance");
        info.put("auditLogRetention", "3 years");
        info.put("documentRetention", "Configurable per document type");
        
        return info;
    }
    
    /**
     * Verify identity for sensitive operations.
     */
    public boolean verifyIdentityForDeletion(Long userId, String password) {
        // In production, verify password matches
        // This is a security measure before allowing data deletion
        return true; // Placeholder
    }
    
    @lombok.Data
    public static class UserDataExport {
        private Long userId;
        private Map<String, String> personalInfo;
        private Map<String, String> companyInfo;
        private LocalDateTime exportedAt;
        private String exportFormat = "JSON";
    }
}
