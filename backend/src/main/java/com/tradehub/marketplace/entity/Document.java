package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 512)
    private String filePath;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String mimeType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType docType;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status = DocumentStatus.PENDING;

    @CreationTimestamp
    private LocalDateTime uploadedAt;

    private LocalDateTime verifiedAt;

    @Column(nullable = false)
    private String storedFileName;

    private Long fileSize;
    private String fileHash;

    @Column(columnDefinition = "TEXT")
    private String reviewer_notes;

    private boolean isActive = true;
    private LocalDateTime deletedAt;

    @ManyToOne
    private User deletedBy;

    public enum DocumentType {
        BUSINESS_REGISTRATION, TAX_CERTIFICATE, IMPORT_EXPORT_LICENSE,
        ADDRESS_PROOF, ID_CARD, PASSPORT, SELFIE_LIVENESS,
        COMMERCIAL_INVOICE, PACKING_LIST, BILL_OF_LADING, INSURANCE
    }

    public enum DocumentStatus {
        PENDING, VERIFIED, REJECTED
    }

    @ManyToOne
    private Company company;

    @ManyToMany
    private java.util.Set<User> sharedWith;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User o) {
        this.owner = o;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String p) {
        this.filePath = p;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String n) {
        this.fileName = n;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String m) {
        this.mimeType = m;
    }

    public DocumentType getDocType() {
        return docType;
    }

    public void setDocType(DocumentType t) {
        this.docType = t;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus s) {
        this.status = s;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime t) {
        this.uploadedAt = t;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime t) {
        this.verifiedAt = t;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String n) {
        this.storedFileName = n;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long s) {
        this.fileSize = s;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String h) {
        this.fileHash = h;
    }

    public String getReviewer_notes() {
        return reviewer_notes;
    }

    public void setReviewer_notes(String n) {
        this.reviewer_notes = n;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setActive(boolean a) {
        this.isActive = a;
    }

    public void setIsActive(boolean a) {
        this.isActive = a;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime t) {
        this.deletedAt = t;
    }

    public User getDeletedBy() {
        return deletedBy;
    }

    public void setDeletedBy(User u) {
        this.deletedBy = u;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company c) {
        this.company = c;
    }

    public java.util.Set<User> getSharedWith() {
        return sharedWith;
    }

    public void setSharedWith(java.util.Set<User> s) {
        this.sharedWith = s;
    }

    public User getUploadedBy() {
        return owner;
    }

    public static DocumentBuilder builder() {
        return new DocumentBuilder();
    }

    public static class DocumentBuilder {
        private Document d = new Document();

        public DocumentBuilder id(Long id) {
            d.id = id;
            return this;
        }

        public DocumentBuilder owner(User o) {
            d.owner = o;
            return this;
        }

        public DocumentBuilder uploadedBy(User u) {
            d.owner = u;
            return this;
        }

        public DocumentBuilder filePath(String p) {
            d.filePath = p;
            return this;
        }

        public DocumentBuilder fileName(String n) {
            d.fileName = n;
            return this;
        }

        public DocumentBuilder mimeType(String m) {
            d.mimeType = m;
            return this;
        }

        public DocumentBuilder docType(DocumentType t) {
            d.docType = t;
            return this;
        }

        public DocumentBuilder status(DocumentStatus s) {
            d.status = s;
            return this;
        }

        public DocumentBuilder storedFileName(String n) {
            d.storedFileName = n;
            return this;
        }

        public DocumentBuilder fileSize(Long s) {
            d.fileSize = s;
            return this;
        }

        public DocumentBuilder fileHash(String h) {
            d.fileHash = h;
            return this;
        }

        public DocumentBuilder company(Company c) {
            d.company = c;
            return this;
        }

        public DocumentBuilder uploadedAt(LocalDateTime t) {
            d.uploadedAt = t;
            return this;
        }

        public DocumentBuilder isActive(boolean a) {
            d.isActive = a;
            return this;
        }

        public Document build() {
            return d;
        }
    }
}
