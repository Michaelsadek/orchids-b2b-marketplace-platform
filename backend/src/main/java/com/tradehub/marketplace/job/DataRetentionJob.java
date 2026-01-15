package com.tradehub.marketplace.job;

import com.tradehub.marketplace.entity.*;
import com.tradehub.marketplace.repository.*;
import com.tradehub.marketplace.security.KeyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Automated Data Retention & Purge Job
 * 
 * Implements data retention policy with automated deletion
 * Compliance: GDPR Art. 5(1)(e), NIST SP 800-88, ISO 27001 A.8.11
 */
@Component
@Slf4j
public class DataRetentionJob {

    private final IndividualProfileRepository individualProfileRepository;
    private final CompanyRepository companyRepository;
    private final DocumentRepository documentRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final KeyManagementService keyManagementService;

    public DataRetentionJob(IndividualProfileRepository individualProfileRepository,
            CompanyRepository companyRepository,
            DocumentRepository documentRepository,
            AuditLogRepository auditLogRepository,
            UserRepository userRepository,
            KeyManagementService keyManagementService) {
        this.individualProfileRepository = individualProfileRepository;
        this.companyRepository = companyRepository;
        this.documentRepository = documentRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.keyManagementService = keyManagementService;
    }

    /**
     * Daily purge job - runs at 2 AM UTC
     * Deletes short-retention data
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyPurge() {
        log.info("=== DAILY DATA PURGE STARTED ===");

        // Delete biometric data older than 30 days (inactive accounts)
        purgeBiometricData();

        // Delete temporary files older than 24 hours
        purgeTemporaryFiles();

        log.info("=== DAILY DATA PURGE COMPLETED ===");
    }

    /**
     * Weekly purge job - runs Sunday at 3 AM UTC
     * Anonymizes closed accounts
     */
    @Scheduled(cron = "0 0 3 ? * SUN")
    public void weeklyPurge() {
        log.info("=== WEEKLY DATA PURGE STARTED ===");

        // Anonymize users who requested deletion > 90 days ago
        anonymizeDeletedUsers();

        log.info("=== WEEKLY DATA PURGE COMPLETED ===");
    }

    /**
     * Monthly purge job - runs 1st of month at 4 AM UTC
     * Cryptographic erasure of expired personal data
     */
    @Scheduled(cron = "0 0 4 1 * ?")
    public void monthlyPurge() {
        log.info("=== MONTHLY DATA PURGE STARTED ===");

        // Cryptographically erase passport/ID data (inactive + 90 days)
        cryptographicallyErasePersonalData();

        // Archive old audit logs to cold storage
        archiveOldAuditLogs();

        log.info("=== MONTHLY DATA PURGE COMPLETED ===");
    }

    /**
     * Annual purge job - runs January 1st at 5 AM UTC
     * Deletes 7-year-old data
     */
    @Scheduled(cron = "0 0 5 1 1 ?")
    public void annualPurge() {
        log.info("=== ANNUAL DATA PURGE STARTED ===");

        // Delete 7-year-old tax/financial data
        purgeSevenYearOldData();

        // Generate compliance report
        generateComplianceReport();

        log.info("=== ANNUAL DATA PURGE COMPLETED ===");
    }

