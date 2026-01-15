-- Advanced Features Database Schema Extension
-- B2B Import-Export-Shipping Platform

-- Trust Scores Table
CREATE TABLE IF NOT EXISTS trust_scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL UNIQUE,
    overall_score DECIMAL(5,2) DEFAULT 0,
    transaction_score DECIMAL(5,2) DEFAULT 0,
    compliance_score DECIMAL(5,2) DEFAULT 0,
    review_score DECIMAL(5,2) DEFAULT 0,
    dispute_score DECIMAL(5,2) DEFAULT 100,
    completed_transactions INT DEFAULT 0,
    total_transactions INT DEFAULT 0,
    documents_verified INT DEFAULT 0,
    total_documents INT DEFAULT 0,
    positive_reviews INT DEFAULT 0,
    total_reviews INT DEFAULT 0,
    disputes_lost INT DEFAULT 0,
    total_disputes INT DEFAULT 0,
    admin_override BOOLEAN DEFAULT FALSE,
    admin_override_score DECIMAL(5,2),
    admin_override_reason TEXT,
    admin_override_by BIGINT,
    last_calculated_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id),
    FOREIGN KEY (admin_override_by) REFERENCES users(id)
);

-- Company Badges Table
CREATE TABLE IF NOT EXISTS company_badges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    badge_type VARCHAR(50) NOT NULL,
    awarded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    awarded_by BIGINT,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id),
    FOREIGN KEY (awarded_by) REFERENCES users(id)
);

-- Compliance Rules Table
CREATE TABLE IF NOT EXISTS compliance_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    origin_country VARCHAR(100),
    destination_country VARCHAR(100),
    product_category VARCHAR(255),
    hs_code_pattern VARCHAR(50),
    rule_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    license_required BOOLEAN DEFAULT FALSE,
    license_type VARCHAR(100),
    permit_required BOOLEAN DEFAULT FALSE,
    permit_type VARCHAR(100),
    severity_level VARCHAR(20) DEFAULT 'INFO',
    is_active BOOLEAN DEFAULT TRUE,
    effective_from TIMESTAMP,
    effective_until TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Compliance Required Documents (Many-to-Many)
CREATE TABLE IF NOT EXISTS compliance_required_documents (
    rule_id BIGINT NOT NULL,
    document_type VARCHAR(100) NOT NULL,
    FOREIGN KEY (rule_id) REFERENCES compliance_rules(id) ON DELETE CASCADE
);

-- Restricted Products Table
CREATE TABLE IF NOT EXISTS restricted_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    hs_code VARCHAR(50),
    product_category VARCHAR(255),
    restriction_type VARCHAR(50) NOT NULL,
    restriction_reason TEXT,
    legal_reference VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Restricted Product Countries (Many-to-Many)
CREATE TABLE IF NOT EXISTS restricted_product_countries (
    product_id BIGINT NOT NULL,
    country VARCHAR(100) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES restricted_products(id) ON DELETE CASCADE
);

-- Disputes Table
CREATE TABLE IF NOT EXISTS disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    opened_by BIGINT NOT NULL,
    against_company BIGINT NOT NULL,
    related_to VARCHAR(50) NOT NULL,
    related_id BIGINT,
    dispute_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    resolution VARCHAR(30),
    resolution_notes TEXT,
    resolved_by BIGINT,
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (opened_by) REFERENCES users(id),
    FOREIGN KEY (against_company) REFERENCES companies(id),
    FOREIGN KEY (resolved_by) REFERENCES users(id)
);

-- Dispute Messages Table
CREATE TABLE IF NOT EXISTS dispute_messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dispute_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_admin_message BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dispute_id) REFERENCES disputes(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id)
);

-- Dispute Files Table
CREATE TABLE IF NOT EXISTS dispute_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dispute_id BIGINT NOT NULL,
    uploaded_by BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_type VARCHAR(100),
    file_size BIGINT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (dispute_id) REFERENCES disputes(id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by) REFERENCES users(id)
);

