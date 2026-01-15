package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.TradeEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TradeEventRepository extends JpaRepository<TradeEvent, Long> {
    
    @Query("SELECT e FROM TradeEvent e WHERE e.startDate >= :date ORDER BY e.startDate ASC")
    Page<TradeEvent> findUpcomingEvents(@Param("date") LocalDate date, Pageable pageable);
    
    List<TradeEvent> findByCountry(String country);
    
    List<TradeEvent> findByIndustry(String industry);
    
    @Query("SELECT e FROM TradeEvent e WHERE " +
           "(:country IS NULL OR e.country = :country) AND " +
           "(:industry IS NULL OR e.industry = :industry) AND " +
           "e.startDate >= :startDate")
    Page<TradeEvent> searchEvents(
        @Param("country") String country,
        @Param("industry") String industry,
        @Param("startDate") LocalDate startDate,
        Pageable pageable
    );
}