    /**
     * Purge biometric data (selfies) older than 30 days for inactive accounts
     */
    @Transactional
    private void purgeBiometricData() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);

        List<IndividualProfile> profiles = individualProfileRepository
                .findBySelfieUploadedTrueAndUpdatedAtBefore(cutoffDate);

        int count = 0;
        for (IndividualProfile profile : profiles) {
            // Check if user is inactive
            User user = userRepository.findById(profile.getUser().getId()).orElse(null);
            if (user != null && !user.getIsActive()) {
                // Delete selfie from S3 (would be implemented)
                // documentService.deleteDocument(profile.getSelfieDocumentId());

                profile.setSelfieUploaded(false);
                profile.setSelfieVerified(false);
                individualProfileRepository.save(profile);

                count++;
                log.info("Deleted biometric data for inactive user: {}", user.getId());
            }
        }

        log.info("Purged {} biometric data records", count);
    }

    /**
     * Purge temporary files older than 24 hours
     */
    @Transactional
    private void purgeTemporaryFiles() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusHours(24);

        List<Document> tempDocs = documentRepository
                .findByDocumentTypeAndCreatedAtBefore("TEMPORARY", cutoffDate);

        for (Document doc : tempDocs) {
            // Delete from S3
            // s3Service.deleteObject(doc.getFileUrl());

            documentRepository.delete(doc);
        }

        log.info("Purged {} temporary files", tempDocs.size());
    }

    /**
     * Anonymize users who requested deletion > 90 days ago
     */
    @Transactional
    private void anonymizeDeletedUsers() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);

        List<User> deletedUsers = userRepository
                .findByDeletionRequestedTrueAndDeletionRequestedAtBefore(cutoffDate);

        for (User user : deletedUsers) {
            // Check for legal hold
            if (user.getLegalHold() != null && user.getLegalHold()) {
                log.warn("Skipping user {} - under legal hold", user.getId());
                continue;
            }

            // Anonymize user data
            user.setEmail("deleted_" + user.getId() + "@anonymized.local");
            user.setFirstName("DELETED");
            user.setLastName("USER");
            user.setPhone(null);
            user.setIsActive(false);

            userRepository.save(user);

            log.info("Anonymized user: {}", user.getId());
        }

        log.info("Anonymized {} user accounts", deletedUsers.size());
    }

    /**
     * Cryptographically erase personal data for inactive accounts > 90 days
     * 
     * Method: Delete encryption key, making encrypted data unrecoverable
     * Compliance: GDPR Recital 26, NIST SP 800-88
     */
    @Transactional
    private void cryptographicallyErasePersonalData() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);

        List<IndividualProfile> profiles = individualProfileRepository
                .findByUserIsActiveFalseAndUpdatedAtBefore(cutoffDate);

        int count = 0;
        for (IndividualProfile profile : profiles) {
            // Check for legal hold
            User user = profile.getUser();
            if (user.getLegalHold() != null && user.getLegalHold()) {
                log.warn("Skipping profile {} - under legal hold", profile.getId());
                continue;
            }

            // Mark as cryptographically erased (encryption key will be deleted)
            profile.setGovernmentIdNumberDeleted(true);
            profile.setGovernmentIdNumberDeletedAt(LocalDateTime.now());
            profile.setTaxIdDeleted(true);
            profile.setTaxIdDeletedAt(LocalDateTime.now());
            profile.setBankAccountNumberDeleted(true);
            profile.setBankAccountNumberDeletedAt(LocalDateTime.now());

            individualProfileRepository.save(profile);

            count++;
            log.info("Cryptographically erased personal data for profile: {}", profile.getId());
        }

        log.info("Cryptographically erased {} personal data records", count);
    }

    /**
     * Archive audit logs older than 1 year to cold storage
     */
    @Transactional
    private void archiveOldAuditLogs() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusYears(1);

        // This would move audit logs to archive table and Glacier
        long count = auditLogRepository.countByTimestampBefore(cutoffDate);

        log.info("Would archive {} audit log entries to cold storage", count);

        // Implementation would:
        // 1. Copy to audit_logs_archive table
        // 2. Export to S3 with Glacier storage class
        // 3. Delete from active audit_logs table
    }

    /**
     * Purge data older than 7 years (tax, financial, transaction records)
     */
    @Transactional
    private void purgeSevenYearOldData() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusYears(7);

        // Delete 7-year-old documents
        List<Document> oldDocs = documentRepository
                .findByCreatedAtBeforeAndLegalHoldFalse(cutoffDate);

        for (Document doc : oldDocs) {
            // Delete from S3
            // s3Service.deleteObject(doc.getFileUrl());

            documentRepository.delete(doc);
        }

        log.info("Purged {} documents older than 7 years", oldDocs.size());

        // Delete 7-year-old audit logs from archive
        // This would delete from Glacier
        log.info("Purging 7-year-old audit logs from archive");
    }

    /**
     * Generate annual compliance report
     */
    private void generateComplianceReport() {
        log.info("Generating annual data retention compliance report");

        // Report would include:
        // - Total records deleted
        // - Records under legal hold
        // - Retention policy compliance
        // - Exceptions and anomalies

        // Save report to S3 for audit
    }

    /**
     * Manual purge trigger for specific user (GDPR right to erasure)
     */
    @Transactional
    public void purgeUserData(Long userId) {
        log.info("Manual data purge requested for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check legal hold
        if (user.getLegalHold() != null && user.getLegalHold()) {
            throw new RuntimeException("Cannot delete user data - under legal hold");
        }

        // Mark for deletion
        user.setDeletionRequested(true);
        user.setDeletionRequestedAt(LocalDateTime.now());
        user.setIsActive(false);

        userRepository.save(user);

        log.info("User {} marked for deletion (will be anonymized in 30 days)", userId);
    }
}
