package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.EscrowApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EscrowApprovalRepository extends JpaRepository<EscrowApproval, Long> {
    List<EscrowApproval> findByEscrowId(Long escrowId);

    List<EscrowApproval> findByMilestoneId(Long milestoneId);

    boolean existsByMilestoneIdAndApproverId(Long milestoneId, Long approverId);
}
