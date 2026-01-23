package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * Virus Scanning Service
 * 
 * Integrates with ClamAV for real-time malware detection.
 * Implements OWASP File Upload Security guidelines.
 * 
 * Workflow:
 * 1. File uploaded → TEMP storage
 * 2. Scan file with ClamAV
 * 3. If CLEAN → persist & audit
 * 4. If INFECTED → reject, alert admin, log incident
 * 
 * Compliance: OWASP ASVS L2, ISO 27001 A.12.2.1
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VirusScanService {

    private final AuditLogService auditLogService;

    @Value("${clamav.host:localhost}")
    private String clamavHost;

    @Value("${clamav.port:3310}")
    private int clamavPort;

    @Value("${clamav.timeout:120000}")
    private int clamavTimeout;

    @Value("${clamav.enabled:false}")
    private boolean clamavEnabled;

    @Value("${clamav.max-file-size:104857600}")
    private long maxFileSize; // 100MB default

    private static final int CHUNK_SIZE = 2048;
    private static final String CLAMAV_INSTREAM = "zINSTREAM\0";
    private static final String CLAMAV_PING = "zPING\0";
    private static final String CLAMAV_VERSION = "zVERSION\0";

    // ============================================================
    // PUBLIC API
    // ============================================================

    /**
     * Scan a file for viruses/malware.
     * 
     * @param file      The file to scan
     * @param context   Upload context (KYC, KYB, ORDER_DOCUMENT, etc.)
     * @param contextId Related entity ID
     * @param uploader  User who uploaded the file
     * @return ScanResult with status and threat info if detected
     */
    @Transactional
    public ScanResult scanFile(MultipartFile file, String context, Long contextId, User uploader) {
        if (!clamavEnabled) {
            log.warn("ClamAV scanning is disabled - allowing file without scan");
            return ScanResult.builder()
                    .status(ScanStatus.CLEAN)
                    .message("Virus scanning disabled - file accepted without scan")
                    .skipped(true)
                    .build();
        }

        // Validate file size
        if (file.getSize() > maxFileSize) {
            log.warn("File too large for scanning: size={}, max={}", file.getSize(), maxFileSize);
            return ScanResult.builder()
                    .status(ScanStatus.ERROR)
                    .message("File exceeds maximum allowed size for scanning")
                    .build();
        }

        try {
            String fileHash = calculateFileHash(file.getBytes());
            LocalDateTime scanStart = LocalDateTime.now();

            log.info("Starting virus scan: file={}, size={}, context={}, contextId={}",
                    file.getOriginalFilename(), file.getSize(), context, contextId);

            // Perform ClamAV scan
            ClamAVResponse response = scanWithClamAV(file.getInputStream());

            LocalDateTime scanEnd = LocalDateTime.now();
            long durationMs = java.time.Duration.between(scanStart, scanEnd).toMillis();

            ScanResult result = buildScanResult(response, file, fileHash, durationMs);

            // Log the scan result
            logScanResult(result, file, context, contextId, uploader);

            if (result.getStatus() == ScanStatus.INFECTED) {
                handleInfectedFile(result, file, context, contextId, uploader);
            }

            return result;

        } catch (Exception e) {
            log.error("Virus scan failed: file={}, error={}", file.getOriginalFilename(), e.getMessage(), e);

            auditLogService.log(
                    uploader,
                    "VIRUS_SCAN_ERROR",
                    context,
                    contextId,
                    "Virus scan failed: " + e.getMessage(),
                    null, null);

            return ScanResult.builder()
                    .status(ScanStatus.ERROR)
                    .message("Scan failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Async version of file scanning for background processing.
     */
    @Async
    public CompletableFuture<ScanResult> scanFileAsync(MultipartFile file, String context, Long contextId,
            User uploader) {
        return CompletableFuture.completedFuture(scanFile(file, context, contextId, uploader));
    }

    /**
     * Check if ClamAV is available.
     */
    public boolean isClamAVHealthy() {
        if (!clamavEnabled) {
            return false;
        }

        try {
            String response = sendClamAVCommand(CLAMAV_PING);
            return "PONG".equals(response.trim());
        } catch (Exception e) {
            log.error("ClamAV health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get ClamAV version info.
     */
    public String getClamAVVersion() {
        if (!clamavEnabled) {
            return "ClamAV disabled";
        }

        try {
            return sendClamAVCommand(CLAMAV_VERSION).trim();
        } catch (Exception e) {
            log.error("Failed to get ClamAV version: {}", e.getMessage());
            return "Unknown";
        }
    }

    // ============================================================
    // CLAMAV COMMUNICATION
    // ============================================================

    private ClamAVResponse scanWithClamAV(InputStream inputStream) throws IOException {
        try (Socket socket = new Socket(clamavHost, clamavPort)) {
            socket.setSoTimeout(clamavTimeout);

            OutputStream outputStream = socket.getOutputStream();
            InputStream responseStream = socket.getInputStream();

            // Send INSTREAM command
            outputStream.write(CLAMAV_INSTREAM.getBytes(StandardCharsets.UTF_8));

            // Stream file data in chunks
            byte[] buffer = new byte[CHUNK_SIZE];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                // Send 4-byte big-endian length prefix
                byte[] size = new byte[4];
                size[0] = (byte) ((bytesRead >> 24) & 0xFF);
                size[1] = (byte) ((bytesRead >> 16) & 0xFF);
                size[2] = (byte) ((bytesRead >> 8) & 0xFF);
                size[3] = (byte) (bytesRead & 0xFF);
                outputStream.write(size);
                outputStream.write(buffer, 0, bytesRead);
            }

            // Send zero-length chunk to indicate end of stream
            outputStream.write(new byte[4]);
            outputStream.flush();

            // Read response
            StringBuilder response = new StringBuilder();
            int b;
            while ((b = responseStream.read()) != -1 && b != 0) {
                response.append((char) b);
            }

            return parseClamAVResponse(response.toString());
        }
    }

    private String sendClamAVCommand(String command) throws IOException {
        try (Socket socket = new Socket(clamavHost, clamavPort)) {
            socket.setSoTimeout(clamavTimeout);

            OutputStream outputStream = socket.getOutputStream();
            InputStream inputStream = socket.getInputStream();

            outputStream.write(command.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();

            StringBuilder response = new StringBuilder();
            int b;
            while ((b = inputStream.read()) != -1 && b != 0) {
                response.append((char) b);
            }

            return response.toString();
        }
    }

    private ClamAVResponse parseClamAVResponse(String response) {
        response = response.trim();

        if (response.endsWith("OK")) {
            return new ClamAVResponse(true, null, null);
        } else if (response.contains("FOUND")) {
            // Extract threat name: "stream: ThreatName FOUND"
            String threatName = response.replace("stream:", "")
                    .replace("FOUND", "")
                    .trim();
            String category = categorizeThreat(threatName);
            return new ClamAVResponse(false, threatName, category);
        } else if (response.contains("ERROR")) {
            throw new RuntimeException("ClamAV error: " + response);
        } else {
            throw new RuntimeException("Unexpected ClamAV response: " + response);
        }
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private ScanResult buildScanResult(ClamAVResponse response, MultipartFile file,
            String fileHash, long durationMs) {
        if (response.isClean()) {
            return ScanResult.builder()
                    .status(ScanStatus.CLEAN)
                    .message("No threats detected")
                    .fileHash(fileHash)
                    .originalFilename(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .scanDurationMs(durationMs)
                    .engine("ClamAV")
                    .build();
        } else {
            return ScanResult.builder()
                    .status(ScanStatus.INFECTED)
                    .message("Threat detected: " + response.threatName())
                    .threatName(response.threatName())
                    .threatCategory(response.threatCategory())
                    .threatSeverity(determineSeverity(response.threatCategory()))
                    .fileHash(fileHash)
                    .originalFilename(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .scanDurationMs(durationMs)
                    .engine("ClamAV")
                    .build();
        }
    }

    private void handleInfectedFile(ScanResult result, MultipartFile file,
            String context, Long contextId, User uploader) {
        log.error("SECURITY ALERT: Infected file detected! file={}, threat={}, uploader={}, context={}",
                file.getOriginalFilename(), result.getThreatName(),
                uploader != null ? uploader.getId() : "anonymous", context);

        // Log security event
        auditLogService.log(
                uploader,
                "MALWARE_DETECTED",
                context,
                contextId,
                String.format("Malware detected in upload: %s (Threat: %s)",
                        file.getOriginalFilename(), result.getThreatName()),
                null, null);

        // TODO: Send alert to admin/security team
        // TODO: Quarantine the file if stored temporarily
    }

    private void logScanResult(ScanResult result, MultipartFile file,
            String context, Long contextId, User uploader) {
        String action = result.getStatus() == ScanStatus.CLEAN ? "FILE_SCAN_CLEAN"
                : result.getStatus() == ScanStatus.INFECTED ? "FILE_SCAN_INFECTED" : "FILE_SCAN_ERROR";

        auditLogService.log(
                uploader,
                action,
                context,
                contextId,
                String.format("File scan result: %s, file=%s, duration=%dms",
                        result.getStatus(), file.getOriginalFilename(), result.getScanDurationMs()),
                null, null);
    }

    private String calculateFileHash(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to calculate file hash: {}", e.getMessage());
            return null;
        }
    }

    private String categorizeThreat(String threatName) {
        threatName = threatName.toLowerCase();
        if (threatName.contains("trojan"))
            return "TROJAN";
        if (threatName.contains("ransomware"))
            return "RANSOMWARE";
        if (threatName.contains("worm"))
            return "WORM";
        if (threatName.contains("spyware"))
            return "SPYWARE";
        if (threatName.contains("adware"))
            return "ADWARE";
        if (threatName.contains("backdoor"))
            return "BACKDOOR";
        if (threatName.contains("rootkit"))
            return "ROOTKIT";
        if (threatName.contains("phishing"))
            return "PHISHING";
        return "MALWARE";
    }

    private ThreatSeverity determineSeverity(String category) {
        return switch (category) {
            case "RANSOMWARE", "ROOTKIT", "BACKDOOR" -> ThreatSeverity.CRITICAL;
            case "TROJAN", "WORM" -> ThreatSeverity.HIGH;
            case "SPYWARE", "PHISHING" -> ThreatSeverity.MEDIUM;
            case "ADWARE" -> ThreatSeverity.LOW;
            default -> ThreatSeverity.HIGH;
        };
    }

    // ============================================================
    // DATA TYPES
    // ============================================================

    public enum ScanStatus {
        PENDING, SCANNING, CLEAN, INFECTED, ERROR, TIMEOUT
    }

    public enum ThreatSeverity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    private record ClamAVResponse(boolean isClean, String threatName, String threatCategory) {
    }

    @lombok.Data
    @lombok.Builder
    public static class ScanResult {
        private ScanStatus status;
        private String message;
        private String threatName;
        private String threatCategory;
        private ThreatSeverity threatSeverity;
        private String fileHash;
        private String originalFilename;
        private long fileSize;
        private long scanDurationMs;
        private String engine;
        private boolean skipped;
    }
}
