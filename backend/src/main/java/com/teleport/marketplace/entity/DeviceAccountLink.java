package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Tracks which devices (fingerprints) are linked to which user accounts.
 * Used for multi-account fraud detection.
 */
@Entity
@Table(name = "device_account_links", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "fingerprint_hash", "user_id" })
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceAccountLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fingerprint_hash", nullable = false)
    private String fingerprintHash;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "first_seen")
    private LocalDateTime firstSeen;

    @Column(name = "last_seen")
    private LocalDateTime lastSeen;
}
