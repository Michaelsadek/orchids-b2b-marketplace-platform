package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.ComplianceRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ComplianceRuleRepository extends JpaRepository<ComplianceRule, Long> {
    
    @Query("SELECT cr FROM ComplianceRule cr WHERE cr.isActive = true AND " +
           "(cr.originCountry IS NULL OR cr.originCountry = :origin) AND " +
           "(cr.destinationCountry IS NULL OR cr.destinationCountry = :destination) AND " +
           "(cr.effectiveFrom IS NULL OR cr.effectiveFrom <= :now) AND " +
           "(cr.effectiveUntil IS NULL OR cr.effectiveUntil >= :now)")
    List<ComplianceRule> findApplicableRules(
        @Param("origin") String origin,
        @Param("destination") String destination,
        @Param("now") LocalDateTime now
    );
    
    @Query("SELECT cr FROM ComplianceRule cr WHERE cr.isActive = true AND " +
           "(cr.originCountry IS NULL OR cr.originCountry = :origin) AND " +
           "(cr.destinationCountry IS NULL OR cr.destinationCountry = :destination) AND " +
           "(cr.productCategory IS NULL OR cr.productCategory = :category) AND " +
           "(cr.effectiveFrom IS NULL OR cr.effectiveFrom <= :now) AND " +
           "(cr.effectiveUntil IS NULL OR cr.effectiveUntil >= :now)")
    List<ComplianceRule> findApplicableRulesWithCategory(
        @Param("origin") String origin,
        @Param("destination") String destination,
        @Param("category") String category,
        @Param("now") LocalDateTime now
    );
    
    @Query("SELECT cr FROM ComplianceRule cr WHERE cr.isActive = true AND cr.hsCodePattern LIKE :hsCode%")
    List<ComplianceRule> findByHsCode(@Param("hsCode") String hsCode);
    
    List<ComplianceRule> findByRuleTypeAndIsActiveTrue(ComplianceRule.RuleType ruleType);
    
    List<ComplianceRule> findByOriginCountryAndIsActiveTrue(String originCountry);
    
    List<ComplianceRule> findByDestinationCountryAndIsActiveTrue(String destinationCountry);
    
    List<ComplianceRule> findByProductCategoryAndIsActiveTrue(String productCategory);
    
    @Query("SELECT cr FROM ComplianceRule cr WHERE cr.severityLevel = :severity AND cr.isActive = true")
    List<ComplianceRule> findBySeverityLevel(@Param("severity") ComplianceRule.SeverityLevel severity);
}
