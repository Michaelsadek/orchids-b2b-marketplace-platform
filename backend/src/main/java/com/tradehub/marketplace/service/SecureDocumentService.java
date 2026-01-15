package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.AuditLog;
import com.tradehub.marketplace.entity.Document;
import com.tradehub.marketplace.entity.User;
import com.tradehub.marketplace.exception.BadRequestException;
import com.tradehub.marketplace.exception.ForbiddenException;
import com.tradehub.marketplace.exception.ResourceNotFoundException;
import com.tradehub.marketplace.repository.DocumentRepository;
import com.tradehub.marketplace.security.OwnershipValidationService;
import com.tradehub.marketplace.security.RateLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Secure document handling service with access control, validation, and audit
 * logging.
 */
@Service
public class SecureDocumentService {

    private static final Logger log = LoggerFactory.getLogger(SecureDocumentService.class);

    private final DocumentRepository documentRepository;
    private final OwnershipValidationService ownershipValidator;
    private final AuditLogService auditLogService;
    private final StorageService storageService;

    @Value("${document.storage.path:./uploads}")
    private String storagePath;

    @Value("${document.max-size-mb:10}")
    private int maxSizeMb;

    @Value("${document.signed-url-expiry-minutes:30}")
    private int signedUrlExpiryMinutes;

    @Value("${document.signing-key:your-secret-signing-key}")
    private String signingKey;

    public SecureDocumentService(DocumentRepository documentRepository,
            OwnershipValidationService ownershipValidator,
            AuditLogService auditLogService,
            StorageService storageService) {
        this.documentRepository = documentRepository;
        this.ownershipValidator = ownershipValidator;
        this.auditLogService = auditLogService;
        this.storageService = storageService;
    }

