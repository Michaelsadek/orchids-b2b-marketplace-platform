package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.Document;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findAllByOwner(User owner);
    List<Document> findAllByStatus(Document.DocumentStatus status);
}
