-- ============================================================
-- TELEPORT ENTERPRISE FEATURES MIGRATION
-- Version: 2.0.0
-- Date: 2026-01-21
-- 
-- This migration adds enterprise-grade verification, document
-- workflows, and trade features while preserving existing security.
-- ============================================================

-- ============================================================
-- 1. COMPANY LEGAL DOCUMENTS (FATF Recommendation 10)
-- ============================================================

CREATE TABLE company_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    document_type ENUM(
        'COMMERCIAL_REGISTRATION',
        'TAX_REGISTRATION',
        'VAT_CERTIFICATE',
        'IMPORT_LICENSE',
        'EXPORT_LICENSE',
        'IMPORT_EXPORT_LICENSE',
        'ARTICLES_OF_INCORPORATION',
        'AUTHORIZED_SIGNATORY_ID',
        'POWER_OF_ATTORNEY',
        'BANK_STATEMENT',
        'PROOF_OF_ADDRESS',
        'OTHER'
    ) NOT NULL,
    file_id BIGINT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_hash VARCHAR(64) NOT NULL, -- SHA-256 for integrity
    status ENUM('PENDING', 'UNDER_REVIEW', 'VERIFIED', 'REJECTED', 'EXPIRED') DEFAULT 'PENDING',
    verified_by_admin_id BIGINT,
    verified_at TIMESTAMP NULL,
    rejection_reason TEXT,
    expiry_date DATE,
    is_mandatory BOOLEAN DEFAULT TRUE,
    version INT DEFAULT 1,
    previous_version_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by_admin_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (previous_version_id) REFERENCES company_documents(id) ON DELETE SET NULL,
    
    INDEX idx_company_docs_company (company_id),
    INDEX idx_company_docs_type (document_type),
    INDEX idx_company_docs_status (status),
    UNIQUE KEY unique_company_doc_type_version (company_id, document_type, version)
);

-- ============================================================
-- 2. COMPANY TRADE TYPE EXTENSION
-- ============================================================

ALTER TABLE companies 
ADD COLUMN trade_type ENUM('IMPORT_ONLY', 'EXPORT_ONLY', 'IMPORT_EXPORT') DEFAULT 'IMPORT_EXPORT' AFTER business_type,
ADD COLUMN legal_verification_status ENUM('UNVERIFIED', 'PENDING', 'VERIFIED', 'SUSPENDED') DEFAULT 'UNVERIFIED' AFTER verification_status,
ADD COLUMN trust_score INT DEFAULT 0 AFTER legal_verification_status,
ADD COLUMN transaction_count INT DEFAULT 0 AFTER trust_score,
ADD COLUMN successful_transaction_count INT DEFAULT 0 AFTER transaction_count,
ADD COLUMN dispute_count INT DEFAULT 0 AFTER successful_transaction_count,
ADD COLUMN on_time_delivery_rate DECIMAL(5,2) DEFAULT 0.00 AFTER dispute_count,
ADD INDEX idx_companies_trade_type (trade_type),
ADD INDEX idx_companies_legal_status (legal_verification_status),
ADD INDEX idx_companies_trust_score (trust_score);

