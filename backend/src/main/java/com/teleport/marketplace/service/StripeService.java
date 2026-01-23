package com.teleport.marketplace.service;

import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.param.*;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
@Slf4j
public class StripeService {
    
    private final EscrowPaymentRepository escrowPaymentRepository;
    private final PaymentMilestoneRepository milestoneRepository;
    private final CompanyRepository companyRepository;
    private final AuditLogService auditLogService;
    
    @Value("${stripe.platform.fee.percent:2.50}")
    private BigDecimal platformFeePercent;
    
    @Transactional
    public Map<String, String> createPaymentIntent(EscrowPayment escrow) throws StripeException {
        Company payeeCompany = escrow.getPayee().getCompany();
        if (payeeCompany == null || payeeCompany.getStripeAccountId() == null) {
            throw new BadRequestException("Seller has not completed Stripe Connect onboarding");
        }
        
        String transferGroup = "ESCROW_" + escrow.getId() + "_" + UUID.randomUUID().toString().substring(0, 8);
        long amountInCents = escrow.getTotalAmount().multiply(new BigDecimal("100")).longValue();
        
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
            .setAmount(amountInCents)
            .setCurrency(escrow.getCurrency().toLowerCase())
            .setTransferGroup(transferGroup)
            .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.AUTOMATIC)
            .putMetadata("escrow_id", escrow.getId().toString())
            .putMetadata("payer_id", escrow.getPayer().getId().toString())
            .putMetadata("payee_id", escrow.getPayee().getId().toString())
            .addPaymentMethodType("card")
            .build();
        
        PaymentIntent paymentIntent = PaymentIntent.create(params);
        
        escrow.setStripePaymentIntentId(paymentIntent.getId());
        escrow.setStripeTransferGroup(transferGroup);
        escrow.setStripeClientSecret(paymentIntent.getClientSecret());
        escrow.setStatus(EscrowPayment.EscrowStatus.PAYMENT_INITIATED);
        escrowPaymentRepository.save(escrow);
        
        log.info("Created PaymentIntent {} for escrow {}", paymentIntent.getId(), escrow.getId());
        
