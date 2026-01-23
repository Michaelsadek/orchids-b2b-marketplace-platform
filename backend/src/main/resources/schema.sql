-- TradeHub Marketplace Database Schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS tradehub_db;
USE tradehub_db;

-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'BUYER', 'SELLER', 'SUPPORT', 'IMPORTER', 'EXPORTER', 'SHIPPING', 'ASSISTED_TRADER', 'GUEST') NOT NULL,
    avatar VARCHAR(500),
    phone VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    company_id BIGINT,
    verification_status ENUM('NOT_STARTED', 'PENDING', 'APPROVED', 'REJECTED') DEFAULT 'NOT_STARTED',
    risk_score INT DEFAULT 0,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_company (company_id)
);

-- Companies table
CREATE TABLE companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    legal_name VARCHAR(255) NOT NULL,
    country VARCHAR(100) NOT NULL,
    business_type ENUM('IMPORTER', 'EXPORTER', 'SHIPPING') NOT NULL,
    contact_email VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(50),
    address TEXT,
    trade_license_url VARCHAR(500),
    verification_status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    description TEXT,
    logo VARCHAR(500),
    rating DECIMAL(2,1) DEFAULT 0,
    review_count INT DEFAULT 0,
    verified BOOLEAN DEFAULT FALSE,
    tax_id VARCHAR(100),
    website VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_companies_type (business_type),
    INDEX idx_companies_country (country),
    INDEX idx_companies_verified (verified)
);

-- Company certificates
CREATE TABLE company_certificates (
    company_id BIGINT NOT NULL,
    certificate_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
);

-- Company media
CREATE TABLE company_media (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    type ENUM('IMAGE', 'VIDEO', 'CERTIFICATE') NOT NULL,
    url VARCHAR(500) NOT NULL,
    title VARCHAR(255),
    is_public BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
);

-- Product categories
CREATE TABLE product_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    name_ar VARCHAR(255),
    slug VARCHAR(255) NOT NULL UNIQUE,
    parent_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_id) REFERENCES product_categories(id) ON DELETE SET NULL,
    INDEX idx_categories_slug (slug)
);

-- Products table
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category_id BIGINT,
    price_min DECIMAL(12,2),
    price_max DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    moq INT,
    origin_country VARCHAR(100),
    hs_code VARCHAR(20),
    is_promoted BOOLEAN DEFAULT FALSE,
    promoted_until TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    view_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES product_categories(id) ON DELETE SET NULL,
    INDEX idx_products_company (company_id),
    INDEX idx_products_category (category_id),
    INDEX idx_products_active (is_active),
    INDEX idx_products_promoted (is_promoted)
);

