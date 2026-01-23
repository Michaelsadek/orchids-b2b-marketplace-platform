package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.FreightDTO;
import com.teleport.marketplace.dto.ShipmentDTO;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.exception.UnauthorizedException;
import com.teleport.marketplace.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final ShippingRouteRepository routeRepository;
    private final FreightPricingRepository pricingRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final RFQRepository rfqRepository;

    public ShippingService(ShipmentRepository shipmentRepository,
            ShippingRouteRepository routeRepository,
            FreightPricingRepository pricingRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            RFQRepository rfqRepository) {
        this.shipmentRepository = shipmentRepository;
        this.routeRepository = routeRepository;
        this.pricingRepository = pricingRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.rfqRepository = rfqRepository;
    }

    public List<ShipmentDTO> getShipmentsByImporter(Long importerId) {
        return shipmentRepository.findByImporterId(importerId).stream()
                .map(this::mapToShipmentDTO)
                .collect(Collectors.toList());
    }

    public List<ShipmentDTO> getShipmentsByExporter(Long exporterId) {
        return shipmentRepository.findByExporterId(exporterId).stream()
                .map(this::mapToShipmentDTO)
                .collect(Collectors.toList());
    }

    public List<ShipmentDTO> getShipmentsByCompany(Long companyId) {
        return shipmentRepository.findByShippingCompanyId(companyId).stream()
                .map(this::mapToShipmentDTO)
                .collect(Collectors.toList());
    }

    public ShipmentDTO getShipmentById(Long id) {
        Shipment shipment = shipmentRepository.findById(Objects.requireNonNull(id, "Shipment ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));
        return mapToShipmentDTO(shipment);
    }

    public ShipmentDTO.TrackingResponse trackShipment(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "trackingNumber", trackingNumber));

        return ShipmentDTO.TrackingResponse.builder()
                .shipmentId(shipment.getId())
                .trackingNumber(shipment.getTrackingNumber())
                .status(shipment.getStatus())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .estimatedDelivery(
                        shipment.getEstimatedDelivery() != null ? shipment.getEstimatedDelivery().toLocalDate() : null)
                .events(new ArrayList<>())
                .build();
    }

    @Transactional
    public ShipmentDTO createShipment(Long companyId, ShipmentDTO.CreateRequest request) {
        Company shippingCompany = companyRepository
                .findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        User importer = userRepository
                .findById(Objects.requireNonNull(request.getImporterId(), "Importer ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getImporterId()));

        User exporter = userRepository
                .findById(Objects.requireNonNull(request.getExporterId(), "Exporter ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getExporterId()));

        RFQ rfq = null;
        if (request.getRfqId() != null) {
            rfq = rfqRepository.findById(Objects.requireNonNull(request.getRfqId(), "RFQ ID cannot be null"))
                    .orElseThrow(() -> new ResourceNotFoundException("RFQ", "id", request.getRfqId()));
        }

        String trackingNumber = generateTrackingNumber();

        Shipment shipment = Shipment.builder()
                .rfq(rfq)
                .importer(importer)
                .exporter(exporter)
                .shippingCompany(shippingCompany)
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .shippingMode(request.getMode())
                .status(Shipment.ShipmentStatus.PENDING)
                .estimatedDelivery(
                        request.getEstimatedDelivery() != null ? request.getEstimatedDelivery().atStartOfDay() : null)
                .trackingNumber(trackingNumber)
                .build();

        shipment = shipmentRepository.save(shipment);
        return mapToShipmentDTO(Objects.requireNonNull(shipment, "Saved shipment cannot be null"));
    }

    @Transactional
    public ShipmentDTO updateShipmentStatus(Long id, Long companyId, ShipmentDTO.UpdateStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(Objects.requireNonNull(id, "Shipment ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", id));

        if (!shipment.getShippingCompany().getId().equals(companyId)) {
            throw new UnauthorizedException("You are not authorized to update this shipment");
        }

        shipment.setStatus(request.getStatus());
        if (request.getTrackingNumber() != null)
            shipment.setTrackingNumber(request.getTrackingNumber());
        if (request.getEstimatedDelivery() != null)
            shipment.setEstimatedDelivery(request.getEstimatedDelivery().atStartOfDay());

        shipment = shipmentRepository.save(shipment);
        return mapToShipmentDTO(shipment);
    }

    public List<FreightDTO.RouteDTO> getRoutesByCompany(Long companyId) {
        return routeRepository.findByCompanyIdAndIsActiveTrue(companyId).stream()
                .map(this::mapToRouteDTO)
                .collect(Collectors.toList());
    }

    public List<FreightDTO.RouteDTO> searchRoutes(String origin, String destination, Shipment.ShippingMode mode) {
        List<ShippingRoute> routes;
        if (mode != null) {
            routes = routeRepository.findByOriginAndDestinationAndMode(origin, destination, mode);
        } else {
            routes = routeRepository.findByOriginAndDestination(origin, destination);
        }
        return routes.stream().map(this::mapToRouteDTO).collect(Collectors.toList());
    }

    @Transactional
    public FreightDTO.RouteDTO createRoute(Long companyId, FreightDTO.CreateRouteRequest request) {
        Company company = companyRepository.findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        ShippingRoute route = ShippingRoute.builder()
                .company(company)
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .mode(request.getMode())
                .estimatedDays(request.getEstimatedDays())
                .isActive(true)
                .build();

        route = routeRepository.save(route);
        return mapToRouteDTO(Objects.requireNonNull(route, "Saved route cannot be null"));
    }

    public List<FreightDTO.PricingDTO> getPricingByCompany(Long companyId) {
        return pricingRepository.findByCompanyId(companyId).stream()
                .map(this::mapToPricingDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public FreightDTO.PricingDTO createPricing(Long companyId, FreightDTO.CreatePricingRequest request) {
        Company company = companyRepository.findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        ShippingRoute route = null;
        if (request.getRouteId() != null) {
            route = routeRepository.findById(Objects.requireNonNull(request.getRouteId(), "Route ID cannot be null"))
                    .orElseThrow(() -> new ResourceNotFoundException("Route", "id", request.getRouteId()));
        }

        FreightPricing pricing = FreightPricing.builder()
                .company(company)
                .route(route)
                .mode(request.getMode())
                .basePrice(request.getBasePrice())
                .pricePerKg(request.getPricePerKg())
                .pricePerCbm(request.getPricePerCbm())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .build();

        pricing = pricingRepository.save(pricing);
        return mapToPricingDTO(Objects.requireNonNull(pricing, "Saved pricing cannot be null"));
    }

    public List<FreightDTO.QuoteResponse> calculateFreight(FreightDTO.CalculateRequest request) {
        List<ShippingRoute> routes = routeRepository.findByOriginAndDestinationAndMode(
                request.getOrigin(), request.getDestination(), request.getMode());

        List<FreightDTO.QuoteResponse> quotes = new ArrayList<>();

        for (ShippingRoute route : routes) {
            pricingRepository.findByRouteId(route.getId()).ifPresent(pricing -> {
                BigDecimal totalPrice = pricing.getBasePrice();

                if (request.getWeight() != null && pricing.getPricePerKg() != null) {
                    totalPrice = totalPrice.add(request.getWeight().multiply(pricing.getPricePerKg()));
                }

                if (request.getVolume() != null && pricing.getPricePerCbm() != null) {
                    totalPrice = totalPrice.add(request.getVolume().multiply(pricing.getPricePerCbm()));
                }

                quotes.add(FreightDTO.QuoteResponse.builder()
                        .origin(request.getOrigin())
                        .destination(request.getDestination())
                        .mode(request.getMode())
                        .weight(request.getWeight())
                        .volume(request.getVolume())
                        .estimatedPrice(totalPrice)
                        .currency(pricing.getCurrency())
                        .estimatedDays(route.getEstimatedDays())
                        .companyId(route.getCompany().getId())
                        .companyName(route.getCompany().getLegalName())
                        .build());
            });
        }

        return quotes;
    }

    private String generateTrackingNumber() {
        return "TH" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }

    private ShipmentDTO mapToShipmentDTO(Shipment shipment) {
        return ShipmentDTO.builder()
                .id(shipment.getId())
                .rfqId(shipment.getRfq() != null ? shipment.getRfq().getId() : null)
                .importerId(shipment.getImporter().getId())
                .importerName(shipment.getImporter().getName())
                .exporterId(shipment.getExporter().getId())
                .exporterName(shipment.getExporter().getName())
                .shippingCompanyId(shipment.getShippingCompany().getId())
                .shippingCompanyName(shipment.getShippingCompany().getLegalName())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .mode(shipment.getShippingMode())
                .status(shipment.getStatus())
                .estimatedDelivery(
                        shipment.getEstimatedDelivery() != null ? shipment.getEstimatedDelivery().toLocalDate() : null)
                .trackingNumber(shipment.getTrackingNumber())
                .documents(
                        Optional.ofNullable(shipment.getDocuments())
                                .orElse(Collections.emptyList())
                                .stream()
                                .filter(Objects::nonNull)
                                .map(Document::getFilePath)
                                .filter(Objects::nonNull)
                                .map(String::trim)
                                .filter(path -> !path.isBlank())
                                .distinct()
                                .sorted()
                                .collect(Collectors.toList()))
                .createdAt(shipment.getCreatedAt())
                .build();
    }

    private FreightDTO.RouteDTO mapToRouteDTO(ShippingRoute route) {
        return FreightDTO.RouteDTO.builder()
                .id(route.getId())
                .companyId(route.getCompany().getId())
                .companyName(route.getCompany().getLegalName())
                .origin(route.getOrigin())
                .destination(route.getDestination())
                .mode(route.getMode())
                .estimatedDays(route.getEstimatedDays())
                .isActive(route.isActive())
                .createdAt(route.getCreatedAt())
                .build();
    }

    private FreightDTO.PricingDTO mapToPricingDTO(FreightPricing pricing) {
        return FreightDTO.PricingDTO.builder()
                .id(pricing.getId())
                .companyId(pricing.getCompany().getId())
                .routeId(pricing.getRoute() != null ? pricing.getRoute().getId() : null)
                .mode(pricing.getMode())
                .basePrice(pricing.getBasePrice())
                .pricePerKg(pricing.getPricePerKg())
                .pricePerCbm(pricing.getPricePerCbm())
                .currency(pricing.getCurrency())
                .validFrom(pricing.getValidFrom())
                .validTo(pricing.getValidTo())
                .build();
    }
}
