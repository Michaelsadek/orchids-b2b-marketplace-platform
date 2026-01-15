package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.RestrictedProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestrictedProductRepository extends JpaRepository<RestrictedProduct, Long> {
    
    List<RestrictedProduct> findByIsActiveTrue();
    
    List<RestrictedProduct> findByProductCategoryAndIsActiveTrue(String productCategory);
    
    @Query("SELECT rp FROM RestrictedProduct rp WHERE rp.isActive = true AND rp.hsCode = :hsCode")
    List<RestrictedProduct> findByHsCode(@Param("hsCode") String hsCode);
    
    @Query("SELECT rp FROM RestrictedProduct rp WHERE rp.isActive = true AND rp.hsCode LIKE :hsCodePrefix%")
    List<RestrictedProduct> findByHsCodePrefix(@Param("hsCodePrefix") String hsCodePrefix);
    
    List<RestrictedProduct> findByRestrictionTypeAndIsActiveTrue(RestrictedProduct.RestrictionType restrictionType);
    
    @Query("SELECT rp FROM RestrictedProduct rp JOIN rp.restrictedCountries c WHERE c = :country AND rp.isActive = true")
    List<RestrictedProduct> findByRestrictedCountry(@Param("country") String country);
    
    @Query("SELECT rp FROM RestrictedProduct rp WHERE LOWER(rp.name) LIKE LOWER(CONCAT('%', :query, '%')) AND rp.isActive = true")
    List<RestrictedProduct> searchByName(@Param("query") String query);
}