-- ============================================================
-- 3. ORDERS TABLE (Links RFQ acceptance to transaction)
-- ============================================================

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    rfq_id BIGINT NOT NULL,
    bid_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    buyer_company_id BIGINT NOT NULL,
    seller_company_id BIGINT NOT NULL,
    
    -- Order details
    total_amount DECIMAL(14,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    status ENUM(
        'PENDING_PAYMENT',
        'PAYMENT_RECEIVED',
        'DOCUMENTS_PENDING',
        'DOCUMENTS_COMPLETE',
        'PROCESSING',
        'GOODS_READY',
        'SHIPPED',
        'IN_TRANSIT',
        'CUSTOMS_CLEARANCE',
        'DELIVERED',
        'COMPLETED',
        'CANCELLED',
        'DISPUTED'
    ) DEFAULT 'PENDING_PAYMENT',
    
    -- Incoterms
    incoterms ENUM('EXW', 'FCA', 'CPT', 'CIP', 'DAP', 'DPU', 'DDP', 'FAS', 'FOB', 'CFR', 'CIF') DEFAULT 'FOB',
    
    -- Dates
    expected_delivery_date DATE,
    actual_delivery_date DATE,
    
    -- Escrow reference
    escrow_id BIGINT,
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id) ON DELETE CASCADE,
    FOREIGN KEY (bid_id) REFERENCES rfq_bids(id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (buyer_company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (escrow_id) REFERENCES escrow_payments(id) ON DELETE SET NULL,
    
    INDEX idx_orders_status (status),
    INDEX idx_orders_buyer (buyer_id),
    INDEX idx_orders_seller (seller_id),
    INDEX idx_orders_number (order_number)
);

-- ============================================================
-- 4. ORDER DOCUMENTS (Per-Order Document Collection)
-- ============================================================

CREATE TABLE order_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    document_type ENUM(
        'USER_ID_DOCUMENT',
        'PROFORMA_INVOICE',
        'COMMERCIAL_INVOICE',
        'PACKING_LIST',
        'BILL_OF_LADING',
        'AIR_WAYBILL',
        'CERTIFICATE_OF_ORIGIN',
        'END_USE_DECLARATION',
        'POWER_OF_ATTORNEY',
        'INSURANCE_CERTIFICATE',
        'PHYTOSANITARY_CERTIFICATE',
        'FUMIGATION_CERTIFICATE',
        'CUSTOMS_DECLARATION',
        'IMPORT_PERMIT',
        'EXPORT_PERMIT',
        'QUALITY_CERTIFICATE',
        'INSPECTION_REPORT',
        'OTHER'
    ) NOT NULL,
    file_id BIGINT,
    original_filename VARCHAR(255),
    file_hash VARCHAR(64), -- SHA-256
    
    -- Status
    status ENUM('REQUIRED', 'UPLOADED', 'VERIFIED', 'REJECTED') DEFAULT 'REQUIRED',
    is_mandatory BOOLEAN DEFAULT TRUE,
    is_reusable BOOLEAN DEFAULT FALSE, -- Can be reused across orders
    source_document_id BIGINT, -- Reference to reused document
    
    -- Verification
    verified_by_id BIGINT,
    verified_at TIMESTAMP NULL,
    rejection_reason TEXT,
    
    -- For system-generated documents
    is_generated BOOLEAN DEFAULT FALSE,
    generated_at TIMESTAMP NULL,
    
    -- Encryption indicator
    is_encrypted BOOLEAN DEFAULT TRUE,
    encryption_key_id VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (source_document_id) REFERENCES order_documents(id) ON DELETE SET NULL,
    
    INDEX idx_order_docs_order (order_id),
    INDEX idx_order_docs_type (document_type),
    INDEX idx_order_docs_status (status)
);

-- ============================================================
-- 5. SHIPMENT MILESTONES (ICC Incoterms 2020)
-- ============================================================

CREATE TABLE shipment_milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipment_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    
    milestone_type ENUM(
        'ORDER_CONFIRMED',
        'PAYMENT_RECEIVED',
        'PRODUCTION_STARTED',
        'GOODS_READY',
        'INSPECTION_PASSED',
        'SHIPPED',
        'IN_TRANSIT',
        'ARRIVED_AT_PORT',
        'CUSTOMS_SUBMITTED',
        'CUSTOMS_CLEARED',
        'OUT_FOR_DELIVERY',
        'DELIVERED',
        'ACCEPTED_BY_BUYER'
    ) NOT NULL,
    
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'SKIPPED', 'FAILED') DEFAULT 'PENDING',
    
    -- Proof documents
    proof_document_id BIGINT,
    proof_type ENUM('BILL_OF_LADING', 'CUSTOMS_CLEARANCE', 'DELIVERY_RECEIPT', 'INSPECTION_REPORT', 'PHOTO', 'OTHER'),
    proof_notes TEXT,
    
    -- Escrow control
    escrow_release_percentage DECIMAL(5,2) DEFAULT 0,
    escrow_released BOOLEAN DEFAULT FALSE,
    escrow_release_approved_by BIGINT,
    escrow_release_approved_at TIMESTAMP NULL,
    
    -- Timestamps
    expected_date DATE,
    completed_date TIMESTAMP NULL,
    completed_by BIGINT,
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (proof_document_id) REFERENCES order_documents(id) ON DELETE SET NULL,
    FOREIGN KEY (completed_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (escrow_release_approved_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_milestones_shipment (shipment_id),
    INDEX idx_milestones_order (order_id),
    INDEX idx_milestones_type (milestone_type),
    INDEX idx_milestones_status (status),
    UNIQUE KEY unique_shipment_milestone (shipment_id, milestone_type)
);

-- ============================================================
-- 6. TRUST SCORE HISTORY
-- ============================================================

CREATE TABLE trust_score_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    score_before INT NOT NULL,
    score_after INT NOT NULL,
    change_reason ENUM(
        'DOCUMENT_VERIFIED',
        'DOCUMENT_REJECTED',
        'TRANSACTION_COMPLETED',
        'TRANSACTION_CANCELLED',
        'DISPUTE_OPENED',
        'DISPUTE_WON',
        'DISPUTE_LOST',
        'ON_TIME_DELIVERY',
        'LATE_DELIVERY',
        'POSITIVE_REVIEW',
        'NEGATIVE_REVIEW',
        'COMPLIANCE_VIOLATION',
        'MANUAL_ADJUSTMENT'
    ) NOT NULL,
    change_amount INT NOT NULL,
    reference_type VARCHAR(50),
    reference_id BIGINT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_trust_history_company (company_id),
    INDEX idx_trust_history_date (created_at)
);

