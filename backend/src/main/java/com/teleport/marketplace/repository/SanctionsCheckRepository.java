package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.SanctionsCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SanctionsCheckRepository extends JpaRepository<SanctionsCheck, Long> {

    List<SanctionsCheck> findByEntityTypeAndEntityId(String entityType, Long entityId);

    @Query("SELECT s FROM SanctionsCheck s WHERE s.entityType = ?1 AND s.entityId = ?2 ORDER BY s.checkedAt DESC LIMIT 1")
    Optional<SanctionsCheck> findMostRecentByEntityTypeAndEntityId(String entityType, Long entityId);

    List<SanctionsCheck> findByResult(String result);

    List<SanctionsCheck> findByResultAndReviewedAtIsNull(String result);

    List<SanctionsCheck> findByIsActiveAndNextCheckDueBefore(Boolean isActive, LocalDateTime dateTime);

    @Query("SELECT s FROM SanctionsCheck s WHERE s.result = 'POTENTIAL_MATCH' AND s.reviewedAt IS NULL ORDER BY s.checkedAt DESC")
    List<SanctionsCheck> findPendingReviews();

    int countByResultAndReviewedAtIsNull(String result);
}
