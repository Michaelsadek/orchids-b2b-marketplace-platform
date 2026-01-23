package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.FraudAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {
    
    List<FraudAlert> findByEntityTypeAndEntityId(String entityType, Long entityId);
    
    Page<FraudAlert> findByStatus(FraudAlert.AlertStatus status, Pageable pageable);
    
    Page<FraudAlert> findByStatusIn(List<FraudAlert.AlertStatus> statuses, Pageable pageable);
    
    Page<FraudAlert> findBySeverity(FraudAlert.Severity severity, Pageable pageable);
    
    @Query("SELECT f FROM FraudAlert f WHERE f.status IN ('OPEN', 'UNDER_REVIEW') ORDER BY f.severity DESC, f.createdAt ASC")
    List<FraudAlert> findOpenAlertsPrioritized();
    
    @Query("SELECT COUNT(f) FROM FraudAlert f WHERE f.status = :status")
    long countByStatus(FraudAlert.AlertStatus status);
    
    @Query("SELECT COUNT(f) FROM FraudAlert f WHERE f.severity = :severity AND f.status = 'OPEN'")
    long countOpenBySeverity(FraudAlert.Severity severity);
}
