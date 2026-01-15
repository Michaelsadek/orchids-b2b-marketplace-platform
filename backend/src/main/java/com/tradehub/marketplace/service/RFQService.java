package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.RFQ;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.repository.RFQRepository;
import com.tradehub.marketplace.entity.VerificationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    private com.tradehub.marketplace.repository.BidRepository bidRepository;

    public com.tradehub.marketplace.dto.PageResponse<com.tradehub.marketplace.dto.RFQDTO.RFQResponse> getAllRFQs(
            int page, int size, String sort, String direction) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size,
                direction.equalsIgnoreCase("desc") ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                sort);
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAll(pageable);
        return mapToPageResponse(rfqs);
    }

    public com.tradehub.marketplace.dto.RFQDTO.RFQResponse getRFQById(Long id, User user) {
        // In real app, check permissions based on user
        return mapToResponse(getRFQById(id));
    }

    public RFQ getRFQById(Long id) {
        return rfqRepository.findById(id).orElseThrow(() -> new RuntimeException("RFQ not found"));
    }

    public com.tradehub.marketplace.dto.PageResponse<com.tradehub.marketplace.dto.RFQDTO.RFQResponse> getOpenRFQs(
            int page, int size) {
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAllByStatus(RFQ.RfqStatus.OPEN,
                org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    public com.tradehub.marketplace.dto.PageResponse<com.tradehub.marketplace.dto.RFQDTO.RFQResponse> getRFQsByImporter(
            Long importerId, int page, int size) {
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository.findAllByCreatorId(importerId,
                org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    public com.tradehub.marketplace.dto.PageResponse<com.tradehub.marketplace.dto.RFQDTO.RFQResponse> searchRFQs(
            String query, RFQ.RfqStatus status, String category,
            String location, int page, int size) {
        // Simplified search
        org.springframework.data.domain.Page<RFQ> rfqs = rfqRepository
                .findAll(org.springframework.data.domain.PageRequest.of(page, size));
        return mapToPageResponse(rfqs);
    }

    @Transactional
    public com.tradehub.marketplace.dto.RFQDTO.RFQResponse createRFQ(Long creatorId,
            com.tradehub.marketplace.dto.RFQDTO.CreateRequest request) {
        User creator = new User();
        creator.setId(creatorId); // Stub, assuming id is enough for setting FK or handled by persistence context
                                  // if attached. Ideally fetch.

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
    public com.tradehub.marketplace.dto.RFQDTO.RFQResponse updateRFQ(Long id, User user,
            com.tradehub.marketplace.dto.RFQDTO.UpdateRequest request) {
        RFQ rfq = getRFQById(id);
        if (!rfq.getCreator().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized");
        }
        rfq.setTitle(request.getTitle());
        rfq.setDescription(request.getDescription());
        // Update other fields
        RFQ saved = rfqRepository.save(rfq);
        return mapToResponse(saved);
    }

    @Transactional
    public com.tradehub.marketplace.dto.RFQDTO.RFQResponse updateRFQStatus(Long id, User user, RFQ.RfqStatus status) {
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

    public List<com.tradehub.marketplace.dto.RFQDTO.BidDTO> getBidsByRFQ(Long rfqId, User user) {
        List<com.tradehub.marketplace.entity.Bid> bids = bidRepository.findByRfqId(rfqId);
        return bids.stream().map(this::mapToBidDTO).collect(java.util.stream.Collectors.toList());
    }

    public List<com.tradehub.marketplace.dto.RFQDTO.BidDTO> getBidsByExporter(Long exporterId) {
        List<com.tradehub.marketplace.entity.Bid> bids = bidRepository.findByBidderId(exporterId);
        return bids.stream().map(this::mapToBidDTO).collect(java.util.stream.Collectors.toList());
    }

    @Transactional
    public com.tradehub.marketplace.dto.RFQDTO.BidDTO createBid(Long rfqId, User user,
            com.tradehub.marketplace.dto.RFQDTO.CreateBidRequest request) {
        complianceService.ensureCompliance(user);
        RFQ rfq = getRFQById(rfqId);
        com.tradehub.marketplace.entity.Bid bid = com.tradehub.marketplace.entity.Bid.builder()
                .rfq(rfq)
                .bidder(user)
                .offeredPrice(request.getPrice())
                .deliveryTimeline(request.getDeliveryTime())
                .termsAndConditions(request.getNotes())
                .status(com.tradehub.marketplace.entity.Bid.BidStatus.PENDING)
                .build();

        // Anti-abuse: Check for duplicate bids
        boolean alreadyBid = bidRepository.findByRfqId(rfqId).stream()
                .anyMatch(b -> b.getBidder().getId().equals(user.getId()) &&
                        b.getStatus() != com.tradehub.marketplace.entity.Bid.BidStatus.REJECTED);

        if (alreadyBid) {
            throw new RuntimeException(
                    "You have already submitted a bid for this RFQ. Please update your existing bid.");
        }

        return mapToBidDTO(bidRepository.save(bid));
    }

    @Transactional
    public com.tradehub.marketplace.dto.RFQDTO.BidDTO updateBidStatus(Long bidId, User user,
            com.tradehub.marketplace.entity.RFQBid.BidStatus status) {
        com.tradehub.marketplace.entity.Bid bid = bidRepository.findById(bidId).orElseThrow();
        bid.setStatus(com.tradehub.marketplace.entity.Bid.BidStatus.valueOf(status.name()));
        return mapToBidDTO(bidRepository.save(bid));
    }

    // Mappers
    private com.tradehub.marketplace.dto.RFQDTO.RFQResponse mapToResponse(RFQ rfq) {
        return com.tradehub.marketplace.dto.RFQDTO.RFQResponse.builder()
                .id(rfq.getId())
                .title(rfq.getTitle())
                .description(rfq.getDescription())
                .status(RFQ.RfqStatus.valueOf(rfq.getStatus().name()))
                .createdAt(rfq.getCreatedAt())
                // Add other fields
                .build();
    }

    private com.tradehub.marketplace.dto.PageResponse<com.tradehub.marketplace.dto.RFQDTO.RFQResponse> mapToPageResponse(
            org.springframework.data.domain.Page<RFQ> page) {
        return com.tradehub.marketplace.dto.PageResponse.<com.tradehub.marketplace.dto.RFQDTO.RFQResponse>builder()
                .content(page.getContent().stream().map(this::mapToResponse)
                        .collect(java.util.stream.Collectors.toList()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private com.tradehub.marketplace.dto.RFQDTO.BidDTO mapToBidDTO(com.tradehub.marketplace.entity.Bid bid) {
        return com.tradehub.marketplace.dto.RFQDTO.BidDTO.builder()
                .id(bid.getId())
                .price(bid.getOfferedPrice())
                .status(com.tradehub.marketplace.entity.RFQBid.BidStatus.valueOf(bid.getStatus().name()))
                // Add other fields
                .build();
    }
}
