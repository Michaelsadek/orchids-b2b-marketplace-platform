package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.CompanySubscription;
import com.tradehub.marketplace.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanySubscriptionRepository extends JpaRepository<CompanySubscription, Long> {
    Optional<CompanySubscription> findByCompany(Company company);
}
