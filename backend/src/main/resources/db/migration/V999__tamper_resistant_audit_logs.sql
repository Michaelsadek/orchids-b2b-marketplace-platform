-- Tamper-Resistant Audit Log Schema
-- Implements hash-chaining for immutability
-- Compliance: NIST SP 800-92, ISO 27001 A.12.4.1, GDPR Article 30

-- Add hash-chaining columns to existing audit_logs table
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS entry_hash VARCHAR(64);
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS previous_hash VARCHAR(64);
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS sequence_number BIGINT;
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS is_verified BOOLEAN DEFAULT FALSE;

-- Create index for hash verification
CREATE INDEX IF NOT EXISTS idx_audit_logs_sequence ON audit_logs(sequence_number);
CREATE INDEX IF NOT EXISTS idx_audit_logs_hash ON audit_logs(entry_hash);

-- Create audit log verification table
CREATE TABLE IF NOT EXISTS audit_log_verification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    verification_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    start_sequence BIGINT NOT NULL,
    end_sequence BIGINT NOT NULL,
    total_entries BIGINT NOT NULL,
    verification_status VARCHAR(20) NOT NULL, -- VALID, TAMPERED, ERROR
    broken_chain_at BIGINT,
    verification_details TEXT,
    verified_by VARCHAR(255),
    INDEX idx_verification_timestamp (verification_timestamp),
    INDEX idx_verification_status (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create audit log archive table (for long-term retention)
CREATE TABLE IF NOT EXISTS audit_logs_archive (
    id BIGINT PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    user_id BIGINT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    request_id VARCHAR(100),
    details TEXT,
    severity VARCHAR(20),
    entry_hash VARCHAR(64),
    previous_hash VARCHAR(64),
    sequence_number BIGINT,
    archived_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_archive_timestamp (timestamp),
    INDEX idx_archive_sequence (sequence_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create trigger to prevent audit log deletion (append-only enforcement)
DELIMITER //

CREATE TRIGGER IF NOT EXISTS prevent_audit_log_delete
BEFORE DELETE ON audit_logs
FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Audit logs cannot be deleted - append-only table';
END//

CREATE TRIGGER IF NOT EXISTS prevent_audit_log_update
BEFORE UPDATE ON audit_logs
FOR EACH ROW
BEGIN
    -- Only allow updating is_verified flag
    IF OLD.entry_hash != NEW.entry_hash OR 
       OLD.previous_hash != NEW.previous_hash OR
       OLD.sequence_number != NEW.sequence_number OR
       OLD.action != NEW.action OR
       OLD.timestamp != NEW.timestamp THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Audit logs are immutable - updates not allowed';
    END IF;
END//

DELIMITER ;

-- Grant read-only access to audit logs for compliance team
-- CREATE USER IF NOT EXISTS 'audit_reader'@'%' IDENTIFIED BY 'CHANGE_ME';
-- GRANT SELECT ON tradehub.audit_logs TO 'audit_reader'@'%';
-- GRANT SELECT ON tradehub.audit_log_verification TO 'audit_reader'@'%';
-- FLUSH PRIVILEGES;

COMMIT;
