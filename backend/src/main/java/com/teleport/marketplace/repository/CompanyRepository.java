package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
        Optional<Company> findByUser(User user);

        Optional<Company> findByUserId(Long userId);

        Optional<Company> findByRegistrationNumber(String registrationNumber);

        @org.springframework.data.jpa.repository.Query("SELECT c FROM Company c WHERE lower(c.companyName) LIKE lower(concat('%', :query, '%')) OR lower(c.registrationNumber) LIKE lower(concat('%', :query, '%'))")
        org.springframework.data.domain.Page<Company> searchByQuery(
                        @org.springframework.data.repository.query.Param("query") String query,
                        org.springframework.data.domain.Pageable pageable);

        java.util.List<Company> findByVerificationStatus(Company.VerificationStatus status);

        org.springframework.data.domain.Page<Company> findByBusinessType(Company.BusinessType businessType,
                        org.springframework.data.domain.Pageable pageable);

        java.util.List<Company> findByBusinessType(Company.BusinessType businessType);

        @org.springframework.data.jpa.repository.Query("SELECT c FROM Company c WHERE (:businessType IS NULL OR c.businessType = :businessType) AND (:country IS NULL OR c.country = :country) AND (:verified IS NULL OR ( :verified = true AND c.verificationStatus = :#{T(com.teleport.marketplace.entity.Company.VerificationStatus).APPROVED} ) )")
        org.springframework.data.domain.Page<Company> searchCompanies(
                        @org.springframework.data.repository.query.Param("businessType") Company.BusinessType businessType,
                        @org.springframework.data.repository.query.Param("country") String country,
                        @org.springframework.data.repository.query.Param("verified") Boolean verified,
                        org.springframework.data.domain.Pageable pageable);

        java.util.Optional<Company> findByStripeAccountId(String stripeAccountId);

        // Enterprise admin dashboard methods
        long countByLegalVerificationStatus(Company.LegalVerificationStatus status);

        org.springframework.data.domain.Page<Company> findByLegalVerificationStatus(
                        Company.LegalVerificationStatus status,
                        org.springframework.data.domain.Pageable pageable);
}
