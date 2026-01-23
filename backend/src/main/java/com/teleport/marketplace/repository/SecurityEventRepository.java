package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.SecurityEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {
    
    Page<SecurityEvent> findByIsResolvedFalseOrderByTimestampDesc(Pageable pageable);
    
    Page<SecurityEvent> findBySeverityOrderByTimestampDesc(SecurityEvent.Severity severity, Pageable pageable);
    
    Page<SecurityEvent> findByEventTypeOrderByTimestampDesc(SecurityEvent.SecurityEventType eventType, Pageable pageable);
    
    @Query("SELECT s FROM SecurityEvent s WHERE s.ipAddress = :ip ORDER BY s.timestamp DESC")
    List<SecurityEvent> findByIpAddress(@Param("ip") String ipAddress);
    
    @Query("SELECT s FROM SecurityEvent s WHERE s.timestamp >= :since AND s.severity IN ('HIGH', 'CRITICAL') ORDER BY s.timestamp DESC")
    List<SecurityEvent> findCriticalEventsSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(s) FROM SecurityEvent s WHERE s.ipAddress = :ip AND s.timestamp >= :since")
    long countByIpSince(@Param("ip") String ipAddress, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(s) FROM SecurityEvent s WHERE s.eventType = :type AND s.timestamp >= :since")
    long countByEventTypeSince(@Param("type") SecurityEvent.SecurityEventType type, @Param("since") LocalDateTime since);
    
    @Query("SELECT s.ipAddress, COUNT(s) as cnt FROM SecurityEvent s WHERE s.timestamp >= :since GROUP BY s.ipAddress ORDER BY cnt DESC")
    List<Object[]> findTopOffendingIps(@Param("since") LocalDateTime since, Pageable pageable);
    
    @Query("SELECT s FROM SecurityEvent s WHERE s.userEmail = :email ORDER BY s.timestamp DESC")
    List<SecurityEvent> findByUserEmail(@Param("email") String email, Pageable pageable);
}
