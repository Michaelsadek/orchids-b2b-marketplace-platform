package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.FreightQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FreightQuoteRepository extends JpaRepository<FreightQuote, Long> {

    List<FreightQuote> findByRfqId(Long rfqId);

    List<FreightQuote> findByOrderId(Long orderId);

    List<FreightQuote> findByRfqIdAndStatus(Long rfqId, String status);

    List<FreightQuote> findByRequestedBy(Long requestedBy);

    List<FreightQuote> findByStatus(String status);
}