-- Product images
CREATE TABLE product_images (
    product_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Product videos
CREATE TABLE product_videos (
    product_id BIGINT NOT NULL,
    video_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Product specifications
CREATE TABLE product_specifications (
    product_id BIGINT NOT NULL,
    spec_key VARCHAR(100) NOT NULL,
    spec_value VARCHAR(255),
    PRIMARY KEY (product_id, spec_key),
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- RFQs table
CREATE TABLE rfqs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    importer_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    product_category VARCHAR(100),
    quantity INT NOT NULL,
    unit VARCHAR(50),
    target_price DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    destination_country VARCHAR(100),
    delivery_date DATE,
    status ENUM('OPEN', 'NEGOTIATION', 'ACCEPTED', 'CLOSED') DEFAULT 'OPEN',
    closing_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (importer_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_rfqs_status (status),
    INDEX idx_rfqs_importer (importer_id)
);

-- RFQ bids table
CREATE TABLE rfq_bids (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT NOT NULL,
    exporter_id BIGINT NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    delivery_time VARCHAR(100),
    valid_until DATE,
    notes TEXT,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id) ON DELETE CASCADE,
    FOREIGN KEY (exporter_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_rfq_exporter (rfq_id, exporter_id),
    INDEX idx_bids_rfq (rfq_id),
    INDEX idx_bids_exporter (exporter_id)
);

-- Shipping routes
CREATE TABLE shipping_routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    mode ENUM('SEA', 'AIR', 'LAND'),
    estimated_days INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_routes_origin_dest (origin, destination)
);

-- Freight pricing
CREATE TABLE freight_pricing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    route_id BIGINT,
    mode ENUM('SEA', 'AIR', 'LAND'),
    base_price DECIMAL(12,2),
    price_per_kg DECIMAL(10,4),
    price_per_cbm DECIMAL(10,4),
    currency VARCHAR(3) DEFAULT 'USD',
    valid_from DATE,
    valid_to DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (route_id) REFERENCES shipping_routes(id) ON DELETE SET NULL
);

-- Shipments table
CREATE TABLE shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT,
    importer_id BIGINT NOT NULL,
    exporter_id BIGINT NOT NULL,
    shipping_company_id BIGINT NOT NULL,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    mode ENUM('SEA', 'AIR', 'LAND'),
    status ENUM('PENDING', 'IN_TRANSIT', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
    estimated_delivery DATE,
    tracking_number VARCHAR(100) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id) ON DELETE SET NULL,
    FOREIGN KEY (importer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (exporter_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (shipping_company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_shipments_status (status),
    INDEX idx_shipments_tracking (tracking_number)
);

-- Shipment documents
CREATE TABLE shipment_documents (
    shipment_id BIGINT NOT NULL,
    document_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE CASCADE
);

-- Unclaimed cargo
CREATE TABLE unclaimed_cargo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipping_company_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    original_value DECIMAL(12,2),
    discounted_price DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    weight DECIMAL(10,2),
    volume DECIMAL(10,2),
    location VARCHAR(255),
    available_until DATE,
    is_sold BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (shipping_company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_cargo_sold (is_sold)
);

-- Unclaimed cargo images
CREATE TABLE unclaimed_cargo_images (
    cargo_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (cargo_id) REFERENCES unclaimed_cargo(id) ON DELETE CASCADE
);

-- Documents table
CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    type ENUM('COMMERCIAL_INVOICE', 'PACKING_LIST', 'BILL_OF_LADING', 'AIR_WAYBILL',
              'CERTIFICATE_OF_ORIGIN', 'IMPORT_LICENSE', 'EXPORT_LICENSE',
              'INSURANCE_CERTIFICATE', 'PRODUCT_CERTIFICATE', 'OTHER') NOT NULL,
    name VARCHAR(255) NOT NULL,
    url VARCHAR(500) NOT NULL,
    related_to ENUM('RFQ', 'ORDER', 'SHIPMENT', 'COMPANY'),
    related_id BIGINT,
    version INT DEFAULT 1,
    is_public BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Conversations table
CREATE TABLE conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    last_message TEXT,
    last_message_at TIMESTAMP,
    related_to ENUM('RFQ', 'SHIPMENT', 'GENERAL'),
    related_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Conversation participants
CREATE TABLE conversation_participants (
    conversation_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (conversation_id, user_id),
    FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Messages table
CREATE TABLE messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_conversation (conversation_id)
);

-- Message attachments
CREATE TABLE message_attachments (
    message_id BIGINT NOT NULL,
    attachment_url VARCHAR(500) NOT NULL,
    FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE
);

-- Trade events
CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    industry VARCHAR(100),
    location VARCHAR(255),
    country VARCHAR(100),
    start_date DATE,
    end_date DATE,
    website VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_events_dates (start_date, end_date)
);

-- Event participants
CREATE TABLE event_participants (
    event_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, company_id),
    FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
);

-- Promotions
CREATE TABLE promotions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    type ENUM('FEATURED', 'BANNER', 'SPOTLIGHT') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Search logs
CREATE TABLE search_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    query VARCHAR(255) NOT NULL,
    results_count INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Search log filters
CREATE TABLE search_log_filters (
    search_log_id BIGINT NOT NULL,
    filter_key VARCHAR(50) NOT NULL,
    filter_value VARCHAR(255),
    PRIMARY KEY (search_log_id, filter_key),
    FOREIGN KEY (search_log_id) REFERENCES search_logs(id) ON DELETE CASCADE
);

-- Add foreign key constraint for users.company_id after companies table is created
ALTER TABLE users ADD CONSTRAINT fk_users_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE SET NULL;

-- Insert default categories
INSERT INTO product_categories (name, slug) VALUES
('Electronics', 'electronics'),
('Textiles', 'textiles'),
('Food & Beverages', 'food-beverages'),
('Machinery', 'machinery'),
('Chemicals', 'chemicals'),
('Agriculture', 'agriculture'),
('Construction', 'construction'),
('Automotive', 'automotive'),
('Healthcare', 'healthcare'),
('Consumer Goods', 'consumer-goods');

-- Audit logs
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action_type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    description TEXT,
    ip_address VARCHAR(50),
    user_agent TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_action (action_type),
    INDEX idx_audit_entity (entity_type, entity_id)
);

-- Escrow payments
CREATE TABLE escrow_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rfq_id BIGINT,
    shipment_id BIGINT,
    payer_id BIGINT NOT NULL,
    payee_id BIGINT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    released_amount DECIMAL(12,2) DEFAULT 0,
    held_amount DECIMAL(12,2),
    platform_fee DECIMAL(12,2),
    platform_fee_percent DECIMAL(5,2),
    currency VARCHAR(3) DEFAULT 'USD',
    status ENUM('PENDING', 'PAYMENT_INITIATED', 'FUNDED', 'PARTIALLY_RELEASED', 'FULLY_RELEASED', 'DISPUTED', 'REFUNDED', 'CANCELLED') DEFAULT 'PENDING',
    stripe_payment_intent_id VARCHAR(255),
    stripe_transfer_group VARCHAR(255),
    stripe_charge_id VARCHAR(255),
    stripe_client_secret VARCHAR(255),
    stripe_customer_id VARCHAR(255),
    funded_at TIMESTAMP NULL,
    refund_reason VARCHAR(255),
    stripe_refund_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (rfq_id) REFERENCES rfqs(id) ON DELETE SET NULL,
    FOREIGN KEY (shipment_id) REFERENCES shipments(id) ON DELETE SET NULL,
    FOREIGN KEY (payer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (payee_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_escrow_status (status),
    INDEX idx_escrow_payer (payer_id),
    INDEX idx_escrow_payee (payee_id)
);

-- Payment milestones
CREATE TABLE payment_milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    escrow_id BIGINT NOT NULL,
    milestone_type VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    amount DECIMAL(12,2) NOT NULL,
    percentage DECIMAL(5,2),
    sequence_order INT,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'RELEASED', 'DISPUTED') DEFAULT 'PENDING',
    completed_at TIMESTAMP NULL,
    completed_by BIGINT,
    released_at TIMESTAMP NULL,
    released_by BIGINT,
    notes TEXT,
    required_document_type VARCHAR(100),
    document_id BIGINT,
    stripe_transfer_id VARCHAR(255),
    stripe_transfer_status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (escrow_id) REFERENCES escrow_payments(id) ON DELETE CASCADE,
    FOREIGN KEY (completed_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (released_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE SET NULL,
    INDEX idx_milestone_escrow (escrow_id),
    INDEX idx_milestone_status (status)
);
