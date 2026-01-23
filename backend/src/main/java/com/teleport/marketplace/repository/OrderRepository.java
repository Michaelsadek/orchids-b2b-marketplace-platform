package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.Order;
import com.teleport.marketplace.entity.Order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Order entity.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByBuyerId(Long buyerId);

    List<Order> findBySellerId(Long sellerId);

    Page<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);

    Page<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);

    List<Order> findByStatus(OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.buyer.id = :userId OR o.seller.id = :userId ORDER BY o.createdAt DESC")
    Page<Order> findByBuyerIdOrSellerId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.buyerCompany.id = :companyId OR o.sellerCompany.id = :companyId")
    List<Order> findByCompanyId(@Param("companyId") Long companyId);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.sellerCompany.id = :companyId AND o.status = 'COMPLETED'")
    long countCompletedOrdersBySellerCompany(@Param("companyId") Long companyId);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.buyerCompany.id = :companyId AND o.status = 'COMPLETED'")
    long countCompletedOrdersByBuyerCompany(@Param("companyId") Long companyId);

    boolean existsByRfqId(Long rfqId);

    Optional<Order> findByRfqId(Long rfqId);
}
