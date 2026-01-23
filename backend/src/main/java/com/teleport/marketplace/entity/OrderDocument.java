package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Order Document Entity
 * 
 * Tracks required documents per order for customs and logistics.
 * Implements WTO Trade Facilitation Agreement requirements.
 * 
 * Security: All documents encrypted at rest (is_encrypted flag).
 * Audit: All access logged via DocumentAccessLog.
 */
@Entity
@Table(name = "order_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "file_id")
    private Long fileId;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "file_hash", length = 64)
    private String fileHash; // SHA-256 for integrity

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.REQUIRED;

    @Builder.Default
    private Boolean isMandatory = true;

    @Builder.Default
    private Boolean isReusable = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_document_id")
    private OrderDocument sourceDocument; // For reused documents

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_id")
    private User verifiedBy;

    private LocalDateTime verifiedAt;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Builder.Default
    private Boolean isGenerated = false;

    private LocalDateTime generatedAt;

    @Builder.Default
    private Boolean isEncrypted = true;

    @Column(name = "encryption_key_id", length = 100)
    private String encryptionKeyId;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum DocumentType {
        USER_ID_DOCUMENT("User ID Document", true, true),
        PROFORMA_INVOICE("Proforma Invoice", true, false),
        COMMERCIAL_INVOICE("Commercial Invoice", true, false),
        PACKING_LIST("Packing List", true, false),
        BILL_OF_LADING("Bill of Lading", true, false),
        AIR_WAYBILL("Air Waybill", false, false),
        CERTIFICATE_OF_ORIGIN("Certificate of Origin", true, false),
        END_USE_DECLARATION("End Use Declaration", true, false),
        POWER_OF_ATTORNEY("Power of Attorney", false, true),
        INSURANCE_CERTIFICATE("Insurance Certificate", false, false),
        PHYTOSANITARY_CERTIFICATE("Phytosanitary Certificate", false, false),
        FUMIGATION_CERTIFICATE("Fumigation Certificate", false, false),
        CUSTOMS_DECLARATION("Customs Declaration", false, false),
        IMPORT_PERMIT("Import Permit", false, false),
        EXPORT_PERMIT("Export Permit", false, false),
        QUALITY_CERTIFICATE("Quality Certificate", false, false),
        INSPECTION_REPORT("Inspection Report", false, false),
        OTHER("Other Document", false, false);

        private final String displayName;
        private final boolean mandatory;
        private final boolean reusable;

        DocumentType(String displayName, boolean mandatory, boolean reusable) {
            this.displayName = displayName;
            this.mandatory = mandatory;
            this.reusable = reusable;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isMandatory() {
            return mandatory;
        }

        public boolean isReusable() {
            return reusable;
        }
    }

    public enum DocumentStatus {
        REQUIRED("Required"),
        UPLOADED("Uploaded"),
        VERIFIED("Verified"),
        REJECTED("Rejected");

        private final String displayName;

        DocumentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ============================================================
    // BUSINESS LOGIC
    // ============================================================

    public boolean isComplete() {
        return status == DocumentStatus.VERIFIED;
    }

    public boolean needsUpload() {
        return status == DocumentStatus.REQUIRED || status == DocumentStatus.REJECTED;
    }

    public void upload(Long fileId, String filename, String hash) {
        this.fileId = fileId;
        this.originalFilename = filename;
        this.fileHash = hash;
        this.status = DocumentStatus.UPLOADED;
    }

    public void verify(User verifier) {
        this.status = DocumentStatus.VERIFIED;
        this.verifiedBy = verifier;
        this.verifiedAt = LocalDateTime.now();
        this.rejectionReason = null;
    }

    public void reject(User verifier, String reason) {
        this.status = DocumentStatus.REJECTED;
        this.verifiedBy = verifier;
        this.verifiedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }

    public void reuseFrom(OrderDocument source) {
        this.sourceDocument = source;
        this.fileId = source.getFileId();
        this.originalFilename = source.getOriginalFilename();
        this.fileHash = source.getFileHash();
        this.status = DocumentStatus.VERIFIED;
        this.verifiedBy = source.getVerifiedBy();
        this.verifiedAt = LocalDateTime.now();
    }
}
