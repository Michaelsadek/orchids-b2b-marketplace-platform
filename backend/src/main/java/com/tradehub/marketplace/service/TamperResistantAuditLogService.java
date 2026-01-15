package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.AuditLog;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.AuditLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tamper-Resistant Audit Log Service
 * 
 * Implements hash-chaining for immutability detection
 * Each entry contains hash of: current_data + previous_hash
 * 
 * Compliance:
 * - NIST SP 800-92 (Log Management)
 * - ISO 27001 A.12.4.1 (Event Logging)
 * - GDPR Article 30 (Records of Processing)
 * - SOX Section 404 (Audit Trail)
 */
@Service
@Slf4j
public class TamperResistantAuditLogService {

    private static final String HASH_ALGORITHM = "SHA-256";
    private final AuditLogRepository auditLogRepository;
    private final AtomicLong sequenceCounter;

    public TamperResistantAuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;

        // Initialize sequence counter from database
        Long maxSequence = auditLogRepository.findMaxSequenceNumber();
        this.sequenceCounter = new AtomicLong(maxSequence != null ? maxSequence : 0);
    }

    /**
     * Log an audit event with hash-chaining
     * 
     * @param user       User performing action
     * @param action     Action performed
     * @param entityType Entity type affected
     * @param entityId   Entity ID affected
     * @param details    Additional details
     * @param ipAddress  IP address
     * @param userAgent  User agent
     */
    @Transactional
    public void log(User user, String action, String entityType, Long entityId,
            String details, String ipAddress, String userAgent) {

        // Get previous hash for chaining
        String previousHash = getLastEntryHash();

        // Generate sequence number
        long sequenceNumber = sequenceCounter.incrementAndGet();

        // Create audit log entry
        AuditLog auditLog = AuditLog.builder()
                .timestamp(LocalDateTime.now())
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .userId(user != null ? user.getId() : null)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .details(details)
                .severity(determineSeverity(action))
                .sequenceNumber(sequenceNumber)
                .previousHash(previousHash)
                .build();

        // Calculate and set entry hash
        String entryHash = calculateEntryHash(auditLog);
        auditLog.setEntryHash(entryHash);

        // Save to database
        auditLogRepository.save(auditLog);

        log.debug("Audit log created: seq={}, hash={}", sequenceNumber, entryHash);
    }

    /**
     * Simplified log method
     */
    public void log(String action, String entityType, Long entityId, Long userId,
            String details) {
        log(userId != null ? User.builder().id(userId).build() : null,
                action, entityType, entityId, details, null, null);
    }

    /**
     * Calculate cryptographic hash of audit log entry
     * 
     * Hash includes: timestamp + action + entityType + entityId + userId +
     * details + previousHash + sequenceNumber
     */
    private String calculateEntryHash(AuditLog entry) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);

            // Build canonical string representation
            StringBuilder canonical = new StringBuilder();
            canonical.append(entry.getTimestamp()).append("|");
            canonical.append(entry.getAction()).append("|");
            canonical.append(entry.getEntityType() != null ? entry.getEntityType() : "").append("|");
            canonical.append(entry.getEntityId() != null ? entry.getEntityId() : "").append("|");
            canonical.append(entry.getUserId() != null ? entry.getUserId() : "").append("|");
            canonical.append(entry.getDetails() != null ? entry.getDetails() : "").append("|");
            canonical.append(entry.getPreviousHash() != null ? entry.getPreviousHash() : "GENESIS").append("|");
            canonical.append(entry.getSequenceNumber());

            byte[] hashBytes = digest.digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash algorithm not available", e);
        }
    }

    /**
     * Get hash of last audit log entry
     */
    private String getLastEntryHash() {
        AuditLog lastEntry = auditLogRepository.findTopByOrderBySequenceNumberDesc();
        return lastEntry != null ? lastEntry.getEntryHash() : null;
    }

    /**
     * Verify integrity of audit log chain
     * 
     * @param startSequence Start sequence number
     * @param endSequence   End sequence number
     * @return Verification result
     */
    @Transactional(readOnly = true)
    public AuditLogVerificationResult verifyChain(Long startSequence, Long endSequence) {
        log.info("Verifying audit log chain: {} to {}", startSequence, endSequence);

        List<AuditLog> entries = auditLogRepository.findBySequenceNumberBetweenOrderBySequenceNumber(
                startSequence, endSequence);

        AuditLogVerificationResult result = new AuditLogVerificationResult();
        result.startSequence = startSequence;
        result.endSequence = endSequence;
        result.totalEntries = entries.size();
        result.verificationTimestamp = LocalDateTime.now();

        String expectedPreviousHash = null;

        for (AuditLog entry : entries) {
            // Verify previous hash matches
            if (expectedPreviousHash != null && !expectedPreviousHash.equals(entry.getPreviousHash())) {
                result.status = "TAMPERED";
                result.brokenChainAt = entry.getSequenceNumber();
                result.details = String.format(
                        "Hash chain broken at sequence %d. Expected previous hash: %s, Actual: %s",
                        entry.getSequenceNumber(), expectedPreviousHash, entry.getPreviousHash());
                log.error("AUDIT LOG TAMPERING DETECTED: {}", result.details);
                return result;
            }

            // Verify entry hash is correct
            String calculatedHash = calculateEntryHash(entry);
            if (!calculatedHash.equals(entry.getEntryHash())) {
                result.status = "TAMPERED";
                result.brokenChainAt = entry.getSequenceNumber();
                result.details = String.format("Entry hash mismatch at sequence %d. Calculated: %s, Stored: %s",
                        entry.getSequenceNumber(), calculatedHash, entry.getEntryHash());
                log.error("AUDIT LOG TAMPERING DETECTED: {}", result.details);
                return result;
            }

            expectedPreviousHash = entry.getEntryHash();
        }

        result.status = "VALID";
        result.details = String.format("Verified %d audit log entries. Chain integrity intact.", entries.size());
        log.info("Audit log verification successful: {}", result.details);

        return result;
    }

    /**
     * Verify entire audit log chain
     */
    public AuditLogVerificationResult verifyEntireChain() {
        Long minSequence = auditLogRepository.findMinSequenceNumber();
        Long maxSequence = auditLogRepository.findMaxSequenceNumber();

        if (minSequence == null || maxSequence == null) {
            AuditLogVerificationResult result = new AuditLogVerificationResult();
            result.status = "EMPTY";
            result.details = "No audit log entries found";
            return result;
        }

        return verifyChain(minSequence, maxSequence);
    }

    /**
     * Determine severity based on action
     */
    private String determineSeverity(String action) {
        if (action == null)
            return "INFO";

        String upperAction = action.toUpperCase();

        if (upperAction.contains("DELETE") || upperAction.contains("REMOVE") ||
                upperAction.contains("REVOKE") || upperAction.contains("DISABLE")) {
            return "HIGH";
        }

        if (upperAction.contains("UPDATE") || upperAction.contains("MODIFY") ||
                upperAction.contains("CHANGE") || upperAction.contains("APPROVE")) {
            return "MEDIUM";
        }

        return "INFO";
    }

    /**
     * Verification result object
     */
    public static class AuditLogVerificationResult {
        public String status; // VALID, TAMPERED, ERROR, EMPTY
        public Long startSequence;
        public Long endSequence;
        public Long totalEntries;
        public Long brokenChainAt;
        public String details;
        public LocalDateTime verificationTimestamp;
    }
}
