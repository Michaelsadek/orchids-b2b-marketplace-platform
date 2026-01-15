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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Automated Key Rotation Job
 * 
 * Re-encrypts all encrypted fields with current key version
 * Runs on schedule or can be triggered manually
 * 
 * Compliance: NIST SP 800-57 (Key rotation), ISO 27001 A.10.1.2
 */
@Component
@Slf4j
public class KeyRotationJob {

    private static final int BATCH_SIZE = 100;

    private final KeyManagementService keyManagementService;
    private final IndividualProfileRepository individualProfileRepository;
    private final CompanyRepository companyRepository;
    private final DocumentRepository documentRepository;

    private volatile boolean rotationInProgress = false;

    public KeyRotationJob(KeyManagementService keyManagementService,
            IndividualProfileRepository individualProfileRepository,
            CompanyRepository companyRepository,
            DocumentRepository documentRepository) {
        this.keyManagementService = keyManagementService;
        this.individualProfileRepository = individualProfileRepository;
        this.companyRepository = companyRepository;
        this.documentRepository = documentRepository;
    }

    /**
     * Scheduled key rotation job
     * Runs monthly at 2 AM on the 1st day
     */
    @Scheduled(cron = "0 0 2 1 * ?")
    public void scheduledKeyRotation() {
        log.info("Starting scheduled key rotation job");
        performKeyRotation();
    }

    /**
     * Manual key rotation trigger
     * Can be called via admin endpoint
     */
    public KeyRotationResult performKeyRotation() {
        if (rotationInProgress) {
            log.warn("Key rotation already in progress");
            return KeyRotationResult.alreadyInProgress();
        }

        try {
            rotationInProgress = true;
            log.info("=== KEY ROTATION STARTED ===");
            log.info("Current key version: {}", keyManagementService.getCurrentKeyVersion());

            LocalDateTime startTime = LocalDateTime.now();
            KeyRotationResult result = new KeyRotationResult();

            // Rotate IndividualProfile encrypted fields
            result.individualProfilesRotated = rotateIndividualProfiles();

            // Rotate Company encrypted fields
            result.companiesRotated = rotateCompanies();

            // Rotate Document encrypted fields
            result.documentsRotated = rotateDocuments();

            result.success = true;
            result.startTime = startTime;
            result.endTime = LocalDateTime.now();

            log.info("=== KEY ROTATION COMPLETED ===");
            log.info("Duration: {} seconds",
                    java.time.Duration.between(startTime, result.endTime).getSeconds());
            log.info("Individual Profiles: {}", result.individualProfilesRotated);
            log.info("Companies: {}", result.companiesRotated);
            log.info("Documents: {}", result.documentsRotated);
            log.info("Total Records: {}", result.getTotalRotated());

            return result;

        } catch (Exception e) {
            log.error("Key rotation failed", e);
            return KeyRotationResult.failed(e.getMessage());
        } finally {
            rotationInProgress = false;
        }
    }

    @Transactional
    private int rotateIndividualProfiles() {
        log.info("Rotating IndividualProfile encrypted fields...");
        AtomicInteger count = new AtomicInteger(0);

        List<IndividualProfile> profiles = individualProfileRepository.findAll();

        for (IndividualProfile profile : profiles) {
            boolean updated = false;

            // Rotate government ID number
            if (profile.getGovernmentIdNumber() != null &&
                    keyManagementService.needsReEncryption(profile.getGovernmentIdNumber())) {
                profile.setGovernmentIdNumber(
                        keyManagementService.reEncrypt(profile.getGovernmentIdNumber()));
                updated = true;
            }

            // Rotate tax ID
            if (profile.getTaxId() != null &&
                    keyManagementService.needsReEncryption(profile.getTaxId())) {
                profile.setTaxId(
                        keyManagementService.reEncrypt(profile.getTaxId()));
                updated = true;
            }

            // Rotate bank account number
            if (profile.getBankAccountNumber() != null &&
                    keyManagementService.needsReEncryption(profile.getBankAccountNumber())) {
                profile.setBankAccountNumber(
                        keyManagementService.reEncrypt(profile.getBankAccountNumber()));
                updated = true;
            }

            if (updated) {
                individualProfileRepository.save(profile);
                count.incrementAndGet();
            }
        }

        log.info("Rotated {} IndividualProfile records", count.get());
        return count.get();
    }

    @Transactional
    private int rotateCompanies() {
        log.info("Rotating Company encrypted fields...");
        AtomicInteger count = new AtomicInteger(0);

        List<Company> companies = companyRepository.findAll();

        for (Company company : companies) {
            boolean updated = false;

            // Rotate tax ID
            if (company.getTaxId() != null &&
                    keyManagementService.needsReEncryption(company.getTaxId())) {
                company.setTaxId(
                        keyManagementService.reEncrypt(company.getTaxId()));
                updated = true;
            }

            // Rotate VAT number
            if (company.getVatNumber() != null &&
                    keyManagementService.needsReEncryption(company.getVatNumber())) {
                company.setVatNumber(
                        keyManagementService.reEncrypt(company.getVatNumber()));
                updated = true;
            }

            if (updated) {
                companyRepository.save(company);
                count.incrementAndGet();
            }
        }

        log.info("Rotated {} Company records", count.get());
        return count.get();
    }

    @Transactional
    private int rotateDocuments() {
        log.info("Rotating Document encrypted fields...");
        AtomicInteger count = new AtomicInteger(0);

        // Documents may have encrypted metadata
        List<Document> documents = documentRepository.findAll();

        for (Document document : documents) {
            boolean updated = false;

            // Rotate file hash if encrypted
            if (document.getFileHash() != null &&
                    document.getFileHash().startsWith("v") &&
                    keyManagementService.needsReEncryption(document.getFileHash())) {
                document.setFileHash(
                        keyManagementService.reEncrypt(document.getFileHash()));
                updated = true;
            }

            if (updated) {
                documentRepository.save(document);
                count.incrementAndGet();
            }
        }

        log.info("Rotated {} Document records", count.get());
        return count.get();
    }

    /**
     * Check if rotation is currently in progress
     */
    public boolean isRotationInProgress() {
        return rotationInProgress;
    }

    /**
     * Result object for key rotation operation
     */
    public static class KeyRotationResult {
        public boolean success;
        public int individualProfilesRotated;
        public int companiesRotated;
        public int documentsRotated;
        public LocalDateTime startTime;
        public LocalDateTime endTime;
        public String errorMessage;

        public int getTotalRotated() {
            return individualProfilesRotated + companiesRotated + documentsRotated;
        }

        public static KeyRotationResult alreadyInProgress() {
            KeyRotationResult result = new KeyRotationResult();
            result.success = false;
            result.errorMessage = "Key rotation already in progress";
            return result;
        }

        public static KeyRotationResult failed(String error) {
            KeyRotationResult result = new KeyRotationResult();
            result.success = false;
            result.errorMessage = error;
            return result;
        }
    }
}
