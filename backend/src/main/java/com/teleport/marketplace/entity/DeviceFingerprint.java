package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "device_fingerprints")
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceFingerprint extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "fingerprint_hash", nullable = false)
    private String fingerprintHash;

    @Column(name = "device_type")
    private String deviceType;

    private String browser;

    private String os;

    @Column(name = "screen_resolution")
    private String screenResolution;

    private String timezone;

    private String language;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "ip_country")
    private String ipCountry;

    @Column(name = "ip_city")
    private String ipCity;

    @Column(name = "is_vpn")
    @Builder.Default
    private Boolean isVpn = false;

    @Column(name = "is_proxy")
    @Builder.Default
    private Boolean isProxy = false;

    @Column(name = "is_tor")
    @Builder.Default
    private Boolean isTor = false;

    @Column(name = "trust_score")
    @Builder.Default
    private Integer trustScore = 100;

    @Column(name = "first_seen_at")
    private LocalDateTime firstSeenAt;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    @Column(name = "times_seen")
    @Builder.Default
    private Integer timesSeen = 1;

    @Column(name = "is_blocked")
    @Builder.Default
    private Boolean isBlocked = false;

    @Column(name = "blocked_reason")
    private String blockedReason;

    @Column(name = "is_trusted")
    @Builder.Default
    private Boolean isTrusted = true;

    // Compatibility methods
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public String getBlockReason() {
        return blockedReason;
    }

    public void setBlockReason(String blockReason) {
        this.blockedReason = blockReason;
    }

    public Boolean getIsTrusted() {
        return isTrusted;
    }

    public void setIsTrusted(Boolean isTrusted) {
        this.isTrusted = isTrusted;
    }
}
