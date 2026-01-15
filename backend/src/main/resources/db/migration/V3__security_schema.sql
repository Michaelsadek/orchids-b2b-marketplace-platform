-- Security & Compliance Database Schema Extension
-- B2B Import-Export-Shipping Platform

-- Audit Logs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    user_id BIGINT,
    user_email VARCHAR(100),
    company_id BIGINT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    details TEXT,
    old_value TEXT,
    new_value TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    request_id VARCHAR(50),
    session_id VARCHAR(100),
    is_successful BOOLEAN DEFAULT TRUE,
    failure_reason VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_timestamp (timestamp),
    INDEX idx_audit_ip (ip_address)
);

-- Security Events Table
CREATE TABLE IF NOT EXISTS security_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    ip_address VARCHAR(50),
    user_email VARCHAR(100),
    user_id BIGINT,
    user_agent VARCHAR(500),
    request_path VARCHAR(500),
    request_method VARCHAR(10),
    description TEXT,
    additional_data TEXT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_resolved BOOLEAN DEFAULT FALSE,
    resolved_by BIGINT,
    resolved_at TIMESTAMP,
    resolution_notes VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (resolved_by) REFERENCES users(id),
    INDEX idx_security_ip (ip_address),
    INDEX idx_security_event (event_type),
    INDEX idx_security_timestamp (timestamp),
    INDEX idx_security_severity (severity),
    INDEX idx_security_unresolved (is_resolved, severity)
);

-- User Sessions Table (for session tracking)
CREATE TABLE IF NOT EXISTS user_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    session_token VARCHAR(255) NOT NULL UNIQUE,
    device_info VARCHAR(500),
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    revoked_at TIMESTAMP,
    revoked_reason VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_session_user (user_id),
    INDEX idx_session_token (session_token),
    INDEX idx_session_active (is_active, expires_at)
);

-- Consent Logs Table (GDPR)
CREATE TABLE IF NOT EXISTS consent_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    consent_type VARCHAR(50) NOT NULL,
    consented BOOLEAN NOT NULL,
    consent_version VARCHAR(20),
    ip_address VARCHAR(50),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_consent_user (user_id),
    INDEX idx_consent_type (consent_type)
);

-- Data Deletion Requests (GDPR)
CREATE TABLE IF NOT EXISTS data_deletion_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reason TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    processed_at TIMESTAMP,
    processed_by BIGINT,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (processed_by) REFERENCES users(id),
    INDEX idx_deletion_status (status),
    INDEX idx_deletion_user (user_id)
);

-- Blocked IPs Table
CREATE TABLE IF NOT EXISTS blocked_ips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ip_address VARCHAR(50) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    blocked_until TIMESTAMP,
    is_permanent BOOLEAN DEFAULT FALSE,
    blocked_by BIGINT,
    unblocked_at TIMESTAMP,
    unblocked_by BIGINT,
    FOREIGN KEY (blocked_by) REFERENCES users(id),
    FOREIGN KEY (unblocked_by) REFERENCES users(id),
    INDEX idx_blocked_ip (ip_address),
    INDEX idx_blocked_active (blocked_until, is_permanent)
);

-- Login Attempts (for brute force protection)
CREATE TABLE IF NOT EXISTS login_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    ip_address VARCHAR(50) NOT NULL,
    success BOOLEAN NOT NULL,
    attempt_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    failure_reason VARCHAR(100),
    INDEX idx_login_email (email, attempt_time),
    INDEX idx_login_ip (ip_address, attempt_time)
);

-- Document Access Logs
CREATE TABLE IF NOT EXISTS document_access_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    access_type VARCHAR(30) NOT NULL,
    ip_address VARCHAR(50),
    access_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    was_successful BOOLEAN DEFAULT TRUE,
    denial_reason VARCHAR(255),
    FOREIGN KEY (document_id) REFERENCES documents(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_doc_access_document (document_id),
    INDEX idx_doc_access_user (user_id),
    INDEX idx_doc_access_time (access_time)
);

-- API Rate Limit Tracking (optional - can also be in-memory)
CREATE TABLE IF NOT EXISTS rate_limit_buckets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifier VARCHAR(100) NOT NULL,
    bucket_type VARCHAR(30) NOT NULL,
    request_count INT DEFAULT 0,
    window_start TIMESTAMP NOT NULL,
    window_end TIMESTAMP NOT NULL,
    INDEX idx_rate_limit_identifier (identifier, bucket_type),
    INDEX idx_rate_limit_window (window_end)
);

-- Add security-related columns to existing users table
ALTER TABLE users ADD COLUMN IF NOT EXISTS failed_login_attempts INT DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS locked_until TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_changed_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(50) NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS terms_accepted_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS privacy_accepted_at TIMESTAMP NULL;

-- Add columns for encrypted sensitive data tracking
ALTER TABLE companies ADD COLUMN IF NOT EXISTS tax_id_hash VARCHAR(64) NULL;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS license_number_encrypted TEXT NULL;

-- Create views for security monitoring
CREATE OR REPLACE VIEW v_recent_security_events AS
SELECT 
    se.id,
    se.event_type,
    se.severity,
    se.ip_address,
    se.user_email,
    se.description,
    se.timestamp,
    se.is_resolved
FROM security_events se
WHERE se.timestamp >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
ORDER BY se.timestamp DESC;

CREATE OR REPLACE VIEW v_failed_logins_summary AS
SELECT 
    email,
    ip_address,
    COUNT(*) as attempt_count,
    MAX(attempt_time) as last_attempt
FROM login_attempts
WHERE success = FALSE 
  AND attempt_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
GROUP BY email, ip_address
HAVING COUNT(*) >= 3;

-- Stored procedure for cleaning up old audit logs
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS cleanup_old_audit_logs(IN days_to_keep INT)
BEGIN
    DELETE FROM audit_logs 
    WHERE timestamp < DATE_SUB(NOW(), INTERVAL days_to_keep DAY);
    
    DELETE FROM login_attempts 
    WHERE attempt_time < DATE_SUB(NOW(), INTERVAL 30 DAY);
    
    DELETE FROM rate_limit_buckets 
    WHERE window_end < DATE_SUB(NOW(), INTERVAL 1 DAY);
END //
DELIMITER ;
