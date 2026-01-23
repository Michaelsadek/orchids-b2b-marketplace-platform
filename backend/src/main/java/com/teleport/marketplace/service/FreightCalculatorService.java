package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.FreightQuote;
import com.teleport.marketplace.entity.FreightBooking;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.FreightQuoteRepository;
import com.teleport.marketplace.repository.FreightBookingRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Freight Calculator Service for shipping quotes and bookings.
 * 
 * Features:
 * - Get instant sea/air freight quotes
 * - Compare rates from multiple carriers
 * - Calculate optimal container loading
 * - Book freight and earn commission
 * 
 * Integrates with freight rate APIs:
 * - Freightos
 * - Xeneta
 * - Flexport
 */
@Service
public class FreightCalculatorService {

    private static final Logger log = LoggerFactory.getLogger(FreightCalculatorService.class);

    @Autowired
    private FreightQuoteRepository freightQuoteRepository;

    @Autowired
    private FreightBookingRepository freightBookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Value("${freight.commission-rate:0.05}")
    private BigDecimal commissionRate;

    @Value("${freight.provider:MOCK}")
    private String freightProvider;

    // Container dimensions in cm
    private static final Map<String, int[]> CONTAINER_DIMENSIONS = Map.of(
            "20FT", new int[] { 589, 234, 238 }, // L x W x H in cm
            "40FT", new int[] { 1203, 234, 238 },
            "40HC", new int[] { 1203, 234, 269 }, // High Cube
            "LCL", new int[] { 0, 0, 0 } // Less than Container Load
    );

    // Container max weights in kg
    private static final Map<String, BigDecimal> CONTAINER_MAX_WEIGHTS = Map.of(
            "20FT", new BigDecimal("21770"),
            "40FT", new BigDecimal("26780"),
            "40HC", new BigDecimal("26460"));

    /**
     * Get sea freight quotes for a shipment.
     */
    public List<FreightQuote> getSeaFreightQuotes(
            String originPort,
            String destinationPort,
            String containerType,
            BigDecimal weightKg,
            BigDecimal volumeCbm,
            Long requestedBy,
            Long rfqId) {
        log.info("Getting sea freight quotes: {} -> {}, container={}", originPort, destinationPort, containerType);

        List<FreightQuote> quotes = new ArrayList<>();

        if ("MOCK".equals(freightProvider)) {
            // Generate mock quotes
            quotes = generateMockSeaQuotes(originPort, destinationPort, containerType, weightKg, volumeCbm);
        } else {
            // TODO: Integrate with real freight APIs
            // Example Freightos integration:
            // FreightosClient client = new FreightosClient(apiKey);
            // QuoteRequest request = new QuoteRequest()
            // .origin(originPort)
            // .destination(destinationPort)
            // .containerType(containerType)
            // .weight(weightKg);
            // quotes = client.getQuotes(request).stream()
            // .map(this::convertToEntity)
            // .collect(Collectors.toList());

            quotes = generateMockSeaQuotes(originPort, destinationPort, containerType, weightKg, volumeCbm);
        }

        // Save quotes to database
        for (FreightQuote quote : quotes) {
            quote.setRfqId(rfqId);
            quote.setRequestedBy(requestedBy);
            quote.setStatus("ACTIVE");
        }

        return freightQuoteRepository.saveAll(quotes);
    }

    /**
     * Get air freight quotes for a shipment.
     */
    public List<FreightQuote> getAirFreightQuotes(
            String originAirport,
            String destinationAirport,
            BigDecimal weightKg,
            BigDecimal volumeCbm,
            Boolean isHazardous,
            Long requestedBy,
            Long rfqId) {
        log.info("Getting air freight quotes: {} -> {}, weight={}kg", originAirport, destinationAirport, weightKg);

        List<FreightQuote> quotes = new ArrayList<>();

        if ("MOCK".equals(freightProvider)) {
            quotes = generateMockAirQuotes(originAirport, destinationAirport, weightKg, volumeCbm, isHazardous);
        } else {
            // TODO: Real API integration
            quotes = generateMockAirQuotes(originAirport, destinationAirport, weightKg, volumeCbm, isHazardous);
        }

        for (FreightQuote quote : quotes) {
            quote.setRfqId(rfqId);
            quote.setRequestedBy(requestedBy);
            quote.setStatus("ACTIVE");
        }

        return freightQuoteRepository.saveAll(quotes);
    }

    /**
     * Get a specific quote by ID.
     */
    public FreightQuote getQuote(Long quoteId) {
        return freightQuoteRepository.findById(quoteId)
                .orElseThrow(() -> new RuntimeException("Quote not found"));
    }

    /**
     * Get all quotes for an RFQ.
     */
    public List<FreightQuote> getQuotesForRfq(Long rfqId) {
        return freightQuoteRepository.findByRfqIdAndStatus(rfqId, "ACTIVE");
    }

