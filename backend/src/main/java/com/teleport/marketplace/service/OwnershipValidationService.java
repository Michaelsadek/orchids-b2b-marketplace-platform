package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@SuppressWarnings({ "null" })
@Service
@RequiredArgsConstructor
@Slf4j
public class OwnershipValidationService {

    private final RFQRepository rfqRepository;
    private final ShipmentRepository shipmentRepository;
    private final DocumentRepository documentRepository;
    private final VerificationDocumentRepository verificationDocumentRepository;
    private final EscrowTransactionRepository escrowRepository;
    private final RFQBidRepository bidRepository;
    private final DisputeRepository disputeRepository;
    private final AuditLogRepository auditLogRepository;
    private final EscrowPaymentRepository escrowPaymentRepository;
    private final PaymentMilestoneRepository paymentMilestoneRepository;
    private final CompanyRepository companyRepository;

    @Transactional(readOnly = true)
    public boolean canAccessRFQ(Long userId, Long rfqId) {
        Optional<RFQ> rfq = rfqRepository.findById(rfqId);
        if (rfq.isEmpty())
            return false;

        RFQ r = rfq.get();
        boolean isOwner = r.getCreatedBy() != null && r.getCreatedBy().getId().equals(userId);
        boolean isImporter = r.getImporter() != null && r.getImporter().getId().equals(userId);

        // Exporters can also access if they are targeted or if it's an OPEN bid
        boolean isTargeted = r.getTargetExporters() != null &&
                r.getTargetExporters().stream().anyMatch(u -> u.getId().equals(userId));

        boolean canAccess = isOwner || isImporter || isTargeted || r.getStatus() == RFQ.RfqStatus.OPEN;

        if (!canAccess)
            logViolation(userId, "RFQ", rfqId);
        return canAccess;
    }

    @Transactional(readOnly = true)
    public boolean canAccessBid(Long userId, Long bidId) {
        Optional<RFQBid> bid = bidRepository.findById(bidId);
        if (bid.isEmpty())
            return false;

        RFQBid b = bid.get();
        // Bidder (Exporter) can access their own bid
        boolean isExporter = b.getExporter().getId().equals(userId);
        // RFQ owner can access bids on their RFQ
        boolean isRFQOwner = b.getRfq().getCreatedBy().getId().equals(userId);

        boolean canAccess = isExporter || isRFQOwner;
        if (!canAccess)
            logViolation(userId, "Bid", bidId);
        return canAccess;
    }

    @Transactional(readOnly = true)
    public boolean canAccessShipment(Long userId, Long shipmentId) {
        Optional<Shipment> shipment = shipmentRepository.findById(shipmentId);
        if (shipment.isEmpty())
            return false;

        Shipment s = shipment.get();
        boolean isParties = s.getImporter().getId().equals(userId) ||
                s.getExporter().getId().equals(userId);

        boolean isShippingCompany = s.getShippingCompany() != null &&
                s.getShippingCompany().getUser().getId().equals(userId);

        boolean canAccess = isParties || isShippingCompany;
        if (!canAccess)
            logViolation(userId, "Shipment", shipmentId);
        return canAccess;
    }

    @Transactional(readOnly = true)
    public boolean canAccessDocument(Long userId, Long documentId) {
        Optional<Document> doc = documentRepository.findById(documentId);
        if (doc.isEmpty())
            return false;

        Document d = doc.get();
        boolean isOwner = d.getOwner().getId().equals(userId);
        boolean isShared = d.getSharedWith() != null &&
                d.getSharedWith().stream().anyMatch(u -> u.getId().equals(userId));

        boolean canAccess = isOwner || isShared;
        if (!canAccess)
            logViolation(userId, "Document", documentId);
        return canAccess;
    }

    @Transactional(readOnly = true)
    public boolean canAccessEscrow(Long userId, Long escrowId) {
        Optional<EscrowTransaction> escrow = escrowRepository.findById(escrowId);
        if (escrow.isEmpty())
            return false;

        EscrowTransaction e = escrow.get();
        boolean isParties = e.getBuyer().getId().equals(userId) ||
                e.getSeller().getId().equals(userId);

        if (!isParties)
            logViolation(userId, "Escrow", escrowId);
        return isParties;
    }

