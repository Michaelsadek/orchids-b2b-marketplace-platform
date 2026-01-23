package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.RFQ;
import com.teleport.marketplace.entity.RFQBid;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.RFQRepository;
import com.teleport.marketplace.repository.RFQBidRepository;
import com.teleport.marketplace.entity.VerificationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@SuppressWarnings({ "unused", "null" })
@Service
public class RFQService {
    @Autowired
    private RFQRepository rfqRepository;

    @Autowired
    private ComplianceService complianceService;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public RFQ createRFQ(User creator, RFQ rfq) {
        if (creator.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new RuntimeException("User must be verified to create RFQs");
        }
        complianceService.ensureCompliance(creator);

        rfq.setCreator(creator);
        rfq.setStatus(RFQ.RfqStatus.OPEN);
        RFQ saved = rfqRepository.save(rfq);

        auditLogService.log(creator, "RFQ_CREATED", "RFQ", saved.getId(), "User created a new RFQ", null, null);
        return saved;
    }

    public List<RFQ> getAllOpenRFQs() {
        return rfqRepository.findAllByStatus(RFQ.RfqStatus.OPEN);
    }

    @Autowired
    private com.teleport.marketplace.repository.RFQBidRepository bidRepository;

    public com.teleport.marketplace.dto.PageResponse<com.teleport.marketplace.dto.RFQDTO.RFQResponse> getAllRFQs(
            int page, int size, String sort, String direction) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size,
                direction.equalsIgnoreCase("desc") ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                sort);
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAll(pageable);
        return mapToPageResponse(rfqs);
    }

    public com.teleport.marketplace.dto.RFQDTO.RFQResponse getRFQById(Long id, User user) {
        RFQ rfq = getRFQById(id);
        // Ownership or participation check could be added here
        return mapToResponse(rfq);
    }

    public RFQ getRFQById(Long id) {
        return rfqRepository.findById(id).orElseThrow(() -> new RuntimeException("RFQ not found"));
    }

    public com.teleport.marketplace.dto.PageResponse<com.teleport.marketplace.dto.RFQDTO.RFQResponse> getOpenRFQs(
            int page, int size) {
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAllByStatus(RFQ.RfqStatus.OPEN,
                org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    public com.teleport.marketplace.dto.PageResponse<com.teleport.marketplace.dto.RFQDTO.RFQResponse> getRFQsByImporter(
            Long importerId, int page, int size) {
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAllByCreatorId(importerId,
                org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    public com.teleport.marketplace.dto.PageResponse<com.teleport.marketplace.dto.RFQDTO.RFQResponse> searchRFQs(
            String query, RFQ.RfqStatus status, String category,
            String location, int page, int size) {
        // Simplified search for now
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository
                .findAll(org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    @Transactional
    public com.teleport.marketplace.dto.RFQDTO.RFQResponse createRFQ(Long creatorId,
            com.teleport.marketplace.dto.RFQDTO.CreateRequest request) {
        User creator = new User();
        creator.setId(creatorId);

        RFQ rfq = RFQ.builder()
                .creator(creator)
                .title(request.getTitle())
                .description(request.getDescription())
                .productCategory(request.getProductCategory())
                .quantity(request.getQuantity())
                .unit(request.getUnit())
                .targetPrice(request.getTargetPrice())
                .destinationCountry(request.getDestinationCountry())
                .expiresAt(request.getClosingDate() != null ? request.getClosingDate().atStartOfDay() : null)
                .status(RFQ.RfqStatus.OPEN)
                .build();

        RFQ saved = rfqRepository.save(rfq);
        auditLogService.log(creator, "RFQ_CREATED", "RFQ", saved.getId(), "User created a new RFQ", null, null);
        return mapToResponse(saved);
    }

    @Transactional
    public com.teleport.marketplace.dto.RFQDTO.RFQResponse updateRFQ(Long id, User user,
            com.teleport.marketplace.dto.RFQDTO.UpdateRequest request) {
        RFQ rfq = getRFQById(id);
        if (!rfq.getCreator().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized");
        }

        if (request.getTitle() != null)
            rfq.setTitle(request.getTitle());
        if (request.getDescription() != null)
            rfq.setDescription(request.getDescription());
        if (request.getProductCategory() != null)
            rfq.setProductCategory(request.getProductCategory());
        if (request.getQuantity() != null)
            rfq.setQuantity(request.getQuantity());
        if (request.getDestinationCountry() != null)
            rfq.setDestinationCountry(request.getDestinationCountry());

        RFQ saved = rfqRepository.save(rfq);
        return mapToResponse(saved);
    }

    @Transactional
    public com.teleport.marketplace.dto.RFQDTO.RFQResponse updateRFQStatus(Long id, User user, RFQ.RfqStatus status) {
        RFQ rfq = getRFQById(id);
        rfq.setStatus(status);
        RFQ saved = rfqRepository.save(rfq);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteRFQ(Long id, User user) {
        RFQ rfq = getRFQById(id);
        if (!rfq.getCreator().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized");
        }
        rfqRepository.delete(rfq);
    }

    public List<com.teleport.marketplace.dto.RFQDTO.BidDTO> getBidsByRFQ(Long rfqId, User user) {
        List<RFQBid> bids = bidRepository.findByRfqId(rfqId);
        return bids.stream().map(this::mapToBidDTO).collect(java.util.stream.Collectors.toList());
    }

    public List<com.teleport.marketplace.dto.RFQDTO.BidDTO> getBidsByExporter(Long exporterId) {
        List<RFQBid> bids = bidRepository.findByExporterId(exporterId);
        return bids.stream().map(this::mapToBidDTO).collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public com.teleport.marketplace.dto.RFQDTO.BidDTO createBid(Long rfqId, User user,
            com.teleport.marketplace.dto.RFQDTO.CreateBidRequest request) {
        complianceService.ensureCompliance(user);
        RFQ rfq = getRFQById(rfqId);

        if (rfq.getStatus() != RFQ.RfqStatus.OPEN) {
            throw new RuntimeException("RFQ is not open for bidding");
        }

        // Anti-abuse: Check for duplicate bids
        if (bidRepository.existsByRfqIdAndExporterId(rfqId, user.getId())) {
            throw new RuntimeException("You have already submitted a bid for this RFQ.");
        }

        RFQBid bid = RFQBid.builder()
                .rfq(rfq)
                .exporter(user)
                .price(request.getPrice())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .deliveryTime(request.getDeliveryTime())
                .validUntil(request.getValidUntil())
                .notes(request.getNotes())
                .status(RFQBid.BidStatus.PENDING)
                .build();

        return mapToBidDTO(bidRepository.save(bid));
    }

    @Transactional
    public com.teleport.marketplace.dto.RFQDTO.BidDTO updateBidStatus(Long bidId, User user,
            RFQBid.BidStatus status) {
        RFQBid bid = bidRepository.findById(bidId).orElseThrow(() -> new RuntimeException("Bid not found"));

        // Only the RFQ creator can accept/reject bids
        if (!bid.getRfq().getCreator().getId().equals(user.getId())) {
            throw new RuntimeException("Only the RFQ owner can update bid status");
        }

        bid.setStatus(status);

        // If accepted, we might want to close the RFQ or move it to UNDER_EVALUATION
        if (status == RFQBid.BidStatus.ACCEPTED) {
            // Option: Close RFQ automatically? Or wait for all awards?
            // rfq.setStatus(RFQ.RfqStatus.AWARDED);
        }

        return mapToBidDTO(bidRepository.save(bid));
    }

    // Mappers
    private com.teleport.marketplace.dto.RFQDTO.RFQResponse mapToResponse(RFQ rfq) {
        return com.teleport.marketplace.dto.RFQDTO.RFQResponse.builder()
                .id(rfq.getId())
                .title(rfq.getTitle())
                .description(rfq.getDescription())
                .productCategory(rfq.getProductCategory())
                .quantity(rfq.getQuantity())
                .unit(rfq.getUnit())
                .targetPrice(rfq.getTargetPrice())
                .destinationCountry(rfq.getDestinationCountry())
                .status(rfq.getStatus())
                .createdAt(rfq.getCreatedAt())
                .closingDate(rfq.getExpiresAt() != null ? rfq.getExpiresAt().toLocalDate() : null)
                .importerId(rfq.getCreator().getId())
                .importerName(rfq.getCreator().getFullName())
                .build();
    }

    private com.teleport.marketplace.dto.PageResponse<com.teleport.marketplace.dto.RFQDTO.RFQResponse> mapToPageResponse(
            org.springframework.data.domain.Page<RFQ> page) {
        return com.teleport.marketplace.dto.PageResponse.<com.teleport.marketplace.dto.RFQDTO.RFQResponse>builder()
                .content(page.getContent().stream().map(this::mapToResponse)
                        .collect(java.util.stream.Collectors.toList()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private com.teleport.marketplace.dto.RFQDTO.BidDTO mapToBidDTO(RFQBid bid) {
        return com.teleport.marketplace.dto.RFQDTO.BidDTO.builder()
                .id(bid.getId())
                .rfqId(bid.getRfq().getId())
                .exporterId(bid.getExporter().getId())
                .exporterName(bid.getExporter().getFullName())
                .companyName(bid.getExporterCompany() != null ? bid.getExporterCompany().getName() : null)
                .price(bid.getPrice())
                .currency(bid.getCurrency())
                .deliveryTime(bid.getDeliveryTime())
                .validUntil(bid.getValidUntil())
                .notes(bid.getNotes())
                .status(bid.getStatus())
                .createdAt(bid.getCreatedAt())
                .build();
    }
}
