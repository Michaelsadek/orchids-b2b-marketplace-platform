package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bulk_upload_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkUploadLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "upload_type", nullable = false)
    private UploadType uploadType;
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_url")
    private String fileUrl;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "total_rows")
    private Integer totalRows;
    
    @Column(name = "successful_rows")
    private Integer successfulRows;
    
    @Column(name = "failed_rows")
    private Integer failedRows;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UploadStatus status;
    
    @Column(name = "error_log", columnDefinition = "TEXT")
    private String errorLog;
    
    @Column(name = "error_file_url")
    private String errorFileUrl;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public enum UploadType {
        PRODUCTS,
        RFQ,
        SHIPPING_ROUTES,
        PRICING,
        COMPLIANCE_RULES
    }
    
    public enum UploadStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        COMPLETED_WITH_ERRORS,
        FAILED
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) status = UploadStatus.PENDING;
        if (successfulRows == null) successfulRows = 0;
        if (failedRows == null) failedRows = 0;
    }
}
