package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.Dispute;
import com.teleport.marketplace.entity.EscrowTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    Optional<Dispute> findByEscrow(EscrowTransaction escrow);

    @org.springframework.data.jpa.repository.Query("SELECT d FROM Dispute d WHERE d.raisedBy.id = :userId")
    java.util.List<Dispute> findByOpenedById(@org.springframework.data.repository.query.Param("userId") Long userId);

    org.springframework.data.domain.Page<Dispute> findByStatus(Dispute.DisputeStatus status,
            org.springframework.data.domain.Pageable pageable);

    long countByStatus(Dispute.DisputeStatus status);
}
