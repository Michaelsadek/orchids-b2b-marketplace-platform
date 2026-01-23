package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.CompanyDocument;
import com.teleport.marketplace.entity.CompanyDocument.DocumentStatus;
import com.teleport.marketplace.entity.CompanyDocument.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for CompanyDocument entity.
 */
@Repository
public interface CompanyDocumentRepository extends JpaRepository<CompanyDocument, Long> {

        List<CompanyDocument> findByCompanyId(Long companyId);

        List<CompanyDocument> findByCompanyIdAndStatus(Long companyId, DocumentStatus status);

        List<CompanyDocument> findByCompanyIdAndDocumentType(Long companyId, DocumentType documentType);

        Optional<CompanyDocument> findByCompanyIdAndDocumentTypeAndStatusIn(
                        Long companyId,
                        DocumentType documentType,
                        List<DocumentStatus> statuses);

        @Query("SELECT cd FROM CompanyDocument cd WHERE cd.company.id = :companyId " +
                        "AND cd.status = 'VERIFIED' AND cd.isMandatory = true")
        List<CompanyDocument> findVerifiedMandatoryDocuments(@Param("companyId") Long companyId);

        @Query("SELECT COUNT(cd) FROM CompanyDocument cd WHERE cd.company.id = :companyId " +
                        "AND cd.status = 'VERIFIED' AND cd.isMandatory = true")
        long countVerifiedMandatoryDocuments(@Param("companyId") Long companyId);

        @Query("SELECT cd FROM CompanyDocument cd WHERE cd.status = 'PENDING' ORDER BY cd.createdAt ASC")
        List<CompanyDocument> findPendingDocumentsForReview();

        List<CompanyDocument> findByStatusOrderByCreatedAtAsc(DocumentStatus status);

        boolean existsByCompanyIdAndDocumentTypeAndStatus(
                        Long companyId,
                        DocumentType documentType,
                        DocumentStatus status);

        long countByStatus(DocumentStatus status);
}
