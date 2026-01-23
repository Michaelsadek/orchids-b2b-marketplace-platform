package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.VerificationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VerificationDocumentRepository extends JpaRepository<VerificationDocument, Long> {
    
    List<VerificationDocument> findByEntityTypeAndEntityId(
            VerificationDocument.EntityType entityType, Long entityId);
    
    List<VerificationDocument> findByEntityTypeAndEntityIdAndDocumentType(
            VerificationDocument.EntityType entityType, 
            Long entityId, 
            VerificationDocument.DocumentType documentType);
    
    List<VerificationDocument> findByEntityTypeAndEntityIdAndStatus(
            VerificationDocument.EntityType entityType, 
            Long entityId, 
            VerificationDocument.DocumentStatus status);
    
    boolean existsByEntityTypeAndEntityIdAndDocumentTypeAndStatus(
            VerificationDocument.EntityType entityType,
            Long entityId,
            VerificationDocument.DocumentType documentType,
            VerificationDocument.DocumentStatus status);
}
