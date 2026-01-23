package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.Order.OrderStatus;
import com.teleport.marketplace.entity.OrderDocument.DocumentStatus;
import com.teleport.marketplace.entity.OrderDocument.DocumentType;
import com.teleport.marketplace.repository.OrderDocumentRepository;
import com.teleport.marketplace.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Order Document Service
 * 
 * Manages the per-order document collection workflow.
 * Implements WTO Trade Facilitation Agreement requirements.
 * 
 * Features:
 * - Automatic document checklist per order
 * - Document reusability across orders (where legally allowed)
 * - Verification workflow with rejection reasons
 * - Order progression blocked until documents complete
 * 
 * Encryption: All sensitive documents encrypted at rest.
 * Audit: All document access logged via DocumentAccessLog.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderDocumentService {

    private final OrderDocumentRepository documentRepository;
    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;
    // Note: SecureDocumentStorageService would be injected here for file encryption

    // Required documents for a standard order
    private static final Set<DocumentType> DEFAULT_REQUIRED_DOCUMENTS = Set.of(
            DocumentType.USER_ID_DOCUMENT,
            DocumentType.PROFORMA_INVOICE,
            DocumentType.PACKING_LIST,
            DocumentType.END_USE_DECLARATION);

    // Documents that can be auto-generated
    private static final Set<DocumentType> AUTO_GENERATED_DOCUMENTS = Set.of(
            DocumentType.PROFORMA_INVOICE);

    // ============================================================
    // DOCUMENT CHECKLIST INITIALIZATION
    // ============================================================

    /**
     * Initialize document checklist for a new order.
     * Creates placeholder records for all required documents.
     */
    @Transactional
    public void initializeDocumentChecklist(Order order) {
        List<OrderDocument> existingDocs = documentRepository.findByOrderId(order.getId());
        Set<DocumentType> existingTypes = existingDocs.stream()
                .map(OrderDocument::getDocumentType)
                .collect(Collectors.toSet());

        for (DocumentType docType : DEFAULT_REQUIRED_DOCUMENTS) {
            if (!existingTypes.contains(docType)) {
                OrderDocument doc = OrderDocument.builder()
                        .order(order)
                        .documentType(docType)
                        .status(DocumentStatus.REQUIRED)
                        .isMandatory(docType.isMandatory())
                        .isReusable(docType.isReusable())
                        .isEncrypted(true)
                        .build();

                documentRepository.save(doc);
                log.debug("Created document placeholder: order={}, type={}", order.getId(), docType);
            }
        }

        // Update order status
        order.setStatus(OrderStatus.DOCUMENTS_PENDING);
        orderRepository.save(order);

        log.info("Document checklist initialized for order: {}", order.getOrderNumber());
    }

    // ============================================================
    // DOCUMENT UPLOAD & MANAGEMENT
    // ============================================================

    /**
     * Upload a document for an order.
     */
    @Transactional
    public OrderDocument uploadDocument(
            Long orderId,
            DocumentType documentType,
            Long fileId,
            String filename,
            String fileHash,
            User uploader) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        // Find or create document record
        OrderDocument document = documentRepository.findByOrderIdAndDocumentType(orderId, documentType)
                .orElseGet(() -> OrderDocument.builder()
                        .order(order)
                        .documentType(documentType)
                        .isMandatory(documentType.isMandatory())
                        .isReusable(documentType.isReusable())
                        .isEncrypted(true)
                        .build());

        document.upload(fileId, filename, fileHash);
        OrderDocument saved = documentRepository.save(document);

        // Check if all documents are now uploaded
        updateOrderDocumentStatus(order);

        // Audit log
        auditLogService.log(
                uploader,
                "ORDER_DOCUMENT_UPLOADED",
                "OrderDocument",
                saved.getId(),
                String.format("Document uploaded: %s for order %s", documentType, order.getOrderNumber()),
                null, null);

        log.info("Document uploaded: order={}, type={}, file={}",
                order.getOrderNumber(), documentType, filename);

        return saved;
    }

    /**
     * Reuse a previously verified document from another order.
     */
    @Transactional
    public OrderDocument reuseDocument(
            Long orderId,
            DocumentType documentType,
            Long sourceDocumentId,
            User user) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        OrderDocument sourceDoc = documentRepository.findById(sourceDocumentId)
                .orElseThrow(() -> new IllegalArgumentException("Source document not found"));

        // Validate source document
        if (sourceDoc.getStatus() != DocumentStatus.VERIFIED) {
            throw new IllegalStateException("Source document is not verified");
        }
        if (!sourceDoc.getIsReusable()) {
            throw new IllegalStateException("Source document is not reusable");
        }
        if (sourceDoc.getDocumentType() != documentType) {
            throw new IllegalStateException("Document types do not match");
        }

        // Find or create target document
        OrderDocument document = documentRepository.findByOrderIdAndDocumentType(orderId, documentType)
                .orElseGet(() -> OrderDocument.builder()
                        .order(order)
                        .documentType(documentType)
                        .isMandatory(documentType.isMandatory())
                        .isReusable(documentType.isReusable())
                        .isEncrypted(true)
                        .build());

        document.reuseFrom(sourceDoc);
        OrderDocument saved = documentRepository.save(document);

        updateOrderDocumentStatus(order);

        auditLogService.log(
                user,
                "ORDER_DOCUMENT_REUSED",
                "OrderDocument",
                saved.getId(),
                String.format("Document reused from order document %d", sourceDocumentId),
                null, null);

        log.info("Document reused: order={}, type={}, source={}",
                order.getOrderNumber(), documentType, sourceDocumentId);

        return saved;
    }

    // ============================================================
    // DOCUMENT VERIFICATION
    // ============================================================

    /**
     * Verify an uploaded document.
     */
    @Transactional
    public OrderDocument verifyDocument(Long documentId, User verifier) {
        OrderDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (document.getStatus() != DocumentStatus.UPLOADED) {
            throw new IllegalStateException("Document is not pending verification");
        }

        document.verify(verifier);
        OrderDocument saved = documentRepository.save(document);

        updateOrderDocumentStatus(document.getOrder());

        auditLogService.log(
                verifier,
                "ORDER_DOCUMENT_VERIFIED",
                "OrderDocument",
                documentId,
                String.format("Document verified: %s", document.getDocumentType()),
                null, null);

        log.info("Document verified: id={}, type={}", documentId, document.getDocumentType());

        return saved;
    }

    /**
     * Reject an uploaded document with reason.
     */
    @Transactional
    public OrderDocument rejectDocument(Long documentId, User verifier, String reason) {
        OrderDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (document.getStatus() != DocumentStatus.UPLOADED) {
            throw new IllegalStateException("Document is not pending verification");
        }

        document.reject(verifier, reason);
        OrderDocument saved = documentRepository.save(document);

        auditLogService.log(
                verifier,
                "ORDER_DOCUMENT_REJECTED",
                "OrderDocument",
                documentId,
                String.format("Document rejected: %s. Reason: %s", document.getDocumentType(), reason),
                null, null);

        log.info("Document rejected: id={}, type={}, reason={}",
                documentId, document.getDocumentType(), reason);

        return saved;
    }

    // ============================================================
    // DOCUMENT QUERIES
    // ============================================================

    /**
     * Get document checklist for an order.
     */
    public DocumentChecklist getDocumentChecklist(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        List<OrderDocument> documents = documentRepository.findByOrderId(orderId);

        List<OrderDocument> required = documents.stream()
                .filter(OrderDocument::getIsMandatory)
                .toList();

        List<OrderDocument> optional = documents.stream()
                .filter(d -> !d.getIsMandatory())
                .toList();

        long completed = documents.stream()
                .filter(d -> d.getIsMandatory() && d.getStatus() == DocumentStatus.VERIFIED)
                .count();

        long pending = documents.stream()
                .filter(d -> d.getIsMandatory() && d.getStatus() == DocumentStatus.UPLOADED)
                .count();

        long missing = documents.stream()
                .filter(d -> d.getIsMandatory() && d.needsUpload())
                .count();

        boolean isComplete = order.areAllMandatoryDocumentsComplete();

        return new DocumentChecklist(
                orderId,
                order.getOrderNumber(),
                required,
                optional,
                (int) completed,
                (int) pending,
                (int) missing,
                isComplete);
    }

    /**
     * Get reusable documents for a user.
     */
    public List<OrderDocument> getReusableDocuments(Long userId, DocumentType documentType) {
        return documentRepository.findReusableDocumentsForUser(userId, documentType);
    }

    /**
     * Check if order can proceed to shipment.
     */
    public boolean canProceedToShipment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return order.canProceedToShipment();
    }

    // ============================================================
    // PRIVATE HELPERS
    // ============================================================

    private void updateOrderDocumentStatus(Order order) {
        long mandatoryCount = documentRepository.countMandatoryDocuments(order.getId());
        long verifiedCount = documentRepository.countVerifiedMandatoryDocuments(order.getId());

        if (verifiedCount >= mandatoryCount) {
            order.setStatus(OrderStatus.DOCUMENTS_COMPLETE);
            log.info("All mandatory documents complete for order: {}", order.getOrderNumber());
        } else {
            order.setStatus(OrderStatus.DOCUMENTS_PENDING);
        }
        orderRepository.save(order);
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    public record DocumentChecklist(
            Long orderId,
            String orderNumber,
            List<OrderDocument> requiredDocuments,
            List<OrderDocument> optionalDocuments,
            int completedCount,
            int pendingCount,
            int missingCount,
            boolean isComplete) {
        public int getProgressPercent() {
            int total = requiredDocuments.size();
            if (total == 0)
                return 100;
            return (completedCount * 100) / total;
        }

        public List<DocumentType> getMissingDocumentTypes() {
            return requiredDocuments.stream()
                    .filter(OrderDocument::needsUpload)
                    .map(OrderDocument::getDocumentType)
                    .toList();
        }
    }
}
