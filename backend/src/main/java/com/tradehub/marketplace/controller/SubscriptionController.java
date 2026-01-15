package com.tradehub.marketplace.controller;

import com.tradehub.marketplace.dto.ApiResponse;
import com.tradehub.marketplace.dto.SubscriptionDTO;
import com.tradehub.marketplace.entity.Company;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.CompanyRepository;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

        private final SubscriptionService subscriptionService;
        private final CompanyRepository companyRepository;

        @GetMapping("/current")
        @PreAuthorize("hasRole('USER')")
        public ResponseEntity<ApiResponse<SubscriptionDTO.CompanySubscriptionResponse>> getCurrentSubscription(
                        @AuthenticationPrincipal UserDetailsImpl userDetails) {

                Company company = companyRepository.findByUserId(userDetails.getId())
                                .orElseThrow(() -> new RuntimeException("Company not found"));

                return subscriptionService.getCurrentSubscription(company)
                                .map(sub -> ResponseEntity.ok(ApiResponse.success("Subscription found",
                                                SubscriptionDTO.CompanySubscriptionResponse.builder()
                                                                .planName(sub.getPlan().getName())
                                                                .status(sub.getStatus().name())
                                                                .startDate(sub.getStartDate().toString())
                                                                .endDate(sub.getEndDate().toString())
                                                                .autoRenew(sub.isAutoRenew())
                                                                .build())))
                                .orElse(ResponseEntity.ok(ApiResponse.success("No active subscription", null)));
        }

        @PostMapping("/subscribe")
        @PreAuthorize("hasRole('USER')")
        public ResponseEntity<ApiResponse<SubscriptionDTO.CompanySubscriptionResponse>> subscribe(
                        @AuthenticationPrincipal UserDetailsImpl userDetails,
                        @RequestBody SubscriptionDTO.SubscribeRequest request) {

                Company company = companyRepository.findByUserId(userDetails.getId())
                                .orElseThrow(() -> new RuntimeException("Company not found"));

                var sub = subscriptionService.subscribe(company, request.getPlanName());

                return ResponseEntity.ok(ApiResponse.success("Subscribed successfully",
                                SubscriptionDTO.CompanySubscriptionResponse.builder()
                                                .planName(sub.getPlan().getName())
                                                .status(sub.getStatus().name())
                                                .startDate(sub.getStartDate().toString())
                                                .endDate(sub.getEndDate().toString())
                                                .autoRenew(sub.isAutoRenew())
                                                .build()));
        }
}
