package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.DeviceFingerprint;
import com.teleport.marketplace.entity.DeviceAccountLink;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.repository.DeviceFingerprintRepository;
import com.teleport.marketplace.repository.DeviceAccountLinkRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for device fingerprinting and multi-account fraud detection.
 * 
 * Features:
 * - Capture browser/device fingerprints
 * - Detect VPN/Tor/proxy usage
 * - Identify multiple accounts from same device
 * - Risk scoring based on device trust
 */
@Service
public class DeviceFingerprintService {

    private static final Logger log = LoggerFactory.getLogger(DeviceFingerprintService.class);

    @Autowired
    private DeviceFingerprintRepository fingerprintRepository;

    @Autowired
    private DeviceAccountLinkRepository deviceAccountLinkRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FraudRiskScoringService fraudRiskScoringService;

    @Value("${device.fingerprint.vpn-detection-enabled:true}")
    private boolean vpnDetectionEnabled;

    @Value("${device.fingerprint.multi-account-threshold:3}")
    private int multiAccountThreshold;

    /**
     * Capture and store device fingerprint on login/registration.
     */
    @Transactional
    public DeviceFingerprint captureFingerprint(Long userId, HttpServletRequest request, FingerprintData clientData) {
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");

        // Generate composite fingerprint hash
        String fingerprintHash = generateFingerprintHash(clientData, userAgent, ipAddress);

        // Check for existing fingerprint
        Optional<DeviceFingerprint> existing = fingerprintRepository.findByUserIdAndFingerprintHash(userId,
                fingerprintHash);

        if (existing.isPresent()) {
            // Update existing record
            DeviceFingerprint fp = existing.get();
            fp.setLastSeenAt(LocalDateTime.now());
            fp.setTimesSeen(fp.getTimesSeen() + 1);
            fp.setIpAddress(ipAddress);
            return fingerprintRepository.save(fp);
        }

        // Analyze IP for VPN/proxy/Tor
        IpAnalysis ipAnalysis = analyzeIpAddress(ipAddress);

        // Calculate device risk score
        int riskScore = calculateDeviceRiskScore(clientData, ipAnalysis, userAgent);

        // Create new fingerprint record
        DeviceFingerprint fingerprint = DeviceFingerprint.builder()
                .user(userRepository.findById(userId).orElse(null))
                .fingerprintHash(fingerprintHash)
                .browser(clientData.browserHash)
                .deviceType(clientData.platform)
                .screenResolution(clientData.screenResolution)
                .timezone(clientData.timezone)
                .language(clientData.language)
                .ipAddress(ipAddress)
                .ipCountry(ipAnalysis.country)
                .ipCity(ipAnalysis.city)
                .isVpn(ipAnalysis.isVpn)
                .isTor(ipAnalysis.isTor)
                .isProxy(ipAnalysis.isProxy)
                .trustScore(100 - riskScore) // Convert risk to trust
                .firstSeenAt(LocalDateTime.now())
                .lastSeenAt(LocalDateTime.now())
                .timesSeen(1)
                .isBlocked(false)
                .build();

        DeviceFingerprint saved = fingerprintRepository.save(fingerprint);

        // Track device-account link for multi-account detection
        trackDeviceAccountLink(fingerprintHash, userId, ipAddress);

        // Check for multi-account abuse
        checkMultiAccountAbuse(fingerprintHash, userId);

        log.info("Device fingerprint captured for user {}: risk={}, vpn={}, tor={}",
                userId, riskScore, ipAnalysis.isVpn, ipAnalysis.isTor);

        return saved;
    }

    /**
     * Check if device is high-risk (VPN, Tor, etc.)
     */
    public boolean isHighRiskDevice(Long userId) {
        List<DeviceFingerprint> fingerprints = fingerprintRepository.findByUserId(userId);

        return fingerprints.stream().anyMatch(fp -> (fp.getTrustScore() != null && fp.getTrustScore() <= 30) ||
                Boolean.TRUE.equals(fp.getIsTor()) ||
                Boolean.TRUE.equals(fp.getIsBlocked()));
    }

