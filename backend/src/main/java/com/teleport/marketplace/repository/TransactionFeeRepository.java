package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.TransactionFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionFeeRepository extends JpaRepository<TransactionFee, Long> {

    Optional<TransactionFee> findByOrderId(Long orderId);

    List<TransactionFee> findBySellerCompanyId(Long sellerCompanyId);

    List<TransactionFee> findByStatus(String status);

    @Query("SELECT COALESCE(SUM(f.feeAmount), 0) FROM TransactionFee f WHERE f.status = 'COLLECTED' AND f.collectedAt BETWEEN ?1 AND ?2")
    BigDecimal sumCollectedFees(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COALESCE(SUM(f.feeAmount), 0) FROM TransactionFee f WHERE f.status = 'PENDING'")
    BigDecimal sumPendingFees();

    @Query("SELECT COALESCE(SUM(f.feeAmount), 0) FROM TransactionFee f WHERE f.status = 'WAIVED' AND f.collectedAt BETWEEN ?1 AND ?2")
    BigDecimal sumWaivedFees(LocalDateTime from, LocalDateTime to);

    @Query("SELECT COUNT(f) FROM TransactionFee f WHERE f.status = ?1 AND f.createdAt BETWEEN ?2 AND ?3")
    long countByStatusAndDateRange(String status, LocalDateTime from, LocalDateTime to);
}
