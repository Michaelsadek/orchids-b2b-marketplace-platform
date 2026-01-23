package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.Document;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@SuppressWarnings({"unused", "null"})
@Service
public class DocumentService {
    @Autowired
    private DocumentRepository documentRepository;

    private final String uploadDir = "uploads/documents";

    public Document uploadDocument(User owner, MultipartFile file, Document.DocumentType docType) throws IOException {
        validateMimeType(file);

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path path = Paths.get(uploadDir, fileName);
        Files.createDirectories(path.getParent());
        Files.copy(file.getInputStream(), path);

        Document document = Document.builder()
                .owner(owner)
                .fileName(file.getOriginalFilename())
                .filePath(path.toString())
                .mimeType(file.getContentType())
                .docType(docType)
                .status(Document.DocumentStatus.PENDING)
                .build();

        return documentRepository.save(document);
    }

    private void validateMimeType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("application/pdf") && 
            !contentType.equals("image/jpeg") && !contentType.equals("image/png"))) {
            throw new IllegalArgumentException("Invalid file type. Only PDF, JPEG, and PNG are allowed.");
        }
    }

    public void verifyDocument(Long documentId, boolean approved, String notes) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        
        document.setStatus(approved ? Document.DocumentStatus.VERIFIED : Document.DocumentStatus.REJECTED);
        document.setReviewer_notes(notes);
        document.setVerifiedAt(java.time.LocalDateTime.now());
        documentRepository.save(document);
    }
}
