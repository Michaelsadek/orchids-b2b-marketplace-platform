-- KYC/KYB Anti-Fraud & Verification Schema
-- B2B Import-Export-Shipping Platform
-- Compliant with FATF standards and enterprise B2B practices

-- Update Role enum in users table
ALTER TABLE users ADD COLUMN IF NOT EXISTS user_type VARCHAR(30) DEFAULT 'COMPANY_USER';
ALTER TABLE users ADD COLUMN IF NOT EXISTS kyc_status VARCHAR(30) DEFAULT 'NOT_STARTED';
ALTER TABLE users ADD COLUMN IF NOT EXISTS kyc_submitted_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS kyc_verified_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS kyc_rejected_at TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS kyc_rejection_reason TEXT NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS risk_score INT DEFAULT 0;
ALTER TABLE users ADD COLUMN IF NOT EXISTS risk_level VARCHAR(20) DEFAULT 'UNKNOWN';

-- KYC Verification Records (for Assisted Traders - individuals)
CREATE TABLE IF NOT EXISTS kyc_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    government_id_type VARCHAR(50),
    government_id_number_hash VARCHAR(64),
    government_id_country VARCHAR(50),
    government_id_expiry DATE,
    government_id_url VARCHAR(500),
    selfie_url VARCHAR(500),
    selfie_verified BOOLEAN DEFAULT FALSE,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(50),
    address_proof_type VARCHAR(50),
    address_proof_url VARCHAR(500),
    bank_account_holder VARCHAR(255),
    bank_account_number_hash VARCHAR(64),
    bank_name VARCHAR(100),
    bank_country VARCHAR(50),
    bank_proof_url VARCHAR(500),
    trade_intent_declaration TEXT,
    trade_intent_categories TEXT,
    estimated_monthly_volume VARCHAR(50),
    source_of_funds VARCHAR(100),
    risk_score INT DEFAULT 0,
    risk_factors TEXT,
    verification_notes TEXT,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    submitted_at TIMESTAMP,
    expires_at DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_kyc_user (user_id),
    INDEX idx_kyc_status (status),
    INDEX idx_kyc_risk (risk_score)
);

-- KYB Verification Records (for Companies)
CREATE TABLE IF NOT EXISTS kyb_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    business_registration_number VARCHAR(100),
    business_registration_number_hash VARCHAR(64),
    business_registration_country VARCHAR(50),
    business_registration_date DATE,
    business_registration_url VARCHAR(500),
    tax_certificate_number VARCHAR(100),
    tax_certificate_number_hash VARCHAR(64),
    tax_certificate_url VARCHAR(500),
    vat_number VARCHAR(50),
    vat_certificate_url VARCHAR(500),
    import_export_license_number VARCHAR(100),
    import_export_license_url VARCHAR(500),
    import_export_license_expiry DATE,
    company_address_line1 VARCHAR(255),
    company_address_line2 VARCHAR(255),
    company_city VARCHAR(100),
    company_state VARCHAR(100),
    company_postal_code VARCHAR(20),
    company_country VARCHAR(50),
    address_proof_type VARCHAR(50),
    address_proof_url VARCHAR(500),
    signatory_name VARCHAR(255),
    signatory_title VARCHAR(100),
    signatory_id_type VARCHAR(50),
    signatory_id_number_hash VARCHAR(64),
    signatory_id_url VARCHAR(500),
    signatory_authorization_url VARCHAR(500),
    beneficial_owners_declared BOOLEAN DEFAULT FALSE,
    beneficial_owners_data TEXT,
    annual_revenue_range VARCHAR(50),
    employee_count_range VARCHAR(50),
    years_in_business INT,
    primary_trade_categories TEXT,
    primary_trade_countries TEXT,
    bank_account_holder VARCHAR(255),
    bank_account_number_hash VARCHAR(64),
    bank_name VARCHAR(100),
    bank_country VARCHAR(50),
    bank_statement_url VARCHAR(500),
    risk_score INT DEFAULT 0,
    risk_factors TEXT,
    verification_notes TEXT,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    submitted_at TIMESTAMP,
    expires_at DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_kyb_company (company_id),
    INDEX idx_kyb_status (status),
    INDEX idx_kyb_risk (risk_score)
);

-- Verification Documents (centralized document storage)
CREATE TABLE IF NOT EXISTS verification_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(20) NOT NULL,
    entity_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_size BIGINT,
    mime_type VARCHAR(100),
    checksum VARCHAR(64),
    status VARCHAR(30) DEFAULT 'PENDING',
    rejection_reason TEXT,
    uploaded_by BIGINT NOT NULL,
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    expires_at DATE,
    is_primary BOOLEAN DEFAULT FALSE,
    metadata TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by) REFERENCES users(id),
    FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_doc_entity (entity_type, entity_id),
    INDEX idx_doc_type (document_type),
    INDEX idx_doc_status (status)
);

