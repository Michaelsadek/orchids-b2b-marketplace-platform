package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.Company.LegalVerificationStatus;
import com.teleport.marketplace.entity.CompanyDocument.DocumentStatus;
import com.teleport.marketplace.entity.CompanyDocument.DocumentType;
import com.teleport.marketplace.repository.CompanyDocumentRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Company Verification Service
 * 
 * Handles mandatory legal document verification for companies.
 * Implements FATF Recommendation 10 (Customer Due Diligence).
 * 
 * Enforcement Rules:
 * - Company status = UNVERIFIED until all mandatory docs are VERIFIED
 * - Unverified companies are blocked from:
 * - RFQ creation
 * - Bidding
 * - Escrow usage
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyVerificationService {

    private final CompanyRepository companyRepository;
    private final CompanyDocumentRepository documentRepository;
    private final AuditLogService auditLogService;
    private final TrustScoreService trustScoreService;

    // Required documents for full verification
    private static final Set<DocumentType> MANDATORY_DOCUMENT_TYPES = Set.of(
            DocumentType.COMMERCIAL_REGISTRATION,
            DocumentType.TAX_REGISTRATION,
            DocumentType.IMPORT_EXPORT_LICENSE,
            DocumentType.ARTICLES_OF_INCORPORATION,
            DocumentType.AUTHORIZED_SIGNATORY_ID);

    // ============================================================
    // DOCUMENT MANAGEMENT
    // ============================================================

    /**
     * Upload a new company legal document.
     */
    @Transactional
    public CompanyDocument uploadDocument(
            Company company,
            DocumentType documentType,
            Long fileId,
            String filename,
            String fileHash,
            User uploader) {

        // Check if there's an existing pending/verified document of this type
        Optional<CompanyDocument> existing = documentRepository
                .findByCompanyIdAndDocumentTypeAndStatusIn(
                        company.getId(),
                        documentType,
                        List.of(DocumentStatus.PENDING, DocumentStatus.UNDER_REVIEW, DocumentStatus.VERIFIED));

        // Create new version if exists, otherwise new document
        int version = existing.map(doc -> doc.getVersion() + 1).orElse(1);

        CompanyDocument document = CompanyDocument.builder()
                .company(company)
                .documentType(documentType)
                .fileId(fileId)
                .originalFilename(filename)
                .fileHash(fileHash)
                .status(DocumentStatus.PENDING)
                .isMandatory(MANDATORY_DOCUMENT_TYPES.contains(documentType))
                .version(version)
                .previousVersion(existing.orElse(null))
                .build();

        CompanyDocument saved = documentRepository.save(document);

        // Update company verification status
        updateCompanyVerificationStatus(company);

        // Audit log
        auditLogService.log(
                uploader,
                "COMPANY_DOCUMENT_UPLOADED",
                "CompanyDocument",
                saved.getId(),
                String.format("Document uploaded: %s for company %s", documentType, company.getCompanyName()),
                null, null);

        log.info("Company document uploaded: type={}, company={}, version={}",
                documentType, company.getId(), version);

        return saved;
    }

    /**
     * Admin verifies a company document.
     */
    @Transactional
    public CompanyDocument verifyDocument(Long documentId, User admin) {
        CompanyDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (document.getStatus() != DocumentStatus.PENDING &&
                document.getStatus() != DocumentStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Document is not pending verification");
        }

        document.verify(admin);
        CompanyDocument saved = documentRepository.save(document);

        // Update company verification status
        Company company = document.getCompany();
        updateCompanyVerificationStatus(company);

        // Update trust score
        trustScoreService.updateDocumentStats(company.getId(), true);

        // Audit log
        auditLogService.log(
                admin,
                "COMPANY_DOCUMENT_VERIFIED",
                "CompanyDocument",
                documentId,
                String.format("Document verified: %s for company %s",
                        document.getDocumentType(), company.getCompanyName()),
                null, null);

        log.info("Company document verified: id={}, type={}, verifiedBy={}",
                documentId, document.getDocumentType(), admin.getId());

        return saved;
    }

    /**
     * Admin rejects a company document.
     */
    @Transactional
    public CompanyDocument rejectDocument(Long documentId, User admin, String reason) {
        CompanyDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (document.getStatus() != DocumentStatus.PENDING &&
                document.getStatus() != DocumentStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Document is not pending verification");
        }

        document.reject(admin, reason);
        CompanyDocument saved = documentRepository.save(document);

        // Update company verification status
        Company company = document.getCompany();
        updateCompanyVerificationStatus(company);

        // Update trust score
        trustScoreService.updateDocumentStats(company.getId(), false);

        // Audit log
        auditLogService.log(
                admin,
                "COMPANY_DOCUMENT_REJECTED",
                "CompanyDocument",
                documentId,
                String.format("Document rejected: %s for company %s. Reason: %s",
                        document.getDocumentType(), company.getCompanyName(), reason),
                null, null);

        log.info("Company document rejected: id={}, type={}, reason={}",
                documentId, document.getDocumentType(), reason);

        return saved;
    }

    // ============================================================
    // VERIFICATION STATUS
    // ============================================================

    /**
     * Update company's legal verification status based on documents.
     */
    @Transactional
    public void updateCompanyVerificationStatus(Company company) {
        List<CompanyDocument> documents = documentRepository.findByCompanyId(company.getId());

        // Check which mandatory documents are verified
        Set<DocumentType> verifiedTypes = documents.stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .filter(doc -> doc.isValid()) // Not expired
                .map(CompanyDocument::getDocumentType)
                .collect(Collectors.toSet());

        // Check if any documents are pending
        boolean hasPending = documents.stream()
                .anyMatch(doc -> doc.getStatus() == DocumentStatus.PENDING ||
                        doc.getStatus() == DocumentStatus.UNDER_REVIEW);

        // Determine new status
        LegalVerificationStatus newStatus;
        if (verifiedTypes.containsAll(MANDATORY_DOCUMENT_TYPES)) {
            newStatus = LegalVerificationStatus.VERIFIED;
        } else if (hasPending) {
            newStatus = LegalVerificationStatus.PENDING;
        } else {
            newStatus = LegalVerificationStatus.UNVERIFIED;
        }

        // Update if changed
        if (company.getLegalVerificationStatus() != newStatus) {
            company.setLegalVerificationStatus(newStatus);
            companyRepository.save(company);
            log.info("Company verification status updated: company={}, status={}",
                    company.getId(), newStatus);
        }
    }

    /**
     * Get list of missing mandatory documents for a company.
     */
    public List<DocumentType> getMissingMandatoryDocuments(Company company) {
        Set<DocumentType> verifiedTypes = documentRepository.findByCompanyId(company.getId()).stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .filter(CompanyDocument::isValid)
                .map(CompanyDocument::getDocumentType)
                .collect(Collectors.toSet());

        return MANDATORY_DOCUMENT_TYPES.stream()
                .filter(type -> !verifiedTypes.contains(type))
                .collect(Collectors.toList());
    }

    /**
     * Get verification summary for a company.
     */
    public VerificationSummary getVerificationSummary(Company company) {
        List<CompanyDocument> documents = documentRepository.findByCompanyId(company.getId());

        long verified = documents.stream()
                .filter(doc -> doc.getIsMandatory())
                .filter(doc -> doc.getStatus() == DocumentStatus.VERIFIED)
                .count();

        long pending = documents.stream()
                .filter(doc -> doc.getIsMandatory())
                .filter(doc -> doc.getStatus() == DocumentStatus.PENDING ||
                        doc.getStatus() == DocumentStatus.UNDER_REVIEW)
                .count();

        long rejected = documents.stream()
                .filter(doc -> doc.getIsMandatory())
                .filter(doc -> doc.getStatus() == DocumentStatus.REJECTED)
                .count();

        List<DocumentType> missing = getMissingMandatoryDocuments(company);

        return new VerificationSummary(
                company.getLegalVerificationStatus(),
                MANDATORY_DOCUMENT_TYPES.size(),
                (int) verified,
                (int) pending,
                (int) rejected,
                missing);
    }

    // ============================================================
    // AUTHORIZATION CHECKS
    // ============================================================

    /**
     * Check if company is verified and can perform trading operations.
     */
    public boolean isCompanyVerified(Company company) {
        return company.getLegalVerificationStatus() == LegalVerificationStatus.VERIFIED;
    }

    /**
     * Check if company can create RFQs.
     */
    public boolean canCreateRFQ(Company company) {
        if (!isCompanyVerified(company)) {
            return false;
        }
        // Check trade type
        return company.getTradeType().canImport();
    }

    /**
     * Check if company can submit bids.
     */
    public boolean canSubmitBid(Company company) {
        if (!isCompanyVerified(company)) {
            return false;
        }
        // Check trade type
        return company.getTradeType().canExport();
    }

    /**
     * Check if company can use escrow.
     */
    public boolean canUseEscrow(Company company) {
        return isCompanyVerified(company);
    }

    /**
     * Ensure company is verified, throw exception if not.
     */
    public void ensureVerified(Company company) {
        if (!isCompanyVerified(company)) {
            List<DocumentType> missing = getMissingMandatoryDocuments(company);
            throw new CompanyNotVerifiedException(
                    "Company is not verified. Missing documents: " + missing,
                    missing);
        }
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    public record VerificationSummary(
            LegalVerificationStatus status,
            int totalRequired,
            int verified,
            int pending,
            int rejected,
            List<DocumentType> missingDocuments) {
        public boolean isComplete() {
            return status == LegalVerificationStatus.VERIFIED;
        }

        public int getProgressPercent() {
            if (totalRequired == 0)
                return 100;
            return (verified * 100) / totalRequired;
        }
    }

    public static class CompanyNotVerifiedException extends RuntimeException {
        private final List<DocumentType> missingDocuments;

        public CompanyNotVerifiedException(String message, List<DocumentType> missingDocuments) {
            super(message);
            this.missingDocuments = missingDocuments;
        }

        public List<DocumentType> getMissingDocuments() {
            return missingDocuments;
        }
    }
}
