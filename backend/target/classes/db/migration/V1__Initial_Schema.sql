-- B2B Import-Export & Shipping Marketplace Schema
-- Database: MySQL

SET FOREIGN_KEY_CHECKS = 0;

-- 1. Users Table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'COMPANY', 'INDIVIDUAL') NOT NULL,
    verification_status ENUM('NOT_STARTED', 'PENDING', 'APPROVED', 'REJECTED', 'SUSPENDED') DEFAULT 'NOT_STARTED',
    risk_score INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP NULL,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
);

-- 2. Companies Table (KYB)
CREATE TABLE companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    registration_number VARCHAR(100) NOT NULL UNIQUE,
    tax_vat_id VARCHAR(100) NOT NULL,
    company_type ENUM('IMPORTER', 'EXPORTER', 'SHIPPING_COMPANY') NOT NULL,
    address TEXT NOT NULL,
    website VARCHAR(255),
    kyb_status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_company_user (user_id)
);

-- 3. Individual Profiles (KYC)
CREATE TABLE individual_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    id_number VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    trade_intent_declaration TEXT,
    kyc_status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_individual_user (user_id)
);

-- 4. Documents Table
CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    doc_type ENUM(
        'BUSINESS_REGISTRATION', 'TAX_CERTIFICATE', 'IMPORT_EXPORT_LICENSE', 
        'ADDRESS_PROOF', 'ID_CARD', 'PASSPORT', 'SELFIE_LIVENESS', 
        'COMMERCIAL_INVOICE', 'PACKING_LIST', 'BILL_OF_LADING', 'INSURANCE'
    ) NOT NULL,
    status ENUM('PENDING', 'VERIFIED', 'REJECTED') DEFAULT 'PENDING',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    verified_at TIMESTAMP NULL,
    reviewer_notes TEXT,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_doc_owner (owner_id)
);

-- 5. RFQs (Request for Quotations)
CREATE TABLE rfqs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    creator_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    product_category VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit VARCHAR(50) NOT NULL,
    target_price DECIMAL(19,4),
    destination_country VARCHAR(100) NOT NULL,
    status ENUM('OPEN', 'CLOSED', 'CANCELLED') DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    FOREIGN KEY (creator_id) REFERENCES users(id),
    INDEX idx_rfq_creator (creator_id),
    INDEX idx_rfq_status (status)
);

-- 6. Bids
CREATE TABLE bids (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT NOT NULL,
    bidder_id BIGINT NOT NULL,
    offered_price DECIMAL(19,4) NOT NULL,
    delivery_timeline VARCHAR(100),
    terms_and_conditions TEXT,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id),
    FOREIGN KEY (bidder_id) REFERENCES users(id),
    INDEX idx_bid_rfq (rfq_id),
    INDEX idx_bid_bidder (bidder_id)
);

-- 7. Escrow Transactions
CREATE TABLE escrow_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT,
    bid_id BIGINT,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    stripe_payment_intent_id VARCHAR(255) UNIQUE,
    amount DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    escrow_status ENUM('PENDING', 'FUNDED', 'IN_TRANSIT', 'DISPUTED', 'RELEASED', 'REFUNDED') DEFAULT 'PENDING',
    milestones_config JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    released_at TIMESTAMP NULL,
    FOREIGN KEY (buyer_id) REFERENCES users(id),
    FOREIGN KEY (seller_id) REFERENCES users(id),
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id),
    FOREIGN KEY (bid_id) REFERENCES bids(id)
);

-- 8. Shipments
CREATE TABLE shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT NOT NULL,
    tracking_number VARCHAR(100),
    carrier_name VARCHAR(100),
    status ENUM('PENDING', 'SHIPPED', 'IN_CUSTOMS', 'DELIVERED', 'RETURNED') DEFAULT 'PENDING',
    estimated_delivery TIMESTAMP NULL,
    actual_delivery TIMESTAMP NULL,
    FOREIGN KEY (escrow_id) REFERENCES escrow_transactions(id),
    INDEX idx_shipment_escrow (escrow_id)
);

-- 9. Disputes
CREATE TABLE disputes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT NOT NULL,
    raised_by_id BIGINT NOT NULL,
    reason TEXT NOT NULL,
    status ENUM('OPEN', 'UNDER_REVIEW', 'RESOLVED_RELEASED', 'RESOLVED_REFUNDED') DEFAULT 'OPEN',
    resolution_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    FOREIGN KEY (escrow_id) REFERENCES escrow_transactions(id),
    FOREIGN KEY (raised_by_id) REFERENCES users(id)
);

-- 10. Audit Logs (Immutable)
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action_type VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    description TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 11. Fraud Flags
CREATE TABLE fraud_flags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL,
    reason_code VARCHAR(50),
    description TEXT,
    is_resolved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

SET FOREIGN_KEY_CHECKS = 1;
