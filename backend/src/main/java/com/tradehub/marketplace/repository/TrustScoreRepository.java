package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.TrustScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrustScoreRepository extends JpaRepository<TrustScore, Long> {
    
    Optional<TrustScore> findByCompanyId(Long companyId);
    
    @Query("SELECT ts FROM TrustScore ts WHERE ts.overallScore >= :minScore ORDER BY ts.overallScore DESC")
    List<TrustScore> findByMinimumScore(@Param("minScore") BigDecimal minScore);
    
    @Query("SELECT ts FROM TrustScore ts ORDER BY ts.overallScore DESC")
    List<TrustScore> findAllOrderByScoreDesc();
    
    @Query("SELECT ts FROM TrustScore ts WHERE ts.company.businessType = :type ORDER BY ts.overallScore DESC")
    List<TrustScore> findByCompanyTypeOrderByScoreDesc(@Param("type") com.tradehub.marketplace.entity.Company.BusinessType type);
    
    @Query("SELECT AVG(ts.overallScore) FROM TrustScore ts")
    BigDecimal getAverageScore();
    
    @Query("SELECT ts FROM TrustScore ts WHERE ts.adminOverride = true")
    List<TrustScore> findWithAdminOverride();
}
