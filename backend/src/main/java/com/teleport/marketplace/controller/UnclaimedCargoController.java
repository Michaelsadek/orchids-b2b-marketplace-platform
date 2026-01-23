package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.UnclaimedCargo;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.UnclaimedCargoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/marketplace/cargo")
@Tag(name = "Unclaimed Cargo Marketplace", description = "Endpoints for buying/selling unclaimed cargo")
public class UnclaimedCargoController {

    @Autowired
    private UnclaimedCargoService cargoService;

    @Operation(summary = "Search unclaimed cargo listings")
    @GetMapping("/search")
    public ResponseEntity<Page<UnclaimedCargo>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<UnclaimedCargo> results = cargoService.search(query, category, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Get featured listings")
    @GetMapping("/featured")
    public ResponseEntity<List<UnclaimedCargo>> getFeatured() {
        return ResponseEntity.ok(cargoService.getFeaturedListings());
    }

    @Operation(summary = "Get listing details")
    @GetMapping("/{id}")
    public ResponseEntity<UnclaimedCargo> getListing(@PathVariable Long id) {
        return ResponseEntity.ok(cargoService.getListing(id));
    }

    @Operation(summary = "Create a new listing")
    @PostMapping
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ResponseEntity<UnclaimedCargo> createListing(
            @Valid @RequestBody UnclaimedCargo listing,
            @CurrentUser UserDetailsImpl currentUser) {

        // Ensure user has a company
        // Long companyId = currentUser.getCompanyId(); // assuming this exists or fetch
        // from repo
        // For now, prompt failure if no company

        Long companyId = 1L; // TODO: Fetch real company ID

        UnclaimedCargo created = cargoService.createListing(companyId, currentUser.getId(), listing);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "Submit inquiry for listing")
    @PostMapping("/{id}/inquire")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> submitInquiry(
            @PathVariable Long id,
            @RequestBody InquiryRequest request,
            @CurrentUser UserDetailsImpl currentUser) {

        cargoService.submitInquiry(id, currentUser.getId(), request.getMessage());
        return ResponseEntity.ok().build();
    }

    @Data
    public static class InquiryRequest {
        private String message;
    }
}