-- Fraud Risk Scoring History
CREATE TABLE IF NOT EXISTS fraud_risk_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(20) NOT NULL,
    entity_id BIGINT NOT NULL,
    score INT NOT NULL,
    previous_score INT,
    risk_level VARCHAR(20) NOT NULL,
    factors TEXT NOT NULL,
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    calculated_by VARCHAR(50) DEFAULT 'SYSTEM',
    triggered_by VARCHAR(100),
    INDEX idx_risk_entity (entity_type, entity_id),
    INDEX idx_risk_level (risk_level),
    INDEX idx_risk_time (calculated_at)
);

-- Fraud Alerts
CREATE TABLE IF NOT EXISTS fraud_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    entity_type VARCHAR(20) NOT NULL,
    entity_id BIGINT NOT NULL,
    description TEXT NOT NULL,
    indicators TEXT,
    status VARCHAR(30) DEFAULT 'OPEN',
    assigned_to BIGINT,
    resolved_by BIGINT,
    resolved_at TIMESTAMP,
    resolution_action VARCHAR(50),
    resolution_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (assigned_to) REFERENCES users(id),
    FOREIGN KEY (resolved_by) REFERENCES users(id),
    INDEX idx_fraud_entity (entity_type, entity_id),
    INDEX idx_fraud_status (status),
    INDEX idx_fraud_severity (severity),
    INDEX idx_fraud_type (alert_type)
);

-- Device Fingerprints
CREATE TABLE IF NOT EXISTS device_fingerprints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    fingerprint_hash VARCHAR(64) NOT NULL,
    device_type VARCHAR(30),
    browser VARCHAR(100),
    os VARCHAR(100),
    screen_resolution VARCHAR(20),
    timezone VARCHAR(50),
    language VARCHAR(20),
    ip_address VARCHAR(50),
    ip_country VARCHAR(50),
    ip_city VARCHAR(100),
    is_vpn BOOLEAN DEFAULT FALSE,
    is_proxy BOOLEAN DEFAULT FALSE,
    is_tor BOOLEAN DEFAULT FALSE,
    trust_score INT DEFAULT 100,
    first_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    times_seen INT DEFAULT 1,
    is_blocked BOOLEAN DEFAULT FALSE,
    blocked_reason VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_device_user (user_id),
    INDEX idx_device_fingerprint (fingerprint_hash),
    INDEX idx_device_ip (ip_address),
    INDEX idx_device_blocked (is_blocked)
);

-- Verification Workflow Steps
CREATE TABLE IF NOT EXISTS verification_workflow_steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    verification_type VARCHAR(10) NOT NULL,
    verification_id BIGINT NOT NULL,
    step_name VARCHAR(50) NOT NULL,
    step_order INT NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING',
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    result VARCHAR(30),
    result_details TEXT,
    automated_check BOOLEAN DEFAULT FALSE,
    reviewed_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_workflow_verification (verification_type, verification_id),
    INDEX idx_workflow_status (status)
);

-- Watchlist Entries (sanctions, PEP, etc.)
CREATE TABLE IF NOT EXISTS watchlist_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    list_type VARCHAR(50) NOT NULL,
    list_source VARCHAR(100) NOT NULL,
    entry_name VARCHAR(255) NOT NULL,
    entry_aliases TEXT,
    entry_country VARCHAR(50),
    entry_dob DATE,
    entry_identifiers TEXT,
    reason VARCHAR(255),
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    expires_at DATE,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_watchlist_name (entry_name),
    INDEX idx_watchlist_type (list_type),
    INDEX idx_watchlist_country (entry_country),
    FULLTEXT INDEX ft_watchlist_name (entry_name, entry_aliases)
);

-- Watchlist Screening Results
CREATE TABLE IF NOT EXISTS watchlist_screenings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(20) NOT NULL,
    entity_id BIGINT NOT NULL,
    screened_name VARCHAR(255) NOT NULL,
    screening_type VARCHAR(50) NOT NULL,
    match_found BOOLEAN DEFAULT FALSE,
    match_score DECIMAL(5,2),
    matched_entries TEXT,
    status VARCHAR(30) DEFAULT 'PENDING_REVIEW',
    reviewed_by BIGINT,
    reviewed_at TIMESTAMP,
    review_decision VARCHAR(30),
    review_notes TEXT,
    screened_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX idx_screening_entity (entity_type, entity_id),
    INDEX idx_screening_status (status),
    INDEX idx_screening_match (match_found)
);