    /**
     * Detect if same device is used by multiple accounts.
     */
    public MultiAccountResult detectMultipleAccounts(String fingerprintHash) {
        List<DeviceAccountLink> links = deviceAccountLinkRepository.findByFingerprintHash(fingerprintHash);

        MultiAccountResult result = new MultiAccountResult();
        result.deviceLinkedAccounts = links.size();
        result.isMultiAccount = links.size() > 1;
        result.isSuspicious = links.size() >= multiAccountThreshold;
        result.linkedUserIds = links.stream().map(DeviceAccountLink::getUserId).toList();

        return result;
    }

    /**
     * Get all fingerprints for a user (for admin review).
     */
    public List<DeviceFingerprint> getUserFingerprints(Long userId) {
        return fingerprintRepository.findByUserId(userId);
    }

    /**
     * Mark a device as trusted (whitelist).
     */
    @Transactional
    public DeviceFingerprint trustDevice(Long fingerprintId, Long adminUserId) {
        DeviceFingerprint fp = fingerprintRepository.findById(fingerprintId)
                .orElseThrow(() -> new RuntimeException("Fingerprint not found"));

        fp.setIsTrusted(true);
        int currentScore = fp.getTrustScore() != null ? fp.getTrustScore() : 0;
        fp.setTrustScore(Math.min(100, currentScore + 30));

        return fingerprintRepository.save(fp);
    }

    /**
     * Block a device (blacklist).
     */
    @Transactional
    public DeviceFingerprint blockDevice(Long fingerprintId, Long adminUserId, String reason) {
        DeviceFingerprint fp = fingerprintRepository.findById(fingerprintId)
                .orElseThrow(() -> new RuntimeException("Fingerprint not found"));

        fp.setIsBlocked(true);
        fp.setBlockedReason(reason);
        fp.setTrustScore(0);

        // Also flag the user
        Long fpUserId = fp.getUserId();
        if (fpUserId != null) {
            User user = userRepository.findById(fpUserId).orElse(null);
            if (user != null) {
                fraudRiskScoringService.flagUser(user, FraudFlag.Severity.HIGH,
                        "DEVICE_BLOCKED", reason);
            }
        }

        return fingerprintRepository.save(fp);
    }

    /**
     * Check if login should be blocked based on device.
     */
    public BlockDecision shouldBlockLogin(Long userId, String fingerprintHash) {
        BlockDecision decision = new BlockDecision();
        decision.shouldBlock = false;

        // Check if this specific fingerprint is blocked
        Optional<DeviceFingerprint> fp = fingerprintRepository.findByFingerprintHash(fingerprintHash);
        if (fp.isPresent() && Boolean.TRUE.equals(fp.get().getIsBlocked())) {
            decision.shouldBlock = true;
            decision.reason = "Device is blocked: " + fp.get().getBlockReason();
            return decision;
        }

        // Check for multi-account abuse
        MultiAccountResult multiAccount = detectMultipleAccounts(fingerprintHash);
        if (multiAccount.isSuspicious) {
            decision.requireMfa = true;
            decision.reason = "Device linked to multiple accounts";
        }

        return decision;
    }

    // ============================================================
    // PRIVATE HELPER METHODS
    // ============================================================

    private void trackDeviceAccountLink(String fingerprintHash, Long userId, String ipAddress) {
        Optional<DeviceAccountLink> existing = deviceAccountLinkRepository
                .findByFingerprintHashAndUserId(fingerprintHash, userId);

        if (existing.isPresent()) {
            DeviceAccountLink link = existing.get();
            link.setLastSeen(LocalDateTime.now());
            deviceAccountLinkRepository.save(link);
        } else {
            DeviceAccountLink link = DeviceAccountLink.builder()
                    .fingerprintHash(fingerprintHash)
                    .userId(userId)
                    .ipAddress(ipAddress)
                    .firstSeen(LocalDateTime.now())
                    .lastSeen(LocalDateTime.now())
                    .build();
            deviceAccountLinkRepository.save(link);
        }
    }

    private void checkMultiAccountAbuse(String fingerprintHash, Long userId) {
        List<DeviceAccountLink> links = deviceAccountLinkRepository.findByFingerprintHash(fingerprintHash);

        if (links.size() >= multiAccountThreshold) {
            log.warn("Multi-account detected! Device {} used by {} accounts",
                    fingerprintHash.substring(0, 8), links.size());

            // Flag all linked users
            for (DeviceAccountLink link : links) {
                User user = userRepository.findById(link.getUserId()).orElse(null);
                if (user != null) {
                    fraudRiskScoringService.flagUser(user, FraudFlag.Severity.MEDIUM,
                            "MULTI_ACCOUNT_DEVICE",
                            "Device shared with " + (links.size() - 1) + " other accounts");
                }
            }
        }
    }

