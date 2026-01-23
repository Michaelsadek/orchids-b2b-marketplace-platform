-- ============================================================
-- POST-GA SECURITY ENHANCEMENTS MIGRATION
-- Version: 7.0.0
-- Date: 2026-01-21
-- 
-- Implements:
-- - Multi-Factor Authentication (MFA) - NIST SP 800-63B
-- - Virus/Malware Scanning Tracking - OWASP File Upload Security
-- - Beneficial Owners (FATF CDD) - if not exists
-- - Trust Scores consolidated table
-- - Escrow Approvals dual-control
-- 
-- Compliance: GDPR Art. 32, ISO 27001, OWASP ASVS L2
-- ============================================================

-- ============================================================
-- 1. MULTI-FACTOR AUTHENTICATION (NIST SP 800-63B)
-- ============================================================

CREATE TABLE IF NOT EXISTS user_mfa_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    
    -- TOTP Settings (RFC 6238)
    mfa_enabled BOOLEAN DEFAULT FALSE,
    totp_secret VARCHAR(255), -- Encrypted TOTP secret
    totp_algorithm VARCHAR(10) DEFAULT 'SHA1',
    totp_digits INT DEFAULT 6,
    totp_period INT DEFAULT 30,
    
    -- Enforcement
    mfa_required BOOLEAN DEFAULT FALSE, -- Admin can force MFA
    mfa_enforced_at TIMESTAMP NULL,
    mfa_enforced_by BIGINT,
    
    -- Verification tracking
    last_verified_at TIMESTAMP NULL,
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMP NULL,
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (mfa_enforced_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_mfa_user (user_id),
    INDEX idx_mfa_enabled (mfa_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- MFA Recovery Codes (One-time use backup codes)
CREATE TABLE IF NOT EXISTS mfa_recovery_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    code_hash VARCHAR(64) NOT NULL, -- SHA-256 hashed recovery code
    is_used BOOLEAN DEFAULT FALSE,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_recovery_user (user_id),
    INDEX idx_recovery_used (is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- MFA Verification Events (Audit trail)
CREATE TABLE IF NOT EXISTS mfa_verification_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    verification_type ENUM('TOTP', 'RECOVERY_CODE', 'ADMIN_BYPASS') NOT NULL,
    success BOOLEAN NOT NULL,
    ip_address VARCHAR(45),
    user_agent TEXT,
    failure_reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_mfa_event_user (user_id),
    INDEX idx_mfa_event_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. VIRUS/MALWARE SCANNING (OWASP File Upload Security)
-- ============================================================

CREATE TABLE IF NOT EXISTS file_scan_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- File identification
    file_id BIGINT, -- Reference to stored file
    file_hash VARCHAR(64) NOT NULL, -- SHA-256 of file content
    original_filename VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100),
    
    -- Scan details
    scan_engine VARCHAR(50) NOT NULL, -- 'CLAMAV', 'VIRUSTOTAL', 'CLOUD_PROVIDER'
    scan_engine_version VARCHAR(50),
    signature_version VARCHAR(100),
    
    -- Results
    scan_status ENUM('PENDING', 'SCANNING', 'CLEAN', 'INFECTED', 'ERROR', 'TIMEOUT') DEFAULT 'PENDING',
    threat_name VARCHAR(255), -- Name of detected threat if any
    threat_category VARCHAR(100), -- 'VIRUS', 'TROJAN', 'MALWARE', 'RANSOMWARE', etc.
    threat_severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'),
    
    -- Metadata
    scan_started_at TIMESTAMP NULL,
    scan_completed_at TIMESTAMP NULL,
    scan_duration_ms INT,
    
    -- Action taken
    quarantined BOOLEAN DEFAULT FALSE,
    quarantine_path VARCHAR(500),
    deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    
    -- Audit
    uploaded_by BIGINT,
    upload_context VARCHAR(100), -- 'KYC', 'KYB', 'ORDER_DOCUMENT', 'COMPANY_DOCUMENT'
    context_id BIGINT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_scan_status (scan_status),
    INDEX idx_scan_file_hash (file_hash),
    INDEX idx_scan_context (upload_context, context_id),
    INDEX idx_scan_pending (scan_status, created_at),
    INDEX idx_scan_threats (threat_severity, scan_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scan Engine Configuration
CREATE TABLE IF NOT EXISTS scan_engine_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    engine_name VARCHAR(50) NOT NULL UNIQUE,
    engine_type ENUM('LOCAL', 'API', 'CLOUD') NOT NULL,
    endpoint_url VARCHAR(500),
    api_key_encrypted VARCHAR(500), -- Encrypted API key
    is_enabled BOOLEAN DEFAULT TRUE,
    is_primary BOOLEAN DEFAULT FALSE,
    timeout_seconds INT DEFAULT 120,
    max_file_size_mb INT DEFAULT 100,
    
    -- Health monitoring
    last_health_check TIMESTAMP NULL,
    last_health_status VARCHAR(20), -- 'HEALTHY', 'DEGRADED', 'UNAVAILABLE'
    consecutive_failures INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_scan_engine_enabled (is_enabled, is_primary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert default ClamAV configuration
INSERT INTO scan_engine_config (engine_name, engine_type, endpoint_url, is_enabled, is_primary, timeout_seconds, max_file_size_mb)
VALUES ('CLAMAV', 'LOCAL', 'localhost:3310', TRUE, TRUE, 120, 100)
ON DUPLICATE KEY UPDATE engine_name = engine_name;

-- ============================================================
-- 3. BENEFICIAL OWNERS (FATF Recommendation 10/24)
-- ============================================================

CREATE TABLE IF NOT EXISTS beneficial_owners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    
    -- Identity (PII - encrypted)
    full_name VARCHAR(255) NOT NULL,
    nationality VARCHAR(100) NOT NULL,
    passport_number VARCHAR(500), -- Encrypted
    passport_number_hash VARCHAR(64), -- For searching
    date_of_birth DATE,
    
    -- Ownership
    ownership_percentage DECIMAL(5,2) NOT NULL,
    is_ultimate_beneficial_owner BOOLEAN DEFAULT TRUE,
    
    -- PEP Screening (Politically Exposed Person)
    is_pep BOOLEAN DEFAULT FALSE,
    pep_position VARCHAR(255),
    pep_screening_date DATE,
    pep_screening_result VARCHAR(50),
    
    -- Sanctions Screening
    sanctions_screened BOOLEAN DEFAULT FALSE,
    sanctions_screening_date DATE,
    sanctions_screening_result VARCHAR(50),
    sanctions_match_details TEXT,
    
    -- Verification
    verification_status ENUM('PENDING', 'VERIFIED', 'REJECTED', 'EXPIRED') DEFAULT 'PENDING',
    verified_by BIGINT,
    verified_at TIMESTAMP NULL,
    
    -- Documents
    id_document_file_id BIGINT,
    id_document_verified BOOLEAN DEFAULT FALSE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_bo_company (company_id),
    INDEX idx_bo_verification (verification_status),
    INDEX idx_bo_pep (is_pep),
    INDEX idx_bo_passport_hash (passport_number_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. TRUST SCORES (Consolidated)
-- ============================================================

CREATE TABLE IF NOT EXISTS trust_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL UNIQUE,
    
    -- Component Scores (0-100)
    overall_score DECIMAL(5,2) DEFAULT 0.00,
    transaction_score DECIMAL(5,2) DEFAULT 0.00,
    compliance_score DECIMAL(5,2) DEFAULT 0.00,
    review_score DECIMAL(5,2) DEFAULT 0.00,
    dispute_score DECIMAL(5,2) DEFAULT 0.00,
    
    -- Transaction Metrics
    completed_transactions INT DEFAULT 0,
    total_transactions INT DEFAULT 0,
    
    -- Document Metrics
    documents_verified INT DEFAULT 0,
    total_documents INT DEFAULT 0,
    
    -- Review Metrics
    positive_reviews INT DEFAULT 0,
    total_reviews INT DEFAULT 0,
    
    -- Dispute Metrics
    disputes_lost INT DEFAULT 0,
    total_disputes INT DEFAULT 0,
    
    -- Admin Override
    admin_override BOOLEAN DEFAULT FALSE,
    admin_override_score DECIMAL(5,2),
    admin_override_reason TEXT,
    admin_override_by BIGINT,
    admin_override_at TIMESTAMP NULL,
    
    -- Calculation tracking
    last_calculated_at TIMESTAMP NULL,
    calculation_version VARCHAR(20) DEFAULT '1.0',
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (admin_override_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_trust_company (company_id),
    INDEX idx_trust_overall (overall_score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. ESCROW APPROVALS (Dual Control - SOX/Enterprise)
-- ============================================================

CREATE TABLE IF NOT EXISTS escrow_approvals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT NOT NULL,
    milestone_id BIGINT,
    approver_id BIGINT NOT NULL,
    
    -- Approval details
    action ENUM('APPROVE', 'REJECT') NOT NULL,
    approval_role ENUM('BUYER', 'SELLER', 'ADMIN', 'COMPLIANCE_OFFICER') NOT NULL,
    
    -- Dual control tracking
    is_first_approval BOOLEAN DEFAULT TRUE,
    requires_second_approval BOOLEAN DEFAULT FALSE,
    second_approver_id BIGINT,
    second_approval_at TIMESTAMP NULL,
    
    -- Context
    comments TEXT,
    ip_address VARCHAR(45),
    mfa_verified BOOLEAN DEFAULT FALSE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (escrow_id) REFERENCES escrow_payments(id) ON DELETE CASCADE,
    FOREIGN KEY (milestone_id) REFERENCES payment_milestones(id) ON DELETE SET NULL,
    FOREIGN KEY (approver_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (second_approver_id) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_escrow_approval_escrow (escrow_id),
    INDEX idx_escrow_approval_milestone (milestone_id),
    INDEX idx_escrow_approval_pending (requires_second_approval, second_approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. GENERATED DOCUMENTS TRACKING (PDF Generation Audit)
-- ============================================================

ALTER TABLE generated_documents 
ADD COLUMN IF NOT EXISTS document_hash VARCHAR(64), -- SHA-256 of generated PDF
ADD COLUMN IF NOT EXISTS generation_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS source_company_id BIGINT,
ADD COLUMN IF NOT EXISTS is_verified_source BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS pdf_read_only BOOLEAN DEFAULT TRUE,
ADD COLUMN IF NOT EXISTS audit_logged BOOLEAN DEFAULT FALSE;

-- ============================================================
-- 7. ADD MFA FIELDS TO USERS TABLE
-- ============================================================

ALTER TABLE users
ADD COLUMN IF NOT EXISTS mfa_enabled BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS mfa_required BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS last_mfa_verified_at TIMESTAMP NULL;

-- ============================================================
-- 8. ROLE-BASED MFA ENFORCEMENT
-- ============================================================

-- Roles that REQUIRE MFA
CREATE TABLE IF NOT EXISTS mfa_required_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    enforcement_date DATE NOT NULL,
    grace_period_days INT DEFAULT 7,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert mandatory MFA roles
INSERT INTO mfa_required_roles (role_name, enforcement_date, grace_period_days) VALUES
('ADMIN', CURDATE(), 0),
('COMPLIANCE_OFFICER', CURDATE(), 0)
ON DUPLICATE KEY UPDATE role_name = role_name;

-- ============================================================
-- 9. DOCUMENT ACCESS LOG ENHANCEMENTS (GDPR Art. 30)
-- ============================================================

ALTER TABLE document_access_log
ADD COLUMN IF NOT EXISTS mfa_verified BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS session_id VARCHAR(100),
ADD COLUMN IF NOT EXISTS action_result ENUM('SUCCESS', 'DENIED', 'ERROR') DEFAULT 'SUCCESS';

-- ============================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================

-- Composite indexes for common security queries
CREATE INDEX IF NOT EXISTS idx_mfa_events_recent ON mfa_verification_events(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_file_scans_recent ON file_scan_results(scan_status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_bo_company_verified ON beneficial_owners(company_id, verification_status);

-- ============================================================
-- TRIGGERS FOR AUDIT ENFORCEMENT
-- ============================================================

-- Trigger to enforce append-only on MFA verification events
DELIMITER //
CREATE TRIGGER IF NOT EXISTS prevent_mfa_event_delete
BEFORE DELETE ON mfa_verification_events
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'MFA verification events cannot be deleted - append-only audit table';
END//

CREATE TRIGGER IF NOT EXISTS prevent_mfa_event_update
BEFORE UPDATE ON mfa_verification_events
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'MFA verification events are immutable - updates not allowed';
END//
DELIMITER ;

COMMIT;
