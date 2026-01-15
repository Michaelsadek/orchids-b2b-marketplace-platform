CREATE TABLE escrow_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_number VARCHAR(50) UNIQUE NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    status VARCHAR(50) NOT NULL, -- PENDING, FUNDED, COMPLETED, DISPUTED, REFUNDED
    stripe_payment_intent_id VARCHAR(255),
    escrow_account_id VARCHAR(255),
    risk_score DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_escrow_buyer (buyer_id),
    INDEX idx_escrow_seller (seller_id),
    INDEX idx_escrow_status (status)
);

CREATE TABLE milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_transaction_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    amount DECIMAL(19, 4) NOT NULL,
    status VARCHAR(50) NOT NULL, -- PENDING, IN_PROGRESS, COMPLETED, APPROVED, RELEASED
    due_date TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    released_at TIMESTAMP NULL,
    required_document_type VARCHAR(100), -- e.g., BILL_OF_LADING, INSPECTION_REPORT
    document_id BIGINT, -- Link to verification_documents table
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (escrow_transaction_id) REFERENCES escrow_transactions(id),
    INDEX idx_milestone_escrow (escrow_transaction_id)
);

CREATE TABLE disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_transaction_id BIGINT NOT NULL,
    raised_by_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(50) NOT NULL, -- OPEN, UNDER_REVIEW, RESOLVED_BUYER, RESOLVED_SELLER, CANCELLED
    resolution_notes TEXT,
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (escrow_transaction_id) REFERENCES escrow_transactions(id),
    INDEX idx_dispute_escrow (escrow_transaction_id)
);

CREATE TABLE transaction_caps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL,
    daily_limit DECIMAL(19, 4) DEFAULT 10000.00,
    monthly_limit DECIMAL(19, 4) DEFAULT 50000.00,
    current_daily_total DECIMAL(19, 4) DEFAULT 0.00,
    current_monthly_total DECIMAL(19, 4) DEFAULT 0.00,
    last_transaction_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

ALTER TABLE audit_logs ADD COLUMN metadata JSON;
