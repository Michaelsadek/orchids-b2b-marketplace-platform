package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import com.teleport.marketplace.dto.FreightDTO;
import com.teleport.marketplace.dto.ShipmentDTO;
import com.teleport.marketplace.entity.Shipment;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.service.ShippingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping", description = "Shipping and freight management APIs")
public class ShippingController {

    private final ShippingService shippingService;

    @GetMapping("/shipments/{id}")
    @PreAuthorize("isAuthenticated() && @resourceAccessEvaluator.canAccessShipment(authentication, #id)")
    @Operation(summary = "Get shipment by ID")
    public ResponseEntity<ApiResponse<ShipmentDTO>> getShipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getShipmentById(id)));
    }

    @GetMapping("/shipments/importer")
    @PreAuthorize("hasRole('IMPORTER')")
    @Operation(summary = "Get shipments for current importer")
    public ResponseEntity<ApiResponse<List<ShipmentDTO>>> getShipmentsByImporter(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getShipmentsByImporter(user.getId())));
    }

    @GetMapping("/shipments/exporter")
    @PreAuthorize("hasRole('EXPORTER')")
    @Operation(summary = "Get shipments for current exporter")
    public ResponseEntity<ApiResponse<List<ShipmentDTO>>> getShipmentsByExporter(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getShipmentsByExporter(user.getId())));
    }

    @GetMapping("/shipments/company/{companyId}")
    @PreAuthorize("hasAnyRole('SHIPPING_COMPANY', 'ADMIN') && @resourceAccessEvaluator.canAccessCompanyData(authentication, #companyId)")
    @Operation(summary = "Get shipments by shipping company")
    public ResponseEntity<ApiResponse<List<ShipmentDTO>>> getShipmentsByCompany(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getShipmentsByCompany(companyId)));
    }

    @GetMapping("/track/{trackingNumber}")
    @Operation(summary = "Track shipment by tracking number")
    public ResponseEntity<ApiResponse<ShipmentDTO.TrackingResponse>> trackShipment(
            @PathVariable String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.trackShipment(trackingNumber)));
    }

    @PostMapping("/shipments")
    @Operation(summary = "Create a new shipment")
    public ResponseEntity<ApiResponse<ShipmentDTO>> createShipment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ShipmentDTO.CreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Shipment created successfully",
                shippingService.createShipment(user.getCompany().getId(), request)));
    }

    @PatchMapping("/shipments/{id}/status")
    @PreAuthorize("hasAnyRole('SHIPPING_COMPANY', 'ADMIN') && @resourceAccessEvaluator.canAccessShipment(authentication, #id)")
    @Operation(summary = "Update shipment status")
    public ResponseEntity<ApiResponse<ShipmentDTO>> updateShipmentStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ShipmentDTO.UpdateStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Shipment status updated",
                shippingService.updateShipmentStatus(id, user.getCompany().getId(), request)));
    }

    @GetMapping("/routes/company/{companyId}")
    @Operation(summary = "Get routes by company")
    public ResponseEntity<ApiResponse<List<FreightDTO.RouteDTO>>> getRoutesByCompany(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getRoutesByCompany(companyId)));
    }

    @GetMapping("/routes/search")
    @Operation(summary = "Search routes")
    public ResponseEntity<ApiResponse<List<FreightDTO.RouteDTO>>> searchRoutes(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) Shipment.ShippingMode mode) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.searchRoutes(origin, destination, mode)));
    }

    @PostMapping("/routes")
    @Operation(summary = "Create a new route")
    public ResponseEntity<ApiResponse<FreightDTO.RouteDTO>> createRoute(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody FreightDTO.CreateRouteRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Route created successfully",
                shippingService.createRoute(user.getCompany().getId(), request)));
    }

    @GetMapping("/pricing/company/{companyId}")
    @Operation(summary = "Get pricing by company")
    public ResponseEntity<ApiResponse<List<FreightDTO.PricingDTO>>> getPricingByCompany(
            @PathVariable Long companyId) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.getPricingByCompany(companyId)));
    }

    @PostMapping("/pricing")
    @Operation(summary = "Create pricing")
    public ResponseEntity<ApiResponse<FreightDTO.PricingDTO>> createPricing(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody FreightDTO.CreatePricingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Pricing created successfully",
                shippingService.createPricing(user.getCompany().getId(), request)));
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate freight quotes")
    public ResponseEntity<ApiResponse<List<FreightDTO.QuoteResponse>>> calculateFreight(
            @Valid @RequestBody FreightDTO.CalculateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(shippingService.calculateFreight(request)));
    }
}
