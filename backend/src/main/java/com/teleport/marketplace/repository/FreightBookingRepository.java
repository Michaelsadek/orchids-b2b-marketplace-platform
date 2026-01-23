package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.FreightBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FreightBookingRepository extends JpaRepository<FreightBooking, Long> {

    List<FreightBooking> findByOrderId(Long orderId);

    List<FreightBooking> findByQuoteId(Long quoteId);

    List<FreightBooking> findByStatus(String status);

    List<FreightBooking> findByBookedBy(Long bookedBy);

    @Query("SELECT COALESCE(SUM(b.ourCommission), 0) FROM FreightBooking b WHERE b.createdAt BETWEEN ?1 AND ?2 AND b.status != 'CANCELLED'")
    BigDecimal sumCommissionsByDateRange(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COUNT(b) FROM FreightBooking b WHERE b.status = ?1")
    long countByStatus(String status);
}