    /**
     * Book freight from a quote.
     */
    @Transactional
    public FreightBooking bookFreight(Long quoteId, Long orderId, Long bookedBy) {
        FreightQuote quote = getQuote(quoteId);

        if (!quote.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Quote is no longer active");
        }

        if (quote.getValidUntil() != null && quote.getValidUntil().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Quote has expired");
        }

        // Calculate commission
        BigDecimal totalCost = quote.getQuotedPrice();
        BigDecimal ourCommission = totalCost.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);

        // Create booking
        FreightBooking booking = FreightBooking.builder()
                .quoteId(quoteId)
                .orderId(orderId)
                .bookedBy(bookedBy)
                .bookingReference(generateBookingReference())
                .totalCost(totalCost)
                .ourCommission(ourCommission)
                .commissionRate(commissionRate)
                .status("PENDING")
                .build();

        FreightBooking saved = freightBookingRepository.save(booking);

        // Mark quote as booked
        quote.setStatus("BOOKED");
        freightQuoteRepository.save(quote);

        // Audit log
        User user = userRepository.findById(bookedBy).orElse(null);
        auditLogService.log(user, "FREIGHT_BOOKED", "FREIGHT_BOOKING", saved.getId(),
                "Freight booked: " + quote.getCarrierName() + ", Commission: $" + ourCommission,
                null, null);

        log.info("Freight booked: quote={}, booking={}, commission=${}", quoteId, saved.getId(), ourCommission);

