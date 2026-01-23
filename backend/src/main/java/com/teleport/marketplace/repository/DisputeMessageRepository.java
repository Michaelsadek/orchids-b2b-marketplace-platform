package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.DisputeMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisputeMessageRepository extends JpaRepository<DisputeMessage, Long> {
    
    List<DisputeMessage> findByDisputeIdOrderByCreatedAtAsc(Long disputeId);
    
    List<DisputeMessage> findByDisputeIdAndIsAdminMessageTrue(Long disputeId);
    
    List<DisputeMessage> findBySenderId(Long senderId);
}
