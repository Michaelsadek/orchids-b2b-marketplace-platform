package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.TrustScoreHistory;
import com.teleport.marketplace.entity.TrustScoreHistory.ChangeReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for TrustScoreHistory entity.
 */
@Repository
public interface TrustScoreHistoryRepository extends JpaRepository<TrustScoreHistory, Long> {

    List<TrustScoreHistory> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<TrustScoreHistory> findByCompanyIdAndChangeReason(Long companyId, ChangeReason changeReason);

    @Query("SELECT tsh FROM TrustScoreHistory tsh WHERE tsh.company.id = :companyId " +
            "AND tsh.createdAt >= :since ORDER BY tsh.createdAt DESC")
    List<TrustScoreHistory> findRecentHistory(
            @Param("companyId") Long companyId,
            @Param("since") LocalDateTime since);

    @Query("SELECT SUM(tsh.changeAmount) FROM TrustScoreHistory tsh " +
            "WHERE tsh.company.id = :companyId AND tsh.createdAt >= :since")
    Integer sumChangesSince(@Param("companyId") Long companyId, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(tsh) FROM TrustScoreHistory tsh WHERE tsh.company.id = :companyId " +
            "AND tsh.changeReason = :reason")
    long countByChangeReason(@Param("companyId") Long companyId, @Param("reason") ChangeReason reason);
}