-- ============================================================
-- 7. DISPUTE EVIDENCE
-- ============================================================

CREATE TABLE dispute_evidence (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dispute_id BIGINT NOT NULL,
    submitted_by BIGINT NOT NULL,
    evidence_type ENUM(
        'DOCUMENT',
        'PHOTO',
        'VIDEO',
        'COMMUNICATION_LOG',
        'TRACKING_INFO',
        'CUSTOMS_RECORD',
        'BANK_STATEMENT',
        'CONTRACT',
        'OTHER'
    ) NOT NULL,
    file_id BIGINT,
    description TEXT NOT NULL,
    is_confidential BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (dispute_id) REFERENCES disputes(id) ON DELETE CASCADE,
    FOREIGN KEY (submitted_by) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_evidence_dispute (dispute_id)
);

-- ============================================================
-- 8. DISPUTE TIMELINE
-- ============================================================

CREATE TABLE dispute_timeline (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dispute_id BIGINT NOT NULL,
    action_type ENUM(
        'OPENED',
        'EVIDENCE_SUBMITTED',
        'COMMENT_ADDED',
        'STATUS_CHANGED',
        'ESCALATED',
        'ADMIN_REVIEW_STARTED',
        'DECISION_MADE',
        'APPEALED',
        'CLOSED'
    ) NOT NULL,
    action_by BIGINT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (dispute_id) REFERENCES disputes(id) ON DELETE CASCADE,
    FOREIGN KEY (action_by) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_timeline_dispute (dispute_id),
    INDEX idx_timeline_date (created_at)
);

-- ============================================================
-- 9. GENERATED DOCUMENTS (Auto-generated trade documents)
-- ============================================================

CREATE TABLE generated_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    document_type ENUM(
        'PROFORMA_INVOICE',
        'COMMERCIAL_INVOICE',
        'PACKING_LIST',
        'CERTIFICATE_OF_ORIGIN_DRAFT',
        'SHIPPING_INSTRUCTIONS',
        'DELIVERY_NOTE'
    ) NOT NULL,
    file_id BIGINT,
    file_path VARCHAR(500),
    file_hash VARCHAR(64),
    
    -- Content metadata
    template_version VARCHAR(20) NOT NULL,
    data_snapshot JSON, -- Immutable snapshot of data used
    
    -- Status
    status ENUM('DRAFT', 'FINAL', 'SUPERSEDED') DEFAULT 'DRAFT',
    is_draft BOOLEAN DEFAULT TRUE,
    
    -- Monetization
    is_paid BOOLEAN DEFAULT FALSE,
    payment_reference VARCHAR(100),
    
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generated_by BIGINT,
    superseded_by BIGINT,
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (generated_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (superseded_by) REFERENCES generated_documents(id) ON DELETE SET NULL,
    
    INDEX idx_gen_docs_order (order_id),
    INDEX idx_gen_docs_type (document_type)
);

-- ============================================================
-- 10. DOCUMENT ACCESS LOG (GDPR Art. 30 compliance)
-- ============================================================

CREATE TABLE document_access_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_table VARCHAR(50) NOT NULL, -- 'company_documents', 'order_documents', etc.
    document_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    access_type ENUM('VIEW', 'DOWNLOAD', 'SHARE', 'VERIFY', 'REJECT') NOT NULL,
    ip_address VARCHAR(50),
    user_agent TEXT,
    accessed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    INDEX idx_doc_access_user (user_id),
    INDEX idx_doc_access_date (accessed_at),
    INDEX idx_doc_access_document (document_table, document_id)
);

