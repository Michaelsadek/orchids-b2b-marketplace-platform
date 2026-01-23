package com.teleport.marketplace.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.teleport.marketplace.entity.RFQBid;
import com.teleport.marketplace.entity.EscrowTransaction;
import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.EscrowTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;

@SuppressWarnings({ "null" })
@Service
public class StripeEscrowService {
    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Autowired
    private EscrowTransactionRepository escrowRepository;

    @Autowired
    private AuditLogService auditLogService;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @Transactional
    public EscrowTransaction initiateEscrow(User buyer, User seller, RFQ rfq, RFQBid bid, BigDecimal amount)
            throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount.multiply(new BigDecimal(100)).longValue())
                .setCurrency("usd")
                .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.MANUAL)
                .putMetadata("rfq_id", rfq.getId().toString())
                .putMetadata("bid_id", bid.getId().toString())
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        EscrowTransaction transaction = EscrowTransaction.builder()
                .buyer(buyer)
                .seller(seller)
                .rfq(rfq)
                .rfqBid(bid)
                .amount(amount)
                .stripePaymentIntentId(intent.getId())
                .escrowStatus(EscrowTransaction.EscrowStatus.PENDING)
                .build();

        EscrowTransaction saved = escrowRepository.save(transaction);
        auditLogService.log(buyer, "ESCROW_INITIATED", "ESCROW_TRANSACTION", saved.getId(),
                "Escrow initiated with Stripe", null, null);
        return saved;
    }

    @Transactional
    public void captureFunds(Long transactionId) throws StripeException {
        EscrowTransaction transaction = escrowRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        PaymentIntent intent = PaymentIntent.retrieve(transaction.getStripePaymentIntentId());
        intent.capture();

        transaction.setEscrowStatus(EscrowTransaction.EscrowStatus.FUNDED);
        escrowRepository.save(transaction);
        auditLogService.log(null, "ESCROW_FUNDED", "ESCROW_TRANSACTION", transaction.getId(),
                "Funds captured and held in escrow", null, null);
    }

    @Transactional
    public void releaseFunds(Long transactionId) throws StripeException {
        EscrowTransaction transaction = escrowRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // In a real scenario, this would involve a transfer to the seller's connected
        // account
        // For simplicity, we mark it as released.

        transaction.setEscrowStatus(EscrowTransaction.EscrowStatus.RELEASED);
        transaction.setReleasedAt(java.time.LocalDateTime.now());
        escrowRepository.save(transaction);
        auditLogService.log(null, "ESCROW_RELEASED", "ESCROW_TRANSACTION", transaction.getId(),
                "Funds released to seller", null, null);
    }
}
