package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Company Legal Document Entity
 * 
 * Stores legally required company documents for verification.
 * Implements FATF Recommendation 10 (Customer Due Diligence).
 * 
 * Security: All documents are encrypted at rest via file storage.
 * Audit: All access is logged in document_access_log table.
 */
@Entity
@Table(name = "company_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "file_id", nullable = false)
    private Long fileId;

    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash; // SHA-256 for integrity verification

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_admin_id")
    private User verifiedByAdmin;

    private LocalDateTime verifiedAt;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    private LocalDate expiryDate;

    @Builder.Default
    private Boolean isMandatory = true;

    @Builder.Default
    private Integer version = 1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_version_id")
    private CompanyDocument previousVersion;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ============================================================
    // ENUMS
    // ============================================================

    public enum DocumentType {
        COMMERCIAL_REGISTRATION("Commercial Registration Certificate", true),
        TAX_REGISTRATION("Tax Registration Certificate", true),
        VAT_CERTIFICATE("VAT Certificate", false),
        IMPORT_LICENSE("Import License", false),
        EXPORT_LICENSE("Export License", false),
        IMPORT_EXPORT_LICENSE("Import/Export License", true),
        ARTICLES_OF_INCORPORATION("Articles of Incorporation", true),
        AUTHORIZED_SIGNATORY_ID("Authorized Signatory ID", true),
        POWER_OF_ATTORNEY("Power of Attorney", false),
        BANK_STATEMENT("Bank Statement", false),
        PROOF_OF_ADDRESS("Proof of Address", false),
        OTHER("Other Document", false);

        private final String displayName;
        private final boolean mandatory;

        DocumentType(String displayName, boolean mandatory) {
            this.displayName = displayName;
            this.mandatory = mandatory;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isMandatory() {
            return mandatory;
        }
    }

    public enum DocumentStatus {
        PENDING,
        UNDER_REVIEW,
        VERIFIED,
        REJECTED,
        EXPIRED
    }

    // ============================================================
    // BUSINESS LOGIC
    // ============================================================

    public boolean isValid() {
        if (status != DocumentStatus.VERIFIED) {
            return false;
        }
        if (expiryDate != null && expiryDate.isBefore(LocalDate.now())) {
            return false;
        }
        return true;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public void verify(User admin) {
        this.status = DocumentStatus.VERIFIED;
        this.verifiedByAdmin = admin;
        this.verifiedAt = LocalDateTime.now();
        this.rejectionReason = null;
    }

    public void reject(User admin, String reason) {
        this.status = DocumentStatus.REJECTED;
        this.verifiedByAdmin = admin;
        this.verifiedAt = LocalDateTime.now();
        this.rejectionReason = reason;
    }
}
