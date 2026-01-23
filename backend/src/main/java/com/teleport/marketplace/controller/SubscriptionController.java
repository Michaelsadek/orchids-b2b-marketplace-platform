package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.SubscriptionDTO;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.SubscriptionPlan;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscription System", description = "Endpoints for plans, billing, and usage limits")
public class SubscriptionController {

        private final SubscriptionService subscriptionService;
        private final CompanyRepository companyRepository;

        @Operation(summary = "Get available subscription plans")
        @GetMapping("/plans")
        public ResponseEntity<List<SubscriptionPlan>> getPlans() {
                // Since SubscriptionPlan is an entity, we can return it directly or map to DTO
                // The service returns the entity list based on previous view_file
                return ResponseEntity.ok(subscriptionService.getAvailablePlans());
        }

        @Operation(summary = "Get current subscription")
        @GetMapping("/current")
        @PreAuthorize("hasRole('COMPANY_ADMIN') or hasRole('USER')")
        public ResponseEntity<ApiResponse<SubscriptionDTO.CompanySubscriptionResponse>> getCurrentSubscription(
                        @CurrentUser UserDetailsImpl userDetails) {

                Long companyId = userDetails.getCompanyId();
                if (companyId == null) {
                        return ResponseEntity.badRequest().body(ApiResponse.error("User does not belong to a company"));
                }

                Company company = companyRepository.findById(companyId)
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

        @Operation(summary = "Subscribe to a plan")
        @PostMapping("/subscribe")
        @PreAuthorize("hasRole('COMPANY_ADMIN')")
        public ResponseEntity<ApiResponse<SubscriptionDTO.CompanySubscriptionResponse>> subscribe(
                        @CurrentUser UserDetailsImpl userDetails,
                        @RequestBody SubscriptionDTO.SubscribeRequest request) {

                Long companyId = userDetails.getCompanyId();
                if (companyId == null) {
                        return ResponseEntity.badRequest().body(ApiResponse.error("User does not belong to a company"));
                }

                Company company = companyRepository.findById(companyId)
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