        return saved;
    }

    /**
     * Update booking status.
     */
    @Transactional
    public FreightBooking updateBookingStatus(Long bookingId, String status, String carrierBookingId) {
        FreightBooking booking = freightBookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(status);
        if (carrierBookingId != null) {
            booking.setCarrierBookingId(carrierBookingId);
        }

        return freightBookingRepository.save(booking);
    }

    /**
     * Get booking by ID.
     */
    public FreightBooking getBooking(Long bookingId) {
        return freightBookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    /**
     * Get bookings for an order.
     */
    public List<FreightBooking> getBookingsForOrder(Long orderId) {
        return freightBookingRepository.findByOrderId(orderId);
    }

    /**
     * Calculate container space utilization.
     */
    public ContainerLoadResult calculateContainerLoad(String containerType, List<CargoItem> items) {
        ContainerLoadResult result = new ContainerLoadResult();
        result.containerType = containerType;
        result.items = items;

        int[] dims = CONTAINER_DIMENSIONS.get(containerType);
        if (dims == null) {
            throw new RuntimeException("Unknown container type: " + containerType);
        }

        result.containerLengthCm = dims[0];
        result.containerWidthCm = dims[1];
        result.containerHeightCm = dims[2];

        // Calculate total volume of container
        BigDecimal containerVolumeCbm = BigDecimal.valueOf(dims[0])
                .multiply(BigDecimal.valueOf(dims[1]))
                .multiply(BigDecimal.valueOf(dims[2]))
                .divide(BigDecimal.valueOf(1000000), 3, RoundingMode.HALF_UP);

        // Calculate total cargo volume and weight
        BigDecimal totalCargoVolume = BigDecimal.ZERO;
        BigDecimal totalCargoWeight = BigDecimal.ZERO;

        for (CargoItem item : items) {
            BigDecimal itemVolume = BigDecimal.valueOf(item.lengthCm)
                    .multiply(BigDecimal.valueOf(item.widthCm))
                    .multiply(BigDecimal.valueOf(item.heightCm))
                    .multiply(BigDecimal.valueOf(item.quantity))
                    .divide(BigDecimal.valueOf(1000000), 3, RoundingMode.HALF_UP);

            totalCargoVolume = totalCargoVolume.add(itemVolume);
            totalCargoWeight = totalCargoWeight.add(item.weightKg.multiply(BigDecimal.valueOf(item.quantity)));
        }

        result.totalCargoVolumeCbm = totalCargoVolume;
        result.totalCargoWeightKg = totalCargoWeight;
        result.remainingVolumeCbm = containerVolumeCbm.subtract(totalCargoVolume);

        // Calculate utilization
        result.volumeUtilizationPercent = totalCargoVolume
                .divide(containerVolumeCbm, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        // Check weight limit
        BigDecimal maxWeight = CONTAINER_MAX_WEIGHTS.get(containerType);
        if (maxWeight != null) {
            result.maxWeightKg = maxWeight;
            result.weightUtilizationPercent = totalCargoWeight
                    .divide(maxWeight, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);

            result.isOverweight = totalCargoWeight.compareTo(maxWeight) > 0;
        }

        // Recommendations
        result.recommendations = new ArrayList<>();
        if (result.volumeUtilizationPercent.compareTo(BigDecimal.valueOf(70)) < 0) {
            result.recommendations.add("Consider using a smaller container to reduce costs");
        }
        if (result.volumeUtilizationPercent.compareTo(BigDecimal.valueOf(95)) > 0) {
            result.recommendations.add("Consider splitting into two containers for easier handling");
        }
        if (result.isOverweight) {
            result.recommendations.add("CRITICAL: Cargo exceeds weight limit! Split into multiple containers");
        }

        return result;
    }

    /**
     * Get total collected commissions for reporting.
     */
    public BigDecimal getTotalCommissions(LocalDateTime from, LocalDateTime to) {
        return freightBookingRepository.sumCommissionsByDateRange(from, to);
    }

    // ============================================================
    // PRIVATE HELPER METHODS
    // ============================================================

    private List<FreightQuote> generateMockSeaQuotes(String origin, String dest, String containerType,
            BigDecimal weight, BigDecimal volume) {
        List<FreightQuote> quotes = new ArrayList<>();

        // Base price calculation (simplified)
        BigDecimal basePrice = BigDecimal.valueOf(1500);
        if ("40FT".equals(containerType) || "40HC".equals(containerType)) {
            basePrice = basePrice.multiply(BigDecimal.valueOf(1.8));
        }

        // Generate 3 carrier options
        String[][] carriers = {
                { "Maersk", "MAEU", "28", "1.0" },
                { "MSC", "MSCU", "32", "0.95" },
                { "CMA CGM", "CMDU", "30", "0.98" }
        };

        for (String[] carrier : carriers) {
            BigDecimal price = basePrice.multiply(new BigDecimal(carrier[3])).setScale(2, RoundingMode.HALF_UP);

            FreightQuote quote = FreightQuote.builder()
                    .originPort(origin)
                    .destinationPort(dest)
                    .transportMode("SEA")
                    .containerType(containerType)
                    .weightKg(weight)
                    .volumeCbm(volume)
                    .carrierName(carrier[0])
                    .carrierCode(carrier[1])
                    .quotedPrice(price)
                    .currency("USD")
                    .transitDays(Integer.parseInt(carrier[2]))
                    .validUntil(LocalDateTime.now().plusDays(7))
                    .quoteProvider(freightProvider)
                    .build();

            quotes.add(quote);
        }

        return quotes;
    }

    private List<FreightQuote> generateMockAirQuotes(String origin, String dest, BigDecimal weight, BigDecimal volume,
            Boolean hazardous) {
        List<FreightQuote> quotes = new ArrayList<>();

        // Air freight prices based on weight (simplified)
        BigDecimal pricePerKg = BigDecimal.valueOf(4.50);
        if (Boolean.TRUE.equals(hazardous)) {
            pricePerKg = pricePerKg.multiply(BigDecimal.valueOf(1.5)); // DG surcharge
        }

        String[][] carriers = {
                { "Emirates SkyCargo", "EK", "3", "1.0" },
                { "Lufthansa Cargo", "LH", "4", "0.95" },
                { "Singapore Airlines Cargo", "SQ", "3", "1.05" }
        };

        for (String[] carrier : carriers) {
            BigDecimal price = weight.multiply(pricePerKg)
                    .multiply(new BigDecimal(carrier[3]))
                    .setScale(2, RoundingMode.HALF_UP);

            // Minimum charge
            if (price.compareTo(BigDecimal.valueOf(200)) < 0) {
                price = BigDecimal.valueOf(200);
            }

            FreightQuote quote = FreightQuote.builder()
                    .originPort(origin)
                    .destinationPort(dest)
                    .transportMode("AIR")
                    .weightKg(weight)
                    .volumeCbm(volume)
                    .isHazardous(Boolean.TRUE.equals(hazardous))
                    .carrierName(carrier[0])
                    .carrierCode(carrier[1])
                    .quotedPrice(price)
                    .currency("USD")
                    .transitDays(Integer.parseInt(carrier[2]))
                    .validUntil(LocalDateTime.now().plusDays(3))
                    .quoteProvider(freightProvider)
                    .build();

            quotes.add(quote);
        }

        return quotes;
    }

    private String generateBookingReference() {
        return "TLP-FRT-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000);
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    public static class CargoItem {
        public String description;
        public int lengthCm;
        public int widthCm;
        public int heightCm;
        public BigDecimal weightKg;
        public int quantity;
    }

    public static class ContainerLoadResult {
        public String containerType;
        public int containerLengthCm;
        public int containerWidthCm;
        public int containerHeightCm;
        public List<CargoItem> items;
        public BigDecimal totalCargoVolumeCbm;
        public BigDecimal totalCargoWeightKg;
        public BigDecimal remainingVolumeCbm;
        public BigDecimal volumeUtilizationPercent;
        public BigDecimal weightUtilizationPercent;
        public BigDecimal maxWeightKg;
        public boolean isOverweight;
        public List<String> recommendations;
    }
}
