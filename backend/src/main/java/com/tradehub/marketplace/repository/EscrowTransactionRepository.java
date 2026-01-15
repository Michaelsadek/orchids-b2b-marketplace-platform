package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.EscrowTransaction;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EscrowTransactionRepository extends JpaRepository<EscrowTransaction, Long> {
    List<EscrowTransaction> findAllByBuyer(User buyer);
    List<EscrowTransaction> findAllBySeller(User seller);
    Optional<EscrowTransaction> findByStripePaymentIntentId(String stripePaymentIntentId);
}