-- ============================================================
-- 11. DUAL CONTROL APPROVALS (For sensitive operations)
-- ============================================================

CREATE TABLE dual_control_approvals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operation_type ENUM(
        'ESCROW_OVERRIDE_RELEASE',
        'LARGE_REFUND',
        'ACCOUNT_SUSPENSION',
        'DISPUTE_RESOLUTION',
        'TRUST_SCORE_MANUAL_ADJUST',
        'COMPLIANCE_OVERRIDE'
    ) NOT NULL,
    reference_type VARCHAR(50) NOT NULL,
    reference_id BIGINT NOT NULL,
    
    -- First approval
    first_approver_id BIGINT NOT NULL,
    first_approved_at TIMESTAMP NOT NULL,
    first_approval_notes TEXT,
    
    -- Second approval
    second_approver_id BIGINT,
    second_approved_at TIMESTAMP NULL,
    second_approval_notes TEXT,
    
    -- Status
    status ENUM('PENDING_SECOND', 'APPROVED', 'REJECTED', 'EXPIRED') DEFAULT 'PENDING_SECOND',
    expires_at TIMESTAMP NOT NULL,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (first_approver_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (second_approver_id) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_dual_control_status (status),
    INDEX idx_dual_control_reference (reference_type, reference_id)
);

-- ============================================================
-- 12. ADD DISPUTES TABLE IF NOT EXISTS
-- ============================================================

CREATE TABLE IF NOT EXISTS disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT,
    order_id BIGINT,
    raised_by_id BIGINT NOT NULL,
    against_company_id BIGINT,
    title VARCHAR(255) NOT NULL,
    reason TEXT NOT NULL,
    dispute_type ENUM('NON_DELIVERY', 'DAMAGED_GOODS', 'WRONG_ITEM', 'QUALITY_ISSUE', 'PAYMENT_ISSUE', 'DOCUMENTATION', 'OTHER') NOT NULL,
    status ENUM('OPEN', 'UNDER_REVIEW', 'AWAITING_RESPONSE', 'ESCALATED', 'RESOLVED_RELEASED', 'RESOLVED_REFUNDED', 'RESOLVED_SPLIT', 'CLOSED') DEFAULT 'OPEN',
    resolution ENUM('REFUND', 'RELEASE', 'SPLIT', 'CANCELLED') NULL,
    resolution_notes TEXT,
    resolution_amount DECIMAL(14,2),
    resolved_by BIGINT,
    resolved_at TIMESTAMP NULL,
    deadline_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (escrow_id) REFERENCES escrow_payments(id) ON DELETE SET NULL,
    FOREIGN KEY (raised_by_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (against_company_id) REFERENCES companies(id) ON DELETE SET NULL,
    FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL,
    
    INDEX idx_disputes_status (status),
    INDEX idx_disputes_raised_by (raised_by_id),
    INDEX idx_disputes_order (order_id)
);

-- ============================================================
-- 13. SUBSCRIPTION TIERS (Monetization)
-- ============================================================

CREATE TABLE subscription_tiers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    monthly_price DECIMAL(10,2) NOT NULL,
    annual_price DECIMAL(10,2),
    
    -- Features
    max_rfqs_per_month INT DEFAULT -1, -- -1 = unlimited
    max_bids_per_month INT DEFAULT -1,
    document_generation_included BOOLEAN DEFAULT FALSE,
    priority_support BOOLEAN DEFAULT FALSE,
    api_access BOOLEAN DEFAULT FALSE,
    custom_branding BOOLEAN DEFAULT FALSE,
    
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default tiers
INSERT INTO subscription_tiers (name, code, monthly_price, annual_price, max_rfqs_per_month, max_bids_per_month, document_generation_included) VALUES
('Free', 'FREE', 0, 0, 5, 10, FALSE),
('Starter', 'STARTER', 49.00, 490.00, 25, 50, FALSE),
('Professional', 'PRO', 149.00, 1490.00, 100, 200, TRUE),
('Enterprise', 'ENTERPRISE', 499.00, 4990.00, -1, -1, TRUE);

-- ============================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================

-- Composite indexes for common queries
CREATE INDEX idx_orders_buyer_status ON orders(buyer_id, status);
CREATE INDEX idx_orders_seller_status ON orders(seller_id, status);
CREATE INDEX idx_company_docs_verification ON company_documents(company_id, status, is_mandatory);
CREATE INDEX idx_order_docs_completion ON order_documents(order_id, status, is_mandatory);
