package com.teleport.marketplace.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;

import com.stripe.net.Webhook;
import com.teleport.marketplace.config.StripeConfig;
import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.EscrowDTO;
import com.teleport.marketplace.entity.EscrowPayment;
import com.teleport.marketplace.entity.PaymentMilestone;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.EscrowPaymentRepository;
import com.teleport.marketplace.repository.PaymentMilestoneRepository;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.RateLimit;
import com.teleport.marketplace.service.StripeConnectService;
import com.teleport.marketplace.service.StripeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// @RestController
// @RequestMapping("/api/stripe")
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class StripeController {

    private final StripeService stripeService;
    private final StripeConnectService stripeConnectService;
    private final StripeConfig stripeConfig;
    private final EscrowPaymentRepository escrowPaymentRepository;
    private final PaymentMilestoneRepository milestoneRepository;

    @PostMapping("/escrow/{escrowId}/payment-intent")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessEscrowPayment(authentication, #escrowId)")
    @RateLimit(limit = 5, windowSeconds = 60)
    public ResponseEntity<Map<String, String>> createPaymentIntent(
            @PathVariable Long escrowId,
            @CurrentUser User user) throws StripeException {

        EscrowPayment escrow = escrowPaymentRepository.findById(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", escrowId));

        if (!escrow.getPayer().getId().equals(user.getId())) {
            throw new BadRequestException("Only the payer can initiate payment");
        }

        if (escrow.getStatus() != EscrowPayment.EscrowStatus.PENDING) {
            throw new BadRequestException("Payment can only be initiated for pending escrows");
        }

        Map<String, String> result = stripeService.createPaymentIntent(escrow);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/milestone/{milestoneId}/release")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessPaymentMilestone(authentication, #milestoneId)")
    @RateLimit(limit = 10, windowSeconds = 60)
    public ResponseEntity<ApiResponse<Void>> releaseMilestonePayment(
            @PathVariable Long milestoneId,
            @CurrentUser User user) throws StripeException {

        PaymentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentMilestone", "id", milestoneId));

        EscrowPayment escrow = milestone.getEscrowPayment();

        if (!escrow.getPayer().getId().equals(user.getId())) {
            throw new BadRequestException("Only the buyer can release milestone payments");
        }

        if (milestone.getStatus() != PaymentMilestone.MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Milestone must be completed before releasing payment");
        }

        milestone.setReleasedBy(user);
        stripeService.releaseMilestonePayment(milestone);

        return ResponseEntity.ok(ApiResponse.success("Milestone payment released successfully", null));
    }

    @PostMapping("/escrow/{escrowId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> processRefund(
            @PathVariable Long escrowId,
            @RequestBody EscrowDTO.RefundRequest request,
            @CurrentUser User admin) throws StripeException {

        EscrowPayment escrow = escrowPaymentRepository.findById(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", escrowId));

        stripeService.processFullRefund(escrow, request.getReason(), admin);

        return ResponseEntity.ok(ApiResponse.success("Refund processed successfully", null));
    }

    @PostMapping("/connect/onboard")
    @PreAuthorize("isAuthenticated()")
    @RateLimit(limit = 3, windowSeconds = 300)
    public ResponseEntity<Map<String, String>> startOnboarding(@CurrentUser User user) throws StripeException {
        if (user.getCompany() == null) {
            throw new BadRequestException("User must be associated with a company to start onboarding");
        }

        Map<String, String> result = stripeConnectService.createConnectedAccount(user.getCompany().getId());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/connect/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getOnboardingStatus(@CurrentUser User user) throws StripeException {
        if (user.getCompany() == null) {
            throw new BadRequestException("User must be associated with a company");
        }

        Map<String, Object> result = stripeConnectService.getAccountStatus(user.getCompany().getId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/connect/refresh-link")
    @PreAuthorize("isAuthenticated()")
    @RateLimit(limit = 5, windowSeconds = 60)
    public ResponseEntity<Map<String, String>> refreshOnboardingLink(@CurrentUser User user) throws StripeException {
        if (user.getCompany() == null) {
            throw new BadRequestException("User must be associated with a company");
        }

        Map<String, String> result = stripeConnectService.createConnectedAccount(user.getCompany().getId());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/connect/dashboard")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> getDashboardLink(@CurrentUser User user) throws StripeException {
        if (user.getCompany() == null) {
            throw new BadRequestException("User must be associated with a company");
        }

        Map<String, String> result = stripeConnectService.createDashboardLink(user.getCompany().getId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            log.error("Webhook signature verification failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid signature");
        }

        log.info("Received Stripe webhook event: {} ({})", event.getType(), event.getId());

        try {
            switch (event.getType()) {
                case "payment_intent.succeeded" -> handlePaymentIntentSucceeded(event);
                case "payment_intent.payment_failed" -> handlePaymentIntentFailed(event);
                case "account.updated" -> handleAccountUpdated(event);
                case "charge.refunded" -> handleChargeRefunded(event);
                case "transfer.created" -> handleTransferCreated(event);
                case "transfer.failed" -> handleTransferFailed(event);
                default -> log.debug("Unhandled webhook event type: {}", event.getType());
            }
        } catch (Exception e) {
            log.error("Error processing webhook {}: {}", event.getType(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Webhook processing error");
        }

        return ResponseEntity.ok("Received");
    }

    private void handlePaymentIntentSucceeded(Event event) throws StripeException {
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        if (dataObjectDeserializer.getObject().isPresent()) {
            PaymentIntent paymentIntent = (PaymentIntent) dataObjectDeserializer.getObject().get();
            stripeService.handlePaymentSucceeded(paymentIntent.getId());
        }
    }

    private void handlePaymentIntentFailed(Event event) {
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        if (dataObjectDeserializer.getObject().isPresent()) {
            PaymentIntent paymentIntent = (PaymentIntent) dataObjectDeserializer.getObject().get();
            String failureMessage = paymentIntent.getLastPaymentError() != null
                    ? paymentIntent.getLastPaymentError().getMessage()
                    : "Payment failed";
            stripeService.handlePaymentFailed(paymentIntent.getId(), failureMessage);
        }
    }

    private void handleAccountUpdated(Event event) throws StripeException {
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        if (dataObjectDeserializer.getObject().isPresent()) {
            com.stripe.model.Account account = (com.stripe.model.Account) dataObjectDeserializer.getObject().get();
            stripeConnectService.handleAccountUpdated(account.getId());
        }
    }

    private void handleChargeRefunded(Event event) {
        log.info("Charge refunded event received: {}", event.getId());
    }

    private void handleTransferCreated(Event event) {
        log.info("Transfer created event received: {}", event.getId());
    }

    private void handleTransferFailed(Event event) {
        log.warn("Transfer failed event received: {}", event.getId());
    }
}
