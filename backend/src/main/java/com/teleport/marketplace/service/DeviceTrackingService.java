package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.DeviceFingerprint;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.DeviceFingerprintRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Optional;

@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceTrackingService {

    private final DeviceFingerprintRepository deviceRepository;

    @Transactional
    public DeviceFingerprint trackDevice(HttpServletRequest request, User user) {
        String fingerprintHash = generateFingerprint(request);
        String ipAddress = getClientIp(request);
        
        Optional<DeviceFingerprint> existing = deviceRepository.findByFingerprintHash(fingerprintHash);
        
        if (existing.isPresent()) {
            DeviceFingerprint device = existing.get();
            device.setLastSeenAt(LocalDateTime.now());
            device.setTimesSeen(device.getTimesSeen() + 1);
            if (user != null && device.getUser() == null) {
                device.setUser(user);
            }
            return deviceRepository.save(device);
        }
        
        DeviceFingerprint newDevice = DeviceFingerprint.builder()
                .user(user)
                .fingerprintHash(fingerprintHash)
                .deviceType(detectDeviceType(request))
                .browser(detectBrowser(request))
                .os(detectOS(request))
                .ipAddress(ipAddress)
                .timezone(request.getHeader("X-Timezone"))
                .language(request.getHeader("Accept-Language"))
                .firstSeenAt(LocalDateTime.now())
                .lastSeenAt(LocalDateTime.now())
                .timesSeen(1)
                .isVpn(false)
                .isProxy(false)
                .isTor(false)
                .trustScore(100)
                .isBlocked(false)
                .build();
        
        return deviceRepository.save(newDevice);
    }

    public boolean isDeviceBlocked(HttpServletRequest request) {
        String fingerprintHash = generateFingerprint(request);
        return deviceRepository.existsByFingerprintHashAndIsBlockedTrue(fingerprintHash);
    }

    @Transactional
    public void blockDevice(String fingerprintHash, String reason) {
        deviceRepository.findByFingerprintHash(fingerprintHash).ifPresent(device -> {
            device.setIsBlocked(true);
            device.setBlockedReason(reason);
            deviceRepository.save(device);
            log.warn("Device blocked: {} - {}", fingerprintHash, reason);
        });
    }

    private String generateFingerprint(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append(request.getHeader("User-Agent"));
        sb.append(request.getHeader("Accept-Language"));
        sb.append(request.getHeader("Accept-Encoding"));
        
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return sb.toString().hashCode() + "";
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }

    private String detectDeviceType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "UNKNOWN";
        
        userAgent = userAgent.toLowerCase();
        if (userAgent.contains("mobile") || userAgent.contains("android") || userAgent.contains("iphone")) {
            return "MOBILE";
        } else if (userAgent.contains("tablet") || userAgent.contains("ipad")) {
            return "TABLET";
        }
        return "DESKTOP";
    }

    private String detectBrowser(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "UNKNOWN";
        
        if (userAgent.contains("Chrome") && !userAgent.contains("Edg")) return "Chrome";
        if (userAgent.contains("Firefox")) return "Firefox";
        if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) return "Safari";
        if (userAgent.contains("Edg")) return "Edge";
        if (userAgent.contains("MSIE") || userAgent.contains("Trident")) return "IE";
        return "Other";
    }

    private String detectOS(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "UNKNOWN";
        
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac")) return "macOS";
        if (userAgent.contains("Linux") && !userAgent.contains("Android")) return "Linux";
        if (userAgent.contains("Android")) return "Android";
        if (userAgent.contains("iPhone") || userAgent.contains("iPad")) return "iOS";
        return "Other";
    }
}
