package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.PriceHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    
    List<PriceHistory> findByProductId(Long productId);
    
    List<PriceHistory> findByProductCategory(String productCategory);
    
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.productCategory = :category AND ph.recordDate BETWEEN :startDate AND :endDate ORDER BY ph.recordDate ASC")
    List<PriceHistory> findByCategoryAndDateRange(
        @Param("category") String category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT AVG(ph.price) FROM PriceHistory ph WHERE ph.productCategory = :category AND ph.recordDate BETWEEN :startDate AND :endDate")
    BigDecimal getAveragePriceByCategory(
        @Param("category") String category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT MIN(ph.price) FROM PriceHistory ph WHERE ph.productCategory = :category AND ph.recordDate BETWEEN :startDate AND :endDate")
    BigDecimal getMinPriceByCategory(
        @Param("category") String category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT MAX(ph.price) FROM PriceHistory ph WHERE ph.productCategory = :category AND ph.recordDate BETWEEN :startDate AND :endDate")
    BigDecimal getMaxPriceByCategory(
        @Param("category") String category,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.originCountry = :origin AND ph.destinationCountry = :destination ORDER BY ph.recordDate DESC")
    List<PriceHistory> findByTradeRoute(@Param("origin") String origin, @Param("destination") String destination, Pageable pageable);
    
    @Query("SELECT ph.productCategory, AVG(ph.price) as avgPrice FROM PriceHistory ph WHERE ph.recordDate >= :startDate GROUP BY ph.productCategory ORDER BY avgPrice DESC")
    List<Object[]> getTopCategoriesByPrice(@Param("startDate") LocalDate startDate, Pageable pageable);
}
