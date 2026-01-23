package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.VerificationDocument;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.repository.VerificationDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentUploadService {

    private final VerificationDocumentRepository documentRepository;

    @Value("${app.upload.path:uploads}")
    private String uploadPath;

    @Value("${app.upload.max-size:10485760}")
    private long maxFileSize;

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "image/jpeg",
        "image/png",
        "image/gif",
        "image/webp",
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final Map<String, byte[]> MAGIC_NUMBERS = Map.of(
        "image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},
        "image/png", new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47},
        "application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46},
        "image/gif", new byte[]{0x47, 0x49, 0x46, 0x38}
    );

    @Transactional
    public VerificationDocument uploadDocument(
            MultipartFile file,
            VerificationDocument.DocumentType documentType,
            VerificationDocument.EntityType entityType,
            Long entityId,
            User uploadedBy) throws IOException {
        
        validateFile(file);
        
        String mimeType = detectMimeType(file);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new BadRequestException("Invalid file type. Allowed: JPEG, PNG, GIF, WebP, PDF, DOC, DOCX");
        }

        String checksum = calculateChecksum(file.getBytes());

        String fileName = generateSecureFileName(file.getOriginalFilename());
        String relativePath = String.format("%s/%s/%d/%s", 
            entityType.name().toLowerCase(), 
            documentType.name().toLowerCase(),
            entityId,
            fileName);
        
        Path fullPath = Paths.get(uploadPath, relativePath);
        Files.createDirectories(fullPath.getParent());
        Files.write(fullPath, file.getBytes());

        VerificationDocument document = VerificationDocument.builder()
                .documentType(documentType)
                .entityType(entityType)
                .entityId(entityId)
                .fileName(file.getOriginalFilename())
                .fileUrl(relativePath)
                .fileSize(file.getSize())
                .mimeType(mimeType)
                .checksum(checksum)
                .status(VerificationDocument.DocumentStatus.PENDING)
                .uploadedBy(uploadedBy)
                .isPrimary(true)
                .build();

        document = documentRepository.save(document);
        log.info("Document uploaded: {} for {} {}", documentType, entityType, entityId);
        return document;
    }

    @Transactional
    public VerificationDocument reviewDocument(Long documentId, User reviewer, 
            VerificationDocument.DocumentStatus status, String rejectionReason) {
        VerificationDocument document = documentRepository.findById(documentId)
                .orElseThrow(() -> new BadRequestException("Document not found"));
        
        document.setStatus(status);
        document.setReviewedBy(reviewer);
        document.setReviewedAt(LocalDateTime.now());
        if (status == VerificationDocument.DocumentStatus.REJECTED) {
            document.setRejectionReason(rejectionReason);
        }
        
        return documentRepository.save(document);
    }

    public List<VerificationDocument> getDocuments(VerificationDocument.EntityType entityType, Long entityId) {
        return documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<VerificationDocument> getPendingDocuments(VerificationDocument.EntityType entityType, Long entityId) {
        return documentRepository.findByEntityTypeAndEntityIdAndStatus(
                entityType, entityId, VerificationDocument.DocumentStatus.PENDING);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is required");
        }
        if (file.getSize() > maxFileSize) {
            throw new BadRequestException("File size exceeds maximum allowed size of " + (maxFileSize / 1024 / 1024) + "MB");
        }
        if (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new BadRequestException("File name is required");
        }
    }

    private String detectMimeType(MultipartFile file) throws IOException {
        byte[] fileBytes = file.getBytes();
        
        for (Map.Entry<String, byte[]> entry : MAGIC_NUMBERS.entrySet()) {
            byte[] magic = entry.getValue();
            if (fileBytes.length >= magic.length) {
                boolean match = true;
                for (int i = 0; i < magic.length; i++) {
                    if (fileBytes[i] != magic[i]) {
                        match = false;
                        break;
                    }
                }
                if (match) {
                    return entry.getKey();
                }
            }
        }
        
        String contentType = file.getContentType();
        if (contentType != null && ALLOWED_MIME_TYPES.contains(contentType)) {
            return contentType;
        }
        
        throw new BadRequestException("Unable to determine file type or file type not allowed");
    }

    private String calculateChecksum(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Error calculating checksum", e);
            return null;
        }
    }

    private String generateSecureFileName(String originalFileName) {
        String extension = "";
        int dotIndex = originalFileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalFileName.substring(dotIndex);
        }
        return UUID.randomUUID().toString() + extension;
    }
}