-- Shipment Status History Table
CREATE TABLE IF NOT EXISTS shipment_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipment_id BIGINT NOT NULL,
    milestone VARCHAR(50) NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    location VARCHAR(255),
    notes TEXT,
    updated_by BIGINT,
    timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE,
    FOREIGN KEY (updated_by) REFERENCES users(id)
);

-- Price History Table
CREATE TABLE IF NOT EXISTS price_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT,
    product_category VARCHAR(255),
    hs_code VARCHAR(50),
    origin_country VARCHAR(100),
    destination_country VARCHAR(100),
    price DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    quantity INT,
    unit VARCHAR(50),
    price_type VARCHAR(30),
    record_date DATE NOT NULL,
    source_type VARCHAR(30),
    source_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id),
    INDEX idx_price_category_date (product_category, record_date),
    INDEX idx_price_date (record_date)
);

-- Market Insights Table
CREATE TABLE IF NOT EXISTS market_insights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_category VARCHAR(255) NOT NULL,
    origin_country VARCHAR(100),
    destination_country VARCHAR(100),
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    period_type VARCHAR(20) NOT NULL,
    avg_price DECIMAL(12,2),
    min_price DECIMAL(12,2),
    max_price DECIMAL(12,2),
    price_change_percent DECIMAL(5,2),
    rfq_count INT DEFAULT 0,
    bid_count INT DEFAULT 0,
    transaction_count INT DEFAULT 0,
    total_volume DECIMAL(15,2),
    demand_indicator VARCHAR(20),
    is_premium_content BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_insight_category (product_category),
    INDEX idx_insight_period (period_start, period_end)
);

-- Bulk Upload Logs Table
CREATE TABLE IF NOT EXISTS bulk_upload_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    uploaded_by BIGINT NOT NULL,
    company_id BIGINT,
    upload_type VARCHAR(30) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500),
    file_size BIGINT,
    total_rows INT,
    successful_rows INT DEFAULT 0,
    failed_rows INT DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    error_log TEXT,
    error_file_url VARCHAR(500),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploaded_by) REFERENCES users(id),
    FOREIGN KEY (company_id) REFERENCES companies(id)
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    title_ar VARCHAR(255),
    message_ar TEXT,
    related_to VARCHAR(30),
    related_id BIGINT,
    action_url VARCHAR(500),
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    is_email_sent BOOLEAN DEFAULT FALSE,
    email_sent_at TIMESTAMP,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notification_user (user_id, is_read),
    INDEX idx_notification_type (notification_type)
);

-- Escrow Payments Table
CREATE TABLE IF NOT EXISTS escrow_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT,
    shipment_id BIGINT,
    payer_id BIGINT NOT NULL,
    payee_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    released_amount DECIMAL(12,2) DEFAULT 0,
    held_amount DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id),
    FOREIGN KEY (shipment_id) REFERENCES shipments(id),
    FOREIGN KEY (payer_id) REFERENCES users(id),
    FOREIGN KEY (payee_id) REFERENCES users(id)
);

-- Payment Milestones Table
CREATE TABLE IF NOT EXISTS payment_milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT NOT NULL,
    milestone_type VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    amount DECIMAL(12,2) NOT NULL,
    percentage DECIMAL(5,2),
    sequence_order INT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    completed_at TIMESTAMP,
    completed_by BIGINT,
    released_at TIMESTAMP,
    released_by BIGINT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (escrow_id) REFERENCES escrow_payments(id) ON DELETE CASCADE,
    FOREIGN KEY (completed_by) REFERENCES users(id),
    FOREIGN KEY (released_by) REFERENCES users(id)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_trust_score_company ON trust_scores(company_id);
CREATE INDEX IF NOT EXISTS idx_badges_company ON company_badges(company_id, is_active);
CREATE INDEX IF NOT EXISTS idx_compliance_countries ON compliance_rules(origin_country, destination_country);
CREATE INDEX IF NOT EXISTS idx_disputes_status ON disputes(status);
CREATE INDEX IF NOT EXISTS idx_disputes_company ON disputes(against_company);
CREATE INDEX IF NOT EXISTS idx_escrow_status ON escrow_payments(status);
