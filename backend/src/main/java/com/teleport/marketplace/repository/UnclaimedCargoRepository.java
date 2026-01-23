package com.teleport.marketplace.repository;

import java.math.BigDecimal;

import com.teleport.marketplace.entity.UnclaimedCargo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnclaimedCargoRepository extends JpaRepository<UnclaimedCargo, Long> {
    List<UnclaimedCargo> findByShippingCompanyId(Long companyId);

    Page<UnclaimedCargo> findByIsSoldFalse(Pageable pageable);

    Page<UnclaimedCargo> findByStatus(String status, Pageable pageable);

    Page<UnclaimedCargo> findByShippingCompanyIdAndIsSoldFalse(Long companyId, Pageable pageable);

    // Legacy support
    default long countByShippingCompanyIdAndIsSoldFalse(Long companyId) {
        return findByShippingCompanyIdAndStatus(companyId, "AVAILABLE", Pageable.unpaged()).getTotalElements();
    }

    Page<UnclaimedCargo> findByShippingCompanyIdAndStatus(Long companyId, String status, Pageable pageable);

    // Enhanced search
    @Query("SELECT u FROM UnclaimedCargo u WHERE " +
            "(u.status = 'AVAILABLE' OR u.isSold = false) AND " + // Backward compat
            "(:query IS NULL OR LOWER(u.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.location) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
            "(:category IS NULL OR u.category = :category) AND " +
            "(:minPrice IS NULL OR u.discountedPrice >= :minPrice) AND " +
            "(:maxPrice IS NULL OR u.discountedPrice <= :maxPrice)")
    Page<UnclaimedCargo> search(String query, String category, BigDecimal minPrice, BigDecimal maxPrice,
            Pageable pageable);

    @Query("SELECT u FROM UnclaimedCargo u WHERE u.status = 'AVAILABLE' ORDER BY u.createdAt DESC LIMIT 10")
    List<UnclaimedCargo> findFeatured();
}
