package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.TransactionFee;
import com.teleport.marketplace.entity.Order;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.repository.TransactionFeeRepository;
import com.teleport.marketplace.repository.OrderRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Transaction Fee Service for calculating and collecting platform fees.
 * 
 * Fees are calculated based on:
 * - Seller's subscription tier (lower tier = higher commission)
 * - Transaction amount
 * - Product category (future enhancement)
 */
@Service
public class TransactionFeeService {

    private static final Logger log = LoggerFactory.getLogger(TransactionFeeService.class);

    @Autowired
    private TransactionFeeRepository feeRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Calculate the platform fee for an order.
     */
    public BigDecimal calculateFee(Order order) {
        if (order == null || order.getTotalAmount() == null) {
            return BigDecimal.ZERO;
        }

        // Get seller's commission rate based on subscription
        Company seller = order.getSellerCompany();
        if (seller == null && order.getSeller() != null) {
            seller = companyRepository.findByUser(order.getSeller()).orElse(null);
        }

        BigDecimal commissionRate = seller != null
                ? subscriptionService.getTransactionCommissionRate(seller)
                : new BigDecimal("0.05");

        // Calculate fee
        BigDecimal fee = order.getTotalAmount()
                .multiply(commissionRate)
                .setScale(2, RoundingMode.HALF_UP);

        log.debug("Calculated fee for order {}: {} * {} = {}",
                order.getId(), order.getTotalAmount(), commissionRate, fee);

        return fee;
    }

    /**
     * Create a pending transaction fee record for an order.
     */
    @Transactional
    public TransactionFee createPendingFee(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Check if fee already exists
        Optional<TransactionFee> existing = feeRepository.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get();
        }

        BigDecimal feeAmount = calculateFee(order);
        BigDecimal feeRate = subscriptionService.getTransactionCommissionRate(order.getSellerCompany());

        TransactionFee fee = TransactionFee.builder()
                .orderId(orderId)
                .sellerCompanyId(order.getSeller().getId())
                .buyerCompanyId(order.getBuyer().getId())
                .transactionAmount(order.getTotalAmount())
                .feeRate(feeRate)
                .feeAmount(feeAmount)
                .currency("USD")
                .status("PENDING")
                .build();

        return feeRepository.save(fee);
    }

    /**
     * Collect fee when escrow is released.
     */
    @Transactional
    public TransactionFee collectFee(Long orderId, String stripeTransferId) {
        TransactionFee fee = feeRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Fee record not found for order: " + orderId));

        if ("COLLECTED".equals(fee.getStatus())) {
            log.warn("Fee already collected for order {}", orderId);
            return fee;
        }

        fee.setStatus("COLLECTED");
        fee.setCollectedAt(LocalDateTime.now());
        fee.setStripeTransferId(stripeTransferId);

        TransactionFee saved = feeRepository.save(fee);

        auditLogService.log(null, "FEE_COLLECTED", "TRANSACTION_FEE", fee.getId(),
                "Fee collected: $" + fee.getFeeAmount() + " from order " + orderId,
                null, null);

        log.info("Platform fee collected: order={}, amount=${}", orderId, fee.getFeeAmount());

        return saved;
    }

    /**
     * Waive a fee (admin action).
     */
    @Transactional
    public TransactionFee waiveFee(Long orderId, Long adminUserId, String reason) {
        TransactionFee fee = feeRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Fee record not found"));

        fee.setStatus("WAIVED");
        fee.setCollectedAt(LocalDateTime.now());

        TransactionFee saved = feeRepository.save(fee);

        auditLogService.log(null, "FEE_WAIVED", "TRANSACTION_FEE", fee.getId(),
                "Fee waived by admin: " + reason, null, null);

        log.info("Fee waived for order {}: {}", orderId, reason);

        return saved;
    }

    /**
     * Get fee for a specific order.
     */
    public Optional<TransactionFee> getFeeForOrder(Long orderId) {
        return feeRepository.findByOrderId(orderId);
    }

    /**
     * Get all fees for a seller company.
     */
    public List<TransactionFee> getFeesForSeller(Long sellerCompanyId) {
        return feeRepository.findBySellerCompanyId(sellerCompanyId);
    }

    /**
     * Get total collected fees in a date range (for reporting).
     */
    public BigDecimal getTotalCollectedFees(LocalDateTime from, LocalDateTime to) {
        return feeRepository.sumCollectedFees(from, to);
    }

    /**
     * Get total pending fees.
     */
    public BigDecimal getTotalPendingFees() {
        return feeRepository.sumPendingFees();
    }

    /**
     * Get fee statistics for dashboard.
     */
    public FeeStatistics getFeeStatistics(LocalDateTime from, LocalDateTime to) {
        FeeStatistics stats = new FeeStatistics();
        stats.totalCollected = feeRepository.sumCollectedFees(from, to);
        stats.totalPending = feeRepository.sumPendingFees();
        stats.totalWaived = feeRepository.sumWaivedFees(from, to);
        stats.transactionCount = feeRepository.countByStatusAndDateRange("COLLECTED", from, to);

        if (stats.totalCollected == null)
            stats.totalCollected = BigDecimal.ZERO;
        if (stats.totalPending == null)
            stats.totalPending = BigDecimal.ZERO;
        if (stats.totalWaived == null)
            stats.totalWaived = BigDecimal.ZERO;

        return stats;
    }

    public static class FeeStatistics {
        public BigDecimal totalCollected;
        public BigDecimal totalPending;
        public BigDecimal totalWaived;
        public long transactionCount;
    }
}
