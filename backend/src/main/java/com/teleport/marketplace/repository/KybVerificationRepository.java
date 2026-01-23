package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.KybVerification;
import com.teleport.marketplace.entity.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KybVerificationRepository extends JpaRepository<KybVerification, Long> {
    
    Optional<KybVerification> findByCompanyId(Long companyId);
    
    boolean existsByCompanyId(Long companyId);
    
    Page<KybVerification> findByStatus(VerificationStatus status, Pageable pageable);
    
    List<KybVerification> findByStatusIn(List<VerificationStatus> statuses);
    
    @Query("SELECT k FROM KybVerification k WHERE k.riskScore >= :minScore")
    List<KybVerification> findHighRiskVerifications(int minScore);
    
    @Query("SELECT COUNT(k) FROM KybVerification k WHERE k.status = :status")
    long countByStatus(VerificationStatus status);
}