    private String generateFingerprintHash(FingerprintData data, String userAgent, String ip) {
        try {
            String combined = String.join("|",
                    data.browserHash != null ? data.browserHash : "",
                    data.canvasHash != null ? data.canvasHash : "",
                    data.webglHash != null ? data.webglHash : "",
                    data.platform != null ? data.platform : "",
                    data.screenResolution != null ? data.screenResolution : "",
                    data.timezone != null ? data.timezone : "");

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(combined.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to generate fingerprint hash", e);
            return "fallback_" + System.currentTimeMillis();
        }
    }

    private IpAnalysis analyzeIpAddress(String ipAddress) {
        IpAnalysis analysis = new IpAnalysis();
        analysis.country = "US"; // Default, would be from GeoIP
        analysis.city = "Unknown";
        // analysis.asn = "Unknown";
        analysis.isVpn = false;
        analysis.isTor = false;
        analysis.isProxy = false;
        analysis.isDatacenter = false;

        if (!vpnDetectionEnabled) {
            return analysis;
        }

        // TODO: Integrate with MaxMind GeoIP2 or IPQualityScore
        // This is where you'd call the external API:
        //
        // MaxMind example:
        // DatabaseReader reader = new DatabaseReader.Builder(database).build();
        // IspResponse response = reader.isp(InetAddress.getByName(ipAddress));
        // analysis.asn = response.getAutonomousSystemOrganization();
        //
        // IPQualityScore example:
        // String url = "https://ipqualityscore.com/api/json/ip/" + apiKey + "/" +
        // ipAddress;
        // Response resp = httpClient.get(url);
        // analysis.isVpn = resp.getBoolean("vpn");
        // analysis.isTor = resp.getBoolean("tor");

        // For now, detect obvious patterns
        if (ipAddress != null) {
            // Tor exit nodes often end in specific patterns
            if (ipAddress.startsWith("185.220") || ipAddress.startsWith("51.15")) {
                analysis.isTor = true;
            }
            // Datacenter IP ranges (simplified)
            if (ipAddress.startsWith("104.") || ipAddress.startsWith("172.")) {
                analysis.isDatacenter = true;
            }
        }

        return analysis;
    }

    private int calculateDeviceRiskScore(FingerprintData data, IpAnalysis ipAnalysis, String userAgent) {
        int score = 0;

        // VPN/Tor/Proxy indicators
        if (ipAnalysis.isTor)
            score += 50;
        if (ipAnalysis.isVpn)
            score += 30;
        if (ipAnalysis.isProxy)
            score += 25;
        if (ipAnalysis.isDatacenter)
            score += 15;

        // Missing fingerprint components (bot/headless browser indicators)
        if (data.canvasHash == null || data.canvasHash.isEmpty())
            score += 15;
        if (data.webglHash == null || data.webglHash.isEmpty())
            score += 10;

        // Suspicious user agents
        if (userAgent != null) {
            String ua = userAgent.toLowerCase();
            if (ua.contains("headless"))
                score += 40;
            if (ua.contains("selenium"))
                score += 50;
            if (ua.contains("phantomjs"))
                score += 50;
            if (ua.contains("wget") || ua.contains("curl"))
                score += 30;
        }

        return Math.min(score, 100);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // Handle comma-separated IPs (X-Forwarded-For can have multiple)
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    public static class FingerprintData {
        public String browserHash;
        public String canvasHash;
        public String webglHash;
        public String platform;
        public String screenResolution;
        public String timezone;
        public String language;
    }

    private static class IpAnalysis {
        String country;
        String city;
        // String asn;
        boolean isVpn;
        boolean isTor;
        boolean isProxy;
        boolean isDatacenter;
    }

    public static class MultiAccountResult {
        public int deviceLinkedAccounts;
        public boolean isMultiAccount;
        public boolean isSuspicious;
        public List<Long> linkedUserIds;
    }

    public static class BlockDecision {
        public boolean shouldBlock;
        public boolean requireMfa;
        public String reason;
    }
}
