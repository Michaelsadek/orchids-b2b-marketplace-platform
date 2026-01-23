package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.OrderDocument;
import com.teleport.marketplace.entity.OrderDocument.DocumentStatus;
import com.teleport.marketplace.entity.OrderDocument.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for OrderDocument entity.
 */
@Repository
public interface OrderDocumentRepository extends JpaRepository<OrderDocument, Long> {

        List<OrderDocument> findByOrderId(Long orderId);

        List<OrderDocument> findByOrderIdAndIsMandatory(Long orderId, boolean isMandatory);

        List<OrderDocument> findByOrderIdAndStatus(Long orderId, DocumentStatus status);

        Optional<OrderDocument> findByOrderIdAndDocumentType(Long orderId, DocumentType documentType);

        @Query("SELECT od FROM OrderDocument od WHERE od.order.id = :orderId " +
                        "AND od.isMandatory = true AND od.status != 'VERIFIED'")
        List<OrderDocument> findIncompleteRequiredDocuments(@Param("orderId") Long orderId);

        @Query("SELECT COUNT(od) FROM OrderDocument od WHERE od.order.id = :orderId " +
                        "AND od.isMandatory = true AND od.status = 'VERIFIED'")
        long countVerifiedMandatoryDocuments(@Param("orderId") Long orderId);

        @Query("SELECT COUNT(od) FROM OrderDocument od WHERE od.order.id = :orderId " +
                        "AND od.isMandatory = true")
        long countMandatoryDocuments(@Param("orderId") Long orderId);

        @Query("SELECT od FROM OrderDocument od WHERE od.isReusable = true " +
                        "AND od.status = 'VERIFIED' AND od.documentType = :docType " +
                        "AND od.order.buyer.id = :userId")
        List<OrderDocument> findReusableDocumentsForUser(
                        @Param("userId") Long userId,
                        @Param("docType") DocumentType docType);

        boolean existsByOrderIdAndDocumentTypeAndStatus(
                        Long orderId,
                        DocumentType documentType,
                        DocumentStatus status);

        long countByStatus(DocumentStatus status);
}
