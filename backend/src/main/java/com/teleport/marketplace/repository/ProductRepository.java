package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.Product;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

       @Cacheable(value = "products", key = "#companyId")
       List<Product> findByCompanyId(Long companyId);

       Page<Product> findByCompanyId(Long companyId, Pageable pageable);

       @Cacheable(value = "products", key = "'promoted'")
       List<Product> findByIsPromotedTrueAndIsActiveTrue();

       Page<Product> findByIsActiveTrue(Pageable pageable);

       Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

       @Query("SELECT p FROM Product p JOIN p.category c WHERE p.isActive = true AND " +
                     "LOWER(c.name) = LOWER(:categoryName)")
       List<Product> findByCategoryNameAndIsActiveTrue(@Param("categoryName") String categoryName, Pageable pageable);

       @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
                     "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
                     "(:country IS NULL OR p.originCountry = :country) AND " +
                     "(:minPrice IS NULL OR p.priceMin >= :minPrice) AND " +
                     "(:maxPrice IS NULL OR p.priceMax <= :maxPrice)")
       Page<Product> searchProducts(
                     @Param("categoryId") Long categoryId,
                     @Param("country") String country,
                     @Param("minPrice") BigDecimal minPrice,
                     @Param("maxPrice") BigDecimal maxPrice,
                     Pageable pageable);

       @Query("SELECT p FROM Product p WHERE p.isActive = true AND " +
                     "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
       Page<Product> searchByQuery(@Param("query") String query, Pageable pageable);

       @Query("SELECT p FROM Product p JOIN p.company c WHERE p.isActive = true AND c.verificationStatus = 'APPROVED' "
                     +
                     "ORDER BY p.isPromoted DESC, p.createdAt DESC")
       Page<Product> findFeaturedProducts(Pageable pageable);

       long countByCompanyId(Long companyId);

       long countByIsActiveTrue();
}