        Map<String, String> result = new HashMap<>();
        result.put("clientSecret", paymentIntent.getClientSecret());
        result.put("paymentIntentId", paymentIntent.getId());
        result.put("transferGroup", transferGroup);
        return result;
    }
    
    @Transactional
    public void handlePaymentSucceeded(String paymentIntentId) throws StripeException {
        EscrowPayment escrow = escrowPaymentRepository.findByStripePaymentIntentId(paymentIntentId)
            .orElseThrow(() -> new BadRequestException("Escrow not found for PaymentIntent: " + paymentIntentId));
        
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        
        escrow.setStripeChargeId(paymentIntent.getLatestCharge());
        escrow.setStatus(EscrowPayment.EscrowStatus.FUNDED);
        escrow.setFundedAt(LocalDateTime.now());
        escrowPaymentRepository.save(escrow);
        
        auditLogService.log("ESCROW_FUNDED", "EscrowPayment", escrow.getId(), 
            escrow.getPayer().getId(), "Payment successful for escrow " + escrow.getId());
        
        log.info("Escrow {} funded successfully with PaymentIntent {}", escrow.getId(), paymentIntentId);
    }
    
    @Transactional
    public void handlePaymentFailed(String paymentIntentId, String failureMessage) {
        escrowPaymentRepository.findByStripePaymentIntentId(paymentIntentId)
            .ifPresent(escrow -> {
                escrow.setStatus(EscrowPayment.EscrowStatus.CANCELLED);
                escrowPaymentRepository.save(escrow);
                
                auditLogService.log("ESCROW_PAYMENT_FAILED", "EscrowPayment", escrow.getId(),
                    escrow.getPayer().getId(), "Payment failed: " + failureMessage);
                
                log.warn("Payment failed for escrow {}: {}", escrow.getId(), failureMessage);
            });
    }
    
    @Transactional
    public Transfer releaseMilestonePayment(PaymentMilestone milestone) throws StripeException {
        EscrowPayment escrow = milestone.getEscrowPayment();
        Company payeeCompany = escrow.getPayee().getCompany();
        
        if (payeeCompany == null || payeeCompany.getStripeAccountId() == null) {
            throw new BadRequestException("Seller does not have a connected Stripe account");
        }
        
        if (escrow.getStripeChargeId() == null) {
            throw new BadRequestException("Escrow has not been funded yet");
        }
        
        BigDecimal milestoneAmount = milestone.getAmount();
        BigDecimal feeForMilestone = milestoneAmount.multiply(escrow.getPlatformFeePercent())
            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal transferAmount = milestoneAmount.subtract(feeForMilestone);
        long transferAmountCents = transferAmount.multiply(new BigDecimal("100")).longValue();
        
        TransferCreateParams params = TransferCreateParams.builder()
            .setAmount(transferAmountCents)
            .setCurrency(escrow.getCurrency().toLowerCase())
            .setDestination(payeeCompany.getStripeAccountId())
            .setTransferGroup(escrow.getStripeTransferGroup())
            .setSourceTransaction(escrow.getStripeChargeId())
            .putMetadata("escrow_id", escrow.getId().toString())
            .putMetadata("milestone_id", milestone.getId().toString())
            .putMetadata("milestone_type", milestone.getMilestoneType().name())
            .setDescription("Milestone release: " + milestone.getName() + " (Escrow #" + escrow.getId() + ")")
            .build();
        
        Transfer transfer = Transfer.create(params);

        milestone.setStripeTransferId(transfer.getId());
        // The Transfer object does not have a getStatus() method directly.
        // The status of a transfer is usually inferred from its events or associated objects.
        // For now, we'll just store the transfer ID as a placeholder for status.
        milestone.setStripeTransferStatus(transfer.getId());
        milestone.setStatus(PaymentMilestone.MilestoneStatus.RELEASED);
        milestone.setReleasedAt(LocalDateTime.now());
        milestoneRepository.save(milestone);
        
        escrow.setReleasedAmount(escrow.getReleasedAmount().add(milestone.getAmount()));
        escrow.setHeldAmount(escrow.getHeldAmount().subtract(milestone.getAmount()));
        
        if (escrow.getHeldAmount().compareTo(BigDecimal.ZERO) <= 0) {
            escrow.setStatus(EscrowPayment.EscrowStatus.FULLY_RELEASED);
        } else {
            escrow.setStatus(EscrowPayment.EscrowStatus.PARTIALLY_RELEASED);
        }
        escrowPaymentRepository.save(escrow);
        
        auditLogService.log("MILESTONE_RELEASED", "PaymentMilestone", milestone.getId(),
            milestone.getReleasedBy() != null ? milestone.getReleasedBy().getId() : null,
            "Released " + transferAmount + " " + escrow.getCurrency() + " to seller");
        
        log.info("Released milestone {} payment {} to connected account {}",
            milestone.getId(), transfer.getId(), payeeCompany.getStripeAccountId());
        
        return transfer;
    }
    
    @Transactional
    public Refund processFullRefund(EscrowPayment escrow, String reason, User admin) throws StripeException {
        if (escrow.getStripePaymentIntentId() == null) {
            throw new BadRequestException("No payment to refund");
        }
        
        if (escrow.getStatus() == EscrowPayment.EscrowStatus.FULLY_RELEASED) {
            throw new BadRequestException("Cannot refund - all funds have been released to seller");
        }
        
        long refundAmountCents = escrow.getHeldAmount().multiply(new BigDecimal("100")).longValue();
        
        RefundCreateParams params = RefundCreateParams.builder()
            .setPaymentIntent(escrow.getStripePaymentIntentId())
            .setAmount(refundAmountCents)
            .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER)
            .putMetadata("escrow_id", escrow.getId().toString())
            .putMetadata("refund_reason", reason)
            .build();
        
        Refund refund = Refund.create(params);
        
        escrow.setStripeRefundId(refund.getId());
        escrow.setRefundReason(reason);
        escrow.setStatus(EscrowPayment.EscrowStatus.REFUNDED);
        escrow.setHeldAmount(BigDecimal.ZERO);
        escrowPaymentRepository.save(escrow);
        
        auditLogService.log("ESCROW_REFUNDED", "EscrowPayment", escrow.getId(),
            admin.getId(), "Refunded " + refundAmountCents/100 + " " + escrow.getCurrency() + ": " + reason);
        
        log.info("Processed refund {} for escrow {}", refund.getId(), escrow.getId());
        
        return refund;
    }
    
    public PaymentIntent getPaymentIntent(String paymentIntentId) throws StripeException {
        return PaymentIntent.retrieve(paymentIntentId);
    }
    
    public Transfer getTransfer(String transferId) throws StripeException {
        return Transfer.retrieve(transferId);
    }
}
