package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.EscrowPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EscrowPaymentRepository extends JpaRepository<EscrowPayment, Long> {
    
    Optional<EscrowPayment> findByRfqId(Long rfqId);
    
    Optional<EscrowPayment> findByShipmentId(Long shipmentId);
    
    List<EscrowPayment> findByPayerId(Long payerId);
    
    List<EscrowPayment> findByPayeeId(Long payeeId);
    
    List<EscrowPayment> findByStatus(EscrowPayment.EscrowStatus status);
    
    org.springframework.data.domain.Page<EscrowPayment> findByStatus(EscrowPayment.EscrowStatus status, org.springframework.data.domain.Pageable pageable);
    
    long countByStatus(EscrowPayment.EscrowStatus status);
    
    @Query("SELECT ep FROM EscrowPayment ep WHERE ep.payer.id = :userId OR ep.payee.id = :userId ORDER BY ep.createdAt DESC")
    List<EscrowPayment> findByUserInvolved(@Param("userId") Long userId);
    
    @Query("SELECT ep FROM EscrowPayment ep WHERE ep.status = 'FUNDED' AND ep.heldAmount > 0")
    List<EscrowPayment> findWithPendingRelease();
    
    Optional<EscrowPayment> findByStripePaymentIntentId(String stripePaymentIntentId);
    
    Optional<EscrowPayment> findByStripeTransferGroup(String stripeTransferGroup);
    
    @Query("SELECT ep FROM EscrowPayment ep WHERE ep.status IN ('FUNDED', 'PARTIALLY_RELEASED') AND ep.payee.company.id = :companyId")
    List<EscrowPayment> findActiveEscrowsForSeller(@Param("companyId") Long companyId);
}
