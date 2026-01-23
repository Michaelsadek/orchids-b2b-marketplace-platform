package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.DeviceFingerprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceFingerprintRepository extends JpaRepository<DeviceFingerprint, Long> {

    Optional<DeviceFingerprint> findByFingerprintHash(String fingerprintHash);

    Optional<DeviceFingerprint> findByUserIdAndFingerprintHash(Long userId, String fingerprintHash);

    List<DeviceFingerprint> findByUserId(Long userId);

    List<DeviceFingerprint> findByIpAddress(String ipAddress);

    @Query("SELECT d FROM DeviceFingerprint d WHERE d.isBlocked = true")
    List<DeviceFingerprint> findBlockedDevices();

    @Query("SELECT d FROM DeviceFingerprint d WHERE d.isVpn = true OR d.isProxy = true OR d.isTor = true")
    List<DeviceFingerprint> findSuspiciousDevices();

    boolean existsByFingerprintHashAndIsBlockedTrue(String fingerprintHash);

    @Query("SELECT COUNT(DISTINCT d.fingerprintHash) FROM DeviceFingerprint d WHERE d.user.id = :userId")
    int countDistinctDevicesByUserId(Long userId);
}
