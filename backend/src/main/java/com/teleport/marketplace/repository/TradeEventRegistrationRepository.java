package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.TradeEventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TradeEventRegistrationRepository extends JpaRepository<TradeEventRegistration, Long> {

    List<TradeEventRegistration> findByUserId(Long userId);

    List<TradeEventRegistration> findByEventId(Long eventId);

    Optional<TradeEventRegistration> findByEventIdAndUserId(Long eventId, Long userId);

    long countByEventIdAndStatus(Long eventId, String status);

    boolean existsByEventIdAndUserId(Long eventId, Long userId);
}
