package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.BulkUploadLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkUploadLogRepository extends JpaRepository<BulkUploadLog, Long> {
    
    List<BulkUploadLog> findByUploadedByIdOrderByCreatedAtDesc(Long userId);
    
    List<BulkUploadLog> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
    
    Page<BulkUploadLog> findByUploadType(BulkUploadLog.UploadType uploadType, Pageable pageable);
    
    Page<BulkUploadLog> findByStatus(BulkUploadLog.UploadStatus status, Pageable pageable);
    
    List<BulkUploadLog> findByStatusIn(List<BulkUploadLog.UploadStatus> statuses);
}
