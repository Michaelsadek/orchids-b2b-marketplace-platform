package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.FreightBooking;
import com.teleport.marketplace.entity.FreightQuote;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.FreightCalculatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/freight")
@Tag(name = "Freight Calculator", description = "Endpoints for shipping quotes and bookings")
public class FreightController {

    @Autowired
    private FreightCalculatorService freightService;

    @Operation(summary = "Get sea freight quotes")
    @GetMapping("/quotes/sea")
    @PreAuthorize("hasRole('COMPANY_ADMIN') or hasRole('USER')")
    public ResponseEntity<List<FreightQuote>> getSeaQuotes(
            @RequestParam String originPort,
            @RequestParam String destinationPort,
            @RequestParam String containerType,
            @RequestParam BigDecimal weightKg,
            @RequestParam(required = false) BigDecimal volumeCbm,
            @RequestParam(required = false) Long rfqId,
            @CurrentUser UserDetailsImpl currentUser) {

        List<FreightQuote> quotes = freightService.getSeaFreightQuotes(
                originPort, destinationPort, containerType,
                weightKg, volumeCbm, currentUser.getId(), rfqId);

        return ResponseEntity.ok(quotes);
    }

    @Operation(summary = "Get air freight quotes")
    @GetMapping("/quotes/air")
    @PreAuthorize("hasRole('COMPANY_ADMIN') or hasRole('USER')")
    public ResponseEntity<List<FreightQuote>> getAirQuotes(
            @RequestParam String originAirport,
            @RequestParam String destinationAirport,
            @RequestParam BigDecimal weightKg,
            @RequestParam(required = false) BigDecimal volumeCbm,
            @RequestParam(defaultValue = "false") Boolean isHazardous,
            @RequestParam(required = false) Long rfqId,
            @CurrentUser UserDetailsImpl currentUser) {

        List<FreightQuote> quotes = freightService.getAirFreightQuotes(
                originAirport, destinationAirport, weightKg,
                volumeCbm, isHazardous, currentUser.getId(), rfqId);

        return ResponseEntity.ok(quotes);
    }

    @Operation(summary = "Book a freight quote")
    @PostMapping("/bookings")
    @PreAuthorize("hasRole('COMPANY_ADMIN')")
    public ResponseEntity<FreightBooking> bookFreight(
            @RequestBody BookingRequest request,
            @CurrentUser UserDetailsImpl currentUser) {

        FreightBooking booking = freightService.bookFreight(
                request.getQuoteId(), request.getOrderId(), currentUser.getId());

        return ResponseEntity.ok(booking);
    }

    @Operation(summary = "Calculate container load optimization")
    @PostMapping("/calculator/load")
    public ResponseEntity<FreightCalculatorService.ContainerLoadResult> calculateLoad(
            @RequestBody LoadCalculationRequest request) {

        FreightCalculatorService.ContainerLoadResult result = freightService.calculateContainerLoad(
                request.getContainerType(), request.getItems());

        return ResponseEntity.ok(result);
    }

    @Data
    public static class BookingRequest {
        private Long quoteId;
        private Long orderId;
    }

    @Data
    public static class LoadCalculationRequest {
        private String containerType;
        private List<FreightCalculatorService.CargoItem> items;
    }
}
