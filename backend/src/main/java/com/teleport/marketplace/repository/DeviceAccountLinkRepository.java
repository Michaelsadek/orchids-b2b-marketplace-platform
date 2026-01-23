package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.DeviceAccountLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceAccountLinkRepository extends JpaRepository<DeviceAccountLink, Long> {

    List<DeviceAccountLink> findByFingerprintHash(String fingerprintHash);

    List<DeviceAccountLink> findByUserId(Long userId);

    Optional<DeviceAccountLink> findByFingerprintHashAndUserId(String fingerprintHash, Long userId);

    int countByFingerprintHash(String fingerprintHash);
}
