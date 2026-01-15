package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.CompanyBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyBadgeRepository extends JpaRepository<CompanyBadge, Long> {
    
    List<CompanyBadge> findByCompanyIdAndIsActiveTrue(Long companyId);
    
    List<CompanyBadge> findByCompanyId(Long companyId);
    
    List<CompanyBadge> findByBadgeTypeAndIsActiveTrue(CompanyBadge.BadgeType badgeType);
    
    @Query("SELECT cb FROM CompanyBadge cb WHERE cb.company.id = :companyId AND cb.badgeType = :badgeType AND cb.isActive = true")
    List<CompanyBadge> findActiveByCompanyAndType(@Param("companyId") Long companyId, @Param("badgeType") CompanyBadge.BadgeType badgeType);
    
    @Query("SELECT COUNT(cb) FROM CompanyBadge cb WHERE cb.company.id = :companyId AND cb.isActive = true")
    long countActiveByCompanyId(@Param("companyId") Long companyId);
    
    @Query("SELECT cb FROM CompanyBadge cb WHERE cb.expiresAt IS NOT NULL AND cb.expiresAt < CURRENT_TIMESTAMP AND cb.isActive = true")
    List<CompanyBadge> findExpiredBadges();
}
