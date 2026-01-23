package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.DualControlApproval;
import com.teleport.marketplace.entity.DualControlApproval.ApprovalStatus;
import com.teleport.marketplace.entity.DualControlApproval.OperationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for DualControlApproval entity.
 */
@Repository
public interface DualControlApprovalRepository extends JpaRepository<DualControlApproval, Long> {

        List<DualControlApproval> findByStatus(ApprovalStatus status);

        List<DualControlApproval> findByOperationType(OperationType operationType);

        Optional<DualControlApproval> findByReferenceTypeAndReferenceIdAndStatus(
                        String referenceType,
                        Long referenceId,
                        ApprovalStatus status);

        @Query("SELECT dca FROM DualControlApproval dca WHERE dca.status = 'PENDING_SECOND' " +
                        "AND dca.expiresAt < :now")
        List<DualControlApproval> findExpiredApprovals(@Param("now") LocalDateTime now);

        @Query("SELECT dca FROM DualControlApproval dca WHERE dca.status = 'PENDING_SECOND' " +
                        "ORDER BY dca.createdAt ASC")
        List<DualControlApproval> findPendingApprovals();

        @Query("SELECT dca FROM DualControlApproval dca WHERE dca.firstApprover.id = :userId " +
                        "OR dca.secondApprover.id = :userId ORDER BY dca.createdAt DESC")
        List<DualControlApproval> findByApprover(@Param("userId") Long userId);

        boolean existsByReferenceTypeAndReferenceIdAndStatus(
                        String referenceType,
                        Long referenceId,
                        ApprovalStatus status);

        long countByStatus(ApprovalStatus status);
}
