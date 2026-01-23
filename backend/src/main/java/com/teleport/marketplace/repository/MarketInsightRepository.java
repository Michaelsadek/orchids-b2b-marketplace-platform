package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.MarketInsight;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MarketInsightRepository extends JpaRepository<MarketInsight, Long> {
    
    List<MarketInsight> findByProductCategory(String productCategory);
    
    @Query("SELECT mi FROM MarketInsight mi WHERE mi.productCategory = :category AND mi.periodType = :periodType ORDER BY mi.periodStart DESC")
    List<MarketInsight> findByCategoryAndPeriodType(
        @Param("category") String category,
        @Param("periodType") MarketInsight.PeriodType periodType,
        Pageable pageable
    );
    
    @Query("SELECT mi FROM MarketInsight mi WHERE mi.productCategory = :category AND mi.periodStart <= :date AND mi.periodEnd >= :date AND mi.periodType = :periodType")
    Optional<MarketInsight> findByCategoryAndDate(
        @Param("category") String category,
        @Param("date") LocalDate date,
        @Param("periodType") MarketInsight.PeriodType periodType
    );
    
    @Query("SELECT mi FROM MarketInsight mi WHERE mi.isPremiumContent = false ORDER BY mi.periodStart DESC")
    List<MarketInsight> findFreeInsights(Pageable pageable);
    
    @Query("SELECT mi FROM MarketInsight mi WHERE mi.demandIndicator IN ('HIGH', 'VERY_HIGH') ORDER BY mi.rfqCount DESC")
    List<MarketInsight> findHighDemandCategories(Pageable pageable);
    
    @Query("SELECT mi FROM MarketInsight mi WHERE mi.originCountry = :country OR mi.destinationCountry = :country ORDER BY mi.periodStart DESC")
    List<MarketInsight> findByCountry(@Param("country") String country, Pageable pageable);
}
