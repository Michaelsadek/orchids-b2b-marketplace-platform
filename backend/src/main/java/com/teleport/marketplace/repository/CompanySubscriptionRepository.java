package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.CompanySubscription;
import com.teleport.marketplace.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanySubscriptionRepository extends JpaRepository<CompanySubscription, Long> {
    Optional<CompanySubscription> findByCompany(Company company);
}
