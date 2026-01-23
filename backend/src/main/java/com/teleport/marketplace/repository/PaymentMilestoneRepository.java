package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.PaymentMilestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentMilestoneRepository extends JpaRepository<PaymentMilestone, Long> {
    
    List<PaymentMilestone> findByEscrowPaymentIdOrderBySequenceOrderAsc(Long escrowPaymentId);
    
    List<PaymentMilestone> findByStatus(PaymentMilestone.MilestoneStatus status);
    
    @Query("SELECT pm FROM PaymentMilestone pm WHERE pm.escrowPayment.id = :escrowId AND pm.status = :status")
    List<PaymentMilestone> findByEscrowAndStatus(@Param("escrowId") Long escrowId, @Param("status") PaymentMilestone.MilestoneStatus status);
    
    @Query("SELECT pm FROM PaymentMilestone pm WHERE pm.escrowPayment.id = :escrowId AND pm.sequenceOrder = " +
           "(SELECT MIN(pm2.sequenceOrder) FROM PaymentMilestone pm2 WHERE pm2.escrowPayment.id = :escrowId AND pm2.status = 'PENDING')")
    PaymentMilestone findNextPendingMilestone(@Param("escrowId") Long escrowId);
}