    // Allowed file types for security
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "jpg", "jpeg", "png", "gif", "txt", "csv");

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "image/jpeg",
            "image/png",
            "image/gif",
            "text/plain",
            "text/csv");

    // Known malicious file signatures (magic bytes)
    private static final Map<String, byte[]> DANGEROUS_SIGNATURES = Map.of(
            "exe", new byte[] { 0x4D, 0x5A },
            "elf", new byte[] { 0x7F, 0x45, 0x4C, 0x46 },
            "zip_with_exe", new byte[] { 0x50, 0x4B, 0x03, 0x04 });

    /**
     * Upload a document with security validation.
     */
    @Transactional
    @RateLimit(limit = 10, windowSeconds = 3600) // 10 uploads per hour
    public Document uploadDocument(MultipartFile file, Document.DocumentType type, User uploader) {
        // Validate file
        validateFile(file);

        // Check for malicious content
        checkForMaliciousContent(file);

        // Generate secure filename
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null)
            throw new BadRequestException("Filename is missing");

        String secureFilename = generateSecureFilename(originalFilename);
        String relativePath = generateStoragePath(uploader.getCompany().getId(), type);

        // Calculate file hash for integrity
        String fileHash = calculateFileHash(file);

        // Save file to secure storage using the scalable StorageService
        String storedPath = storageService.store(file, relativePath);

        // Create document record
        Document document = Document.builder()
                .fileName(originalFilename)
                .storedFileName(storedPath.substring(storedPath.lastIndexOf("/") + 1))
                .filePath(storedPath)
                .fileSize(file.getSize())
                .mimeType(file.getContentType())
                .docType(type)
                .fileHash(fileHash)
                .company(uploader.getCompany())
                .uploadedBy(uploader)
                .uploadedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        document = documentRepository.save(document);

        // Log upload
        auditLogService.logDocumentAccess(document.getId(), AuditLog.AuditAction.DOCUMENT_UPLOADED, true);

        log.info("Document uploaded: {} by user {}", secureFilename, uploader.getEmail());

        return document;
    }

    /**
     * Get document with access control check.
     */
    public Document getDocument(Long documentId, User requestingUser) {
        if (documentId == null)
            throw new BadRequestException("Document ID is required");

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        // Check access permission
        if (!ownershipValidator.canAccessDocument(documentId)) {
            auditLogService.logDocumentAccess(documentId, AuditLog.AuditAction.DOCUMENT_ACCESS_DENIED, false);
            throw new ForbiddenException("You don't have permission to access this document");
        }

        return document;
    }

    /**
     * Generate a signed URL for secure document download.
     * The URL is time-limited and tamper-proof.
     */
    public String generateSignedDownloadUrl(Long documentId, User requestingUser) {
        // Just call to verify access
        getDocument(documentId, requestingUser);

        long expiryTime = Instant.now().plusSeconds(signedUrlExpiryMinutes * 60L).toEpochMilli();
        String dataToSign = documentId + ":" + expiryTime + ":" + requestingUser.getId();
        String signature = generateSignature(dataToSign);

        // Log download request
        auditLogService.logDocumentAccess(documentId, AuditLog.AuditAction.DOCUMENT_DOWNLOADED, true);

        return String.format("/api/documents/download/%d?expires=%d&userId=%d&signature=%s",
                documentId, expiryTime, requestingUser.getId(), signature);
    }

    /**
     * Validate signed download URL and return file content.
     */
    public DocumentDownloadResult downloadWithSignedUrl(Long documentId, long expires, Long userId, String signature) {
        if (documentId == null)
            throw new BadRequestException("Document ID is required");

        // Check if URL has expired
        if (Instant.now().toEpochMilli() > expires) {
            throw new BadRequestException("Download link has expired");
        }

        // Verify signature
        String dataToSign = documentId + ":" + expires + ":" + userId;
        String expectedSignature = generateSignature(dataToSign);

        if (!MessageDigest.isEqual(signature.getBytes(), expectedSignature.getBytes())) {
            auditLogService.logSecurityEvent(
                    com.tradehub.marketplace.entity.SecurityEvent.SecurityEventType.INVALID_TOKEN,
                    com.tradehub.marketplace.entity.SecurityEvent.Severity.MEDIUM,
                    "Invalid document download signature",
                    Map.of("documentId", documentId, "userId", userId));
            throw new BadRequestException("Invalid download signature");
        }

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        Path filePath = Paths.get(storagePath, document.getFilePath());

        try {
            byte[] content = Files.readAllBytes(filePath);

            return DocumentDownloadResult.builder()
                    .content(content)
                    .filename(document.getFileName())
                    .mimeType(document.getMimeType())
                    .build();
        } catch (IOException e) {
            log.error("Failed to read document file: {}", e.getMessage());
            throw new RuntimeException("Failed to download document");
        }
    }

    /**
     * Delete document with access control.
     */
    @Transactional
    public void deleteDocument(Long documentId, User requestingUser) {
        if (documentId == null)
            throw new BadRequestException("Document ID is required");

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        if (!ownershipValidator.canDeleteDocument(documentId)) {
            throw new ForbiddenException("You don't have permission to delete this document");
        }

        // Soft delete - mark as inactive
        document.setIsActive(false);
        document.setDeletedAt(LocalDateTime.now());
        document.setDeletedBy(requestingUser);
        documentRepository.save(document);

        auditLogService.logDocumentAccess(documentId, AuditLog.AuditAction.DOCUMENT_DELETED, true);

        log.info("Document soft-deleted: {} by user {}", documentId, requestingUser.getEmail());
    }

    /**
     * Share document with another company.
     */
    @Transactional
    public void shareDocument(Long documentId, Long targetCompanyId, User requestingUser) {
        if (documentId == null)
            throw new BadRequestException("Document ID is required");

        // Check access
        getDocument(documentId, requestingUser);

        // In a real implementation, you would add the targetCompanyId to
        // document.sharedWith
        // document.getSharedWith().add(targetCompany);

        auditLogService.logAuditEvent(
                AuditLog.AuditAction.DOCUMENT_SHARED,
                "Document",
                documentId,
                "Shared with company: " + targetCompanyId,
                true);
    }

    // ====================== VALIDATION METHODS ======================

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        // Check file size
        long maxSizeBytes = maxSizeMb * 1024L * 1024L;
        if (file.getSize() > maxSizeBytes) {
            throw new BadRequestException("File size exceeds maximum allowed size of " + maxSizeMb + "MB");
        }

        // Check file extension
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.contains(".")) {
            throw new BadRequestException("Invalid file name");
        }

        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            auditLogService.logSuspiciousFileUpload(filename, "Disallowed extension: " + extension);
            throw new BadRequestException("File type not allowed: " + extension);
        }

        // Check MIME type
        String mimeType = file.getContentType();
        if (mimeType == null || !ALLOWED_MIME_TYPES.contains(mimeType)) {
            auditLogService.logSuspiciousFileUpload(filename, "Invalid MIME type: " + mimeType);
            throw new BadRequestException("Invalid file type");
        }

        // Validate extension matches MIME type
        if (!validateMimeTypeMatchesExtension(extension, mimeType)) {
            auditLogService.logSuspiciousFileUpload(filename, "MIME type mismatch");
            throw new BadRequestException("File extension does not match content type");
        }
    }

    private void checkForMaliciousContent(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[8];
            int bytesRead = is.read(header);

            if (bytesRead > 0) {
                // Check for executable signatures
                if (startsWith(header, DANGEROUS_SIGNATURES.get("exe"))) {
                    auditLogService.logSuspiciousFileUpload(file.getOriginalFilename(),
                            "Executable signature detected");
                    throw new BadRequestException("Executable files are not allowed");
                }

                if (startsWith(header, DANGEROUS_SIGNATURES.get("elf"))) {
                    auditLogService.logSuspiciousFileUpload(file.getOriginalFilename(), "ELF binary detected");
                    throw new BadRequestException("Binary files are not allowed");
                }
            }

            // In production, you would integrate with antivirus service here
            // scanWithAntivirus(file);

        } catch (IOException e) {
            log.error("Error checking file content: {}", e.getMessage());
            throw new BadRequestException("Could not validate file content");
        }
    }

    private boolean startsWith(byte[] content, byte[] signature) {
        if (signature == null || content.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (content[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private boolean validateMimeTypeMatchesExtension(String extension, String mimeType) {
        Map<String, Set<String>> extensionToMime = Map.ofEntries(
                Map.entry("pdf", Set.of("application/pdf")),
                Map.entry("doc", Set.of("application/msword")),
                Map.entry("docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document")),
                Map.entry("xls", Set.of("application/vnd.ms-excel")),
                Map.entry("xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")),
                Map.entry("jpg", Set.of("image/jpeg")),
                Map.entry("jpeg", Set.of("image/jpeg")),
                Map.entry("png", Set.of("image/png")),
                Map.entry("gif", Set.of("image/gif")),
                Map.entry("txt", Set.of("text/plain")),
                Map.entry("csv", Set.of("text/csv", "text/plain")));

        Set<String> allowedMimes = extensionToMime.get(extension);
        return allowedMimes != null && allowedMimes.contains(mimeType);
    }

    // ====================== STORAGE METHODS ======================

    private String generateSecureFilename(String originalFilename) {
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uuid = UUID.randomUUID().toString();
        return uuid + extension.toLowerCase();
    }

    private String generateStoragePath(Long companyId, Document.DocumentType type) {
        return String.format("company_%d/%s/%d/%d",
                companyId,
                type.name().toLowerCase(),
                LocalDateTime.now().getYear(),
                LocalDateTime.now().getMonthValue());
    }

    private String calculateFileHash(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(file.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            log.error("Failed to calculate file hash: {}", e.getMessage());
            return null;
        }
    }

    private String generateSignature(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(signingKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);
            byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hmacBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    public static class DocumentDownloadResult {
        private byte[] content;
        private String filename;
        private String mimeType;

        public byte[] getContent() {
            return content;
        }

        public String getFilename() {
            return filename;
        }

        public String getMimeType() {
            return mimeType;
        }

        public static DocumentDownloadResultBuilder builder() {
            return new DocumentDownloadResultBuilder();
        }

        public static class DocumentDownloadResultBuilder {
            private DocumentDownloadResult result = new DocumentDownloadResult();

            public DocumentDownloadResultBuilder content(byte[] c) {
                result.content = c;
                return this;
            }

            public DocumentDownloadResultBuilder filename(String n) {
                result.filename = n;
                return this;
            }

            public DocumentDownloadResultBuilder mimeType(String m) {
                result.mimeType = m;
                return this;
            }

            public DocumentDownloadResult build() {
                return result;
            }
        }
    }
}
