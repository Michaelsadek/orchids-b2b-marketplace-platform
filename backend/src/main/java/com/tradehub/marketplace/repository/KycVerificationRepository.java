package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.KycVerification;
import com.tradehub.marketplace.entity.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KycVerificationRepository extends JpaRepository<KycVerification, Long> {
    
    Optional<KycVerification> findByUserId(Long userId);
    
    boolean existsByUserId(Long userId);
    
    Page<KycVerification> findByStatus(VerificationStatus status, Pageable pageable);
    
    List<KycVerification> findByStatusIn(List<VerificationStatus> statuses);
    
    @Query("SELECT k FROM KycVerification k WHERE k.riskScore >= :minScore")
    List<KycVerification> findHighRiskVerifications(int minScore);
    
    @Query("SELECT COUNT(k) FROM KycVerification k WHERE k.status = :status")
    long countByStatus(VerificationStatus status);
}
