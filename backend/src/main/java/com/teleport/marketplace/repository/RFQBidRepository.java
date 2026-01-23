package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.RFQBid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RFQBidRepository extends JpaRepository<RFQBid, Long> {
    List<RFQBid> findByRfqId(Long rfqId);
    List<RFQBid> findByExporterId(Long exporterId);
    List<RFQBid> findByRfqIdAndStatus(Long rfqId, RFQBid.BidStatus status);
    boolean existsByRfqIdAndExporterId(Long rfqId, Long exporterId);
    long countByExporterId(Long exporterId);
}
