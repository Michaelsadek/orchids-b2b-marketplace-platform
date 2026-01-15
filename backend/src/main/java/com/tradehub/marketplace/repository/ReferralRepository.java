package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.Referral;
import com.tradehub.marketplace.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReferralRepository extends JpaRepository<Referral, Long> {
    List<Referral> findByReferrer(Company referrer);

    Optional<Referral> findByReferred(Company referred);

    Optional<Referral> findByReferralCode(String referralCode);
}
