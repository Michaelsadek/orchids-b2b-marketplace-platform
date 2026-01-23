package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.TransactionCap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TransactionCapRepository extends JpaRepository<TransactionCap, Long> {
    Optional<TransactionCap> findByUserId(Long userId);
}