    @Transactional(readOnly = true)
    public boolean canAccessDispute(Long userId, Long disputeId) {
        Optional<Dispute> dispute = disputeRepository.findById(disputeId);
        if (dispute.isEmpty())
            return false;

        Dispute d = dispute.get();
        EscrowTransaction e = d.getEscrow();
        boolean isParties = (e.getBuyer() != null && e.getBuyer().getId().equals(userId)) ||
                (e.getSeller() != null && e.getSeller().getId().equals(userId));

        if (!isParties)
            logViolation(userId, "Dispute", disputeId);
        return isParties;
    }

    @Transactional(readOnly = true)
    public boolean canAccessVerificationDocument(Long userId, Long documentId) {
        Optional<VerificationDocument> doc = verificationDocumentRepository.findById(documentId);
        if (doc.isEmpty())
            return false;

        VerificationDocument d = doc.get();
        boolean isUploader = d.getUploadedBy() != null && d.getUploadedBy().getId().equals(userId);

        boolean canAccess = isUploader;
        if (!canAccess)
            logViolation(userId, "VerificationDocument", documentId);
        return canAccess;
    }

    @Transactional(readOnly = true)
    public boolean canAccessEscrowPayment(Long userId, Long escrowId) {
        Optional<EscrowPayment> escrow = escrowPaymentRepository.findById(escrowId);
        if (escrow.isEmpty())
            return false;

        EscrowPayment e = escrow.get();
        boolean isParties = e.getPayer().getId().equals(userId) ||
                e.getPayee().getId().equals(userId);

        if (!isParties)
            logViolation(userId, "EscrowPayment", escrowId);
        return isParties;
    }

    @Transactional(readOnly = true)
    public boolean canAccessPaymentMilestone(Long userId, Long milestoneId) {
        Optional<PaymentMilestone> milestone = paymentMilestoneRepository.findById(milestoneId);
        if (milestone.isEmpty())
            return false;

        EscrowPayment e = milestone.get().getEscrowPayment();
        boolean isParties = e.getPayer().getId().equals(userId) ||
                e.getPayee().getId().equals(userId);

        if (!isParties)
            logViolation(userId, "PaymentMilestone", milestoneId);
        return isParties;
    }

    @Transactional(readOnly = true)
    public boolean canUpdateCompany(Long userId, Long companyId) {
        Optional<Company> company = companyRepository.findById(companyId);
        if (company.isEmpty())
            return false;

        boolean isOwner = company.get().getUser().getId().equals(userId);

        if (!isOwner)
            logViolation(userId, "Company", companyId);
        return isOwner;
    }

    @Transactional(readOnly = true)
    public boolean canAccessCompanyData(Long userId, Long companyId) {
        Optional<Company> company = companyRepository.findById(companyId);
        if (company.isEmpty())
            return false;

        // Check if user is the owner of the company
        boolean isOwner = company.get().getUser().getId().equals(userId);
        // Add logic for employees if/when supported

        if (!isOwner)
            logViolation(userId, "CompanyData", companyId);
        return isOwner;
    }

    @Transactional(readOnly = true)
    public boolean canUploadToEntity(Long userId, VerificationDocument.EntityType entityType, Long entityId) {
        boolean canUpload = false;
        if (entityType == VerificationDocument.EntityType.USER) {
            canUpload = userId.equals(entityId);
        } else if (entityType == VerificationDocument.EntityType.COMPANY) {
            Optional<Company> company = companyRepository.findById(entityId);
            if (company.isPresent()) {
                canUpload = company.get().getUser().getId().equals(userId);
            }
        }

        if (!canUpload)
            logViolation(userId, "UploadToEntity " + entityType, entityId);
        return canUpload;
    }

    private void logViolation(Long userId, String resourceType, Long resourceId) {
        User user = new User();
        user.setId(userId);
        AuditLog logEntry = AuditLog.builder()
                .user(user)
                .actionType("UNAUTHORIZED_ACCESS_ATTEMPT")
                .entityType(resourceType)
                .entityId(resourceId)
                .description("User tried to access " + resourceType + " without permission")
                .ipAddress("SYSTEM") // ideally passed from controller
                .build();
        auditLogRepository.save(logEntry);
        log.warn("SECURITY VIOLATION: User {} attempted to access {} #{}", userId, resourceType, resourceId);
    }
}