-- Action Restrictions (blocks on unverified users/companies)
CREATE TABLE IF NOT EXISTS action_restrictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(20) NOT NULL,
    entity_id BIGINT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    is_restricted BOOLEAN DEFAULT TRUE,
    restriction_reason VARCHAR(255),
    required_verification_level VARCHAR(30),
    restricted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    lifted_at TIMESTAMP,
    lifted_by BIGINT,
    FOREIGN KEY (lifted_by) REFERENCES users(id),
    UNIQUE KEY uk_restriction (entity_type, entity_id, action_type),
    INDEX idx_restriction_entity (entity_type, entity_id),
    INDEX idx_restriction_action (action_type)
);

-- Assisted Trader Transactions (platform-managed)
CREATE TABLE IF NOT EXISTS assisted_trader_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    counterparty_company_id BIGINT,
    product_id BIGINT,
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    status VARCHAR(30) DEFAULT 'PENDING',
    platform_fee DECIMAL(15,2),
    platform_fee_percentage DECIMAL(5,2),
    escrow_id BIGINT,
    compliance_check_status VARCHAR(30) DEFAULT 'PENDING',
    compliance_notes TEXT,
    approved_by BIGINT,
    approved_at TIMESTAMP,
    rejection_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (counterparty_company_id) REFERENCES companies(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    INDEX idx_assisted_user (user_id),
    INDEX idx_assisted_status (status)
);

-- Rate Limit Violations Log
CREATE TABLE IF NOT EXISTS rate_limit_violations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ip_address VARCHAR(50) NOT NULL,
    user_id BIGINT,
    endpoint VARCHAR(255) NOT NULL,
    violation_type VARCHAR(50) NOT NULL,
    request_count INT,
    limit_threshold INT,
    window_seconds INT,
    violated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    action_taken VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_rate_violation_ip (ip_address),
    INDEX idx_rate_violation_user (user_id),
    INDEX idx_rate_violation_time (violated_at)
);

-- Update companies table for KYB
ALTER TABLE companies ADD COLUMN IF NOT EXISTS kyb_status VARCHAR(30) DEFAULT 'NOT_STARTED';
ALTER TABLE companies ADD COLUMN IF NOT EXISTS kyb_submitted_at TIMESTAMP NULL;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS kyb_verified_at TIMESTAMP NULL;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS kyb_rejected_at TIMESTAMP NULL;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS kyb_rejection_reason TEXT NULL;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS risk_score INT DEFAULT 0;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS risk_level VARCHAR(20) DEFAULT 'UNKNOWN';
ALTER TABLE companies ADD COLUMN IF NOT EXISTS can_trade BOOLEAN DEFAULT FALSE;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS can_message BOOLEAN DEFAULT FALSE;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS can_transact BOOLEAN DEFAULT FALSE;

-- Views for admin dashboard
CREATE OR REPLACE VIEW v_pending_kyc_reviews AS
SELECT 
    k.id,
    k.user_id,
    u.name as user_name,
    u.email as user_email,
    k.status,
    k.risk_score,
    k.submitted_at,
    TIMESTAMPDIFF(HOUR, k.submitted_at, NOW()) as hours_pending
FROM kyc_verifications k
JOIN users u ON k.user_id = u.id
WHERE k.status = 'PENDING'
ORDER BY k.submitted_at ASC;

CREATE OR REPLACE VIEW v_pending_kyb_reviews AS
SELECT 
    k.id,
    k.company_id,
    c.legal_name as company_name,
    c.business_type,
    c.country,
    k.status,
    k.risk_score,
    k.submitted_at,
    TIMESTAMPDIFF(HOUR, k.submitted_at, NOW()) as hours_pending
FROM kyb_verifications k
JOIN companies c ON k.company_id = c.id
WHERE k.status = 'PENDING'
ORDER BY k.submitted_at ASC;

CREATE OR REPLACE VIEW v_high_risk_entities AS
SELECT 
    'USER' as entity_type,
    k.user_id as entity_id,
    u.name as entity_name,
    u.email,
    k.risk_score,
    k.risk_factors,
    k.status
FROM kyc_verifications k
JOIN users u ON k.user_id = u.id
WHERE k.risk_score >= 70
UNION ALL
SELECT 
    'COMPANY' as entity_type,
    k.company_id as entity_id,
    c.legal_name as entity_name,
    c.contact_email as email,
    k.risk_score,
    k.risk_factors,
    k.status
FROM kyb_verifications k
JOIN companies c ON k.company_id = c.id
WHERE k.risk_score >= 70
ORDER BY risk_score DESC;
