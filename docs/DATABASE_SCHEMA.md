# Teleport B2B Marketplace - Database Schema

## Overview

This document describes the database schema for the Teleport B2B Import-Export Marketplace platform. The database uses MySQL 8.0+ with InnoDB engine for ACID compliance.

---

## Entity Relationship Diagram

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│    Users     │────<│   Companies  │────<│   Products   │
└──────────────┘     └──────────────┘     └──────────────┘
       │                    │                    │
       │                    │                    │
       ▼                    ▼                    ▼
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│   Documents  │     │ Verification │     │     RFQs     │
└──────────────┘     │   Requests   │     └──────────────┘
                     └──────────────┘            │
                                                 │
                                                 ▼
                                          ┌──────────────┐
                                          │    Quotes    │
                                          └──────────────┘
                                                 │
                                                 ▼
                                          ┌──────────────┐
                                          │    Orders    │
                                          └──────────────┘
                                                 │
                            ┌────────────────────┼────────────────────┐
                            ▼                    ▼                    ▼
                     ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
                     │    Escrow    │     │  Shipments   │     │   Messages   │
                     └──────────────┘     └──────────────┘     └──────────────┘
                            │
                            ▼
                     ┌──────────────┐
                     │  Milestones  │
                     └──────────────┘
```

---

## Core Tables

### users
Primary user accounts for both individuals and company representatives.

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    email_hash VARCHAR(64) NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role ENUM('BUYER', 'SELLER', 'ADMIN', 'SUPPORT') NOT NULL,
    verification_status ENUM('NOT_STARTED', 'PENDING', 'IN_PROGRESS', 'VERIFIED', 'REJECTED') DEFAULT 'NOT_STARTED',
    is_active BOOLEAN DEFAULT TRUE,
    mfa_enabled BOOLEAN DEFAULT FALSE,
    mfa_secret VARCHAR(255),
    mfa_required BOOLEAN DEFAULT FALSE,
    profile_image_url VARCHAR(500),
    company_id BIGINT REFERENCES companies(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_email_hash (email_hash),
    INDEX idx_company (company_id),
    INDEX idx_role (role),
    INDEX idx_verification (verification_status)
);
```

### companies
Business entities registered on the platform.

```sql
CREATE TABLE companies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    registration_number VARCHAR(100) NOT NULL UNIQUE,
    tax_id VARCHAR(100),
    business_type ENUM('MANUFACTURER', 'DISTRIBUTOR', 'WHOLESALER', 'RETAILER', 'TRADING_COMPANY', 'AGENT', 'OTHER'),
    country VARCHAR(3) NOT NULL,  -- ISO 3166-1 alpha-3
    city VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    postal_code VARCHAR(20),
    phone VARCHAR(20) NOT NULL,
    website VARCHAR(255),
    description TEXT,
    year_established INT,
    employee_count VARCHAR(50),
    annual_revenue VARCHAR(50),
    logo_url VARCHAR(500),
    verification_status ENUM('NOT_STARTED', 'PENDING', 'IN_PROGRESS', 'VERIFIED', 'REJECTED') DEFAULT 'NOT_STARTED',
    verified_at TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    trust_score DECIMAL(3,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_country (country),
    INDEX idx_verification (verification_status),
    INDEX idx_business_type (business_type),
    INDEX idx_trust_score (trust_score)
);
```

### company_documents
Verification documents uploaded by companies.

```sql
CREATE TABLE company_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    document_type ENUM('BUSINESS_REGISTRATION', 'TAX_CERTIFICATE', 'IMPORT_EXPORT_LICENSE', 'BANK_STATEMENT', 'OTHER') NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_hash VARCHAR(64) NOT NULL,  -- SHA-256 for integrity
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    rejection_reason TEXT,
    reviewed_by BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMP,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at DATE,
    
    INDEX idx_company (company_id),
    INDEX idx_status (status),
    INDEX idx_type (document_type)
);
```

---

## Product & RFQ Tables

### products
Product listings by sellers.

```sql
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(100) NOT NULL,
    subcategory VARCHAR(100),
    sku VARCHAR(100),
    price DECIMAL(15,2),
    currency VARCHAR(3) DEFAULT 'USD',
    minimum_order INT,
    unit VARCHAR(50),
    lead_time_days INT,
    origin_country VARCHAR(3),
    certifications JSON,  -- ["ISO 9001", "CE", "FDA"]
    specifications JSON,
    images JSON,  -- Array of image URLs
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_company (company_id),
    INDEX idx_category (category),
    INDEX idx_active (is_active),
    FULLTEXT idx_search (name, description)
);
```

### rfqs
Request for Quotations from buyers.

```sql
CREATE TABLE rfqs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reference_number VARCHAR(50) NOT NULL UNIQUE,
    buyer_id BIGINT NOT NULL REFERENCES users(id),
    company_id BIGINT REFERENCES companies(id),
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(100) NOT NULL,
    quantity DECIMAL(15,2) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    target_price DECIMAL(15,2),
    currency VARCHAR(3) DEFAULT 'USD',
    delivery_date DATE,
    destination_country VARCHAR(3) NOT NULL,
    destination_port VARCHAR(100),
    incoterm VARCHAR(10),
    certifications_required JSON,
    additional_requirements TEXT,
    visibility ENUM('PUBLIC', 'PRIVATE', 'INVITED') DEFAULT 'PUBLIC',
    status ENUM('DRAFT', 'OPEN', 'CLOSED', 'AWARDED', 'CANCELLED') DEFAULT 'OPEN',
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_buyer (buyer_id),
    INDEX idx_status (status),
    INDEX idx_category (category),
    INDEX idx_expires (expires_at),
    FULLTEXT idx_search (title, description)
);
```

### rfq_documents
Documents attached to RFQs.

```sql
CREATE TABLE rfq_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rfq_id BIGINT NOT NULL REFERENCES rfqs(id),
    document_type ENUM('SPECIFICATIONS', 'DRAWINGS', 'SAMPLES', 'OTHER') NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_rfq (rfq_id)
);
```

### quotes
Supplier responses to RFQs.

```sql
CREATE TABLE quotes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    rfq_id BIGINT NOT NULL REFERENCES rfqs(id),
    seller_id BIGINT NOT NULL REFERENCES users(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    unit_price DECIMAL(15,4) NOT NULL,
    total_price DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    quantity DECIMAL(15,2) NOT NULL,
    delivery_days INT NOT NULL,
    valid_until DATE NOT NULL,
    incoterm VARCHAR(10),
    payment_terms VARCHAR(100),
    notes TEXT,
    terms_and_conditions TEXT,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'EXPIRED', 'WITHDRAWN') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_rfq (rfq_id),
    INDEX idx_seller (seller_id),
    INDEX idx_status (status),
    UNIQUE idx_rfq_seller (rfq_id, company_id)
);
```

---

## Order & Transaction Tables

### orders
Purchase orders created from accepted quotes.

```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    quote_id BIGINT NOT NULL REFERENCES quotes(id),
    buyer_id BIGINT NOT NULL REFERENCES users(id),
    buyer_company_id BIGINT REFERENCES companies(id),
    seller_id BIGINT NOT NULL REFERENCES users(id),
    seller_company_id BIGINT NOT NULL REFERENCES companies(id),
    product_description TEXT NOT NULL,
    quantity DECIMAL(15,2) NOT NULL,
    unit_price DECIMAL(15,4) NOT NULL,
    total_amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    shipping_address JSON NOT NULL,
    incoterm VARCHAR(10),
    payment_terms VARCHAR(100),
    status ENUM('PENDING', 'CONFIRMED', 'IN_PRODUCTION', 'QUALITY_CHECK', 'SHIPPED', 'IN_TRANSIT', 'CUSTOMS', 'DELIVERED', 'COMPLETED', 'CANCELLED', 'DISPUTED') DEFAULT 'PENDING',
    expected_delivery DATE,
    actual_delivery DATE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_buyer (buyer_id),
    INDEX idx_seller (seller_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
);
```

### order_documents
Transaction-level documents for orders.

```sql
CREATE TABLE order_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    uploaded_by BIGINT NOT NULL REFERENCES users(id),
    document_type ENUM('COMMERCIAL_INVOICE', 'PROFORMA_INVOICE', 'BILL_OF_LADING', 'CERTIFICATE_OF_ORIGIN', 'PACKING_LIST', 'QUALITY_INSPECTION', 'CUSTOMS_DECLARATION', 'IMPORT_LICENSE', 'EXPORT_LICENSE', 'INSURANCE_CERTIFICATE', 'OTHER') NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    file_hash VARCHAR(64) NOT NULL,
    status ENUM('PENDING', 'VERIFIED', 'REJECTED') DEFAULT 'PENDING',
    rejection_reason TEXT,
    verified_by BIGINT REFERENCES users(id),
    verified_at TIMESTAMP,
    required_for_milestone BIGINT REFERENCES escrow_milestones(id),
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_order (order_id),
    INDEX idx_type (document_type),
    INDEX idx_status (status)
);
```

---

## Escrow Tables

### escrows
Escrow accounts for secure payments.

```sql
CREATE TABLE escrows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    escrow_number VARCHAR(50) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id),
    buyer_id BIGINT NOT NULL REFERENCES users(id),
    seller_id BIGINT NOT NULL REFERENCES users(id),
    total_amount DECIMAL(15,2) NOT NULL,
    released_amount DECIMAL(15,2) DEFAULT 0,
    held_amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    status ENUM('PENDING_FUNDING', 'FUNDED', 'PARTIALLY_RELEASED', 'FULLY_RELEASED', 'REFUNDED', 'DISPUTED') DEFAULT 'PENDING_FUNDING',
    funded_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_order (order_id),
    INDEX idx_buyer (buyer_id),
    INDEX idx_seller (seller_id),
    INDEX idx_status (status)
);
```

### escrow_milestones
Payment milestones within an escrow.

```sql
CREATE TABLE escrow_milestones (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    escrow_id BIGINT NOT NULL REFERENCES escrows(id),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    amount DECIMAL(15,2) NOT NULL,
    percentage DECIMAL(5,2),
    sequence_order INT NOT NULL,
    status ENUM('PENDING', 'READY', 'RELEASED', 'DISPUTED') DEFAULT 'PENDING',
    documents_required JSON,  -- ["QUALITY_INSPECTION", "PACKING_LIST"]
    due_date DATE,
    released_at TIMESTAMP,
    released_by BIGINT REFERENCES users(id),
    mfa_verified BOOLEAN DEFAULT FALSE,
    release_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_escrow (escrow_id),
    INDEX idx_status (status)
);
```

### escrow_transactions
Financial transactions within escrow.

```sql
CREATE TABLE escrow_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    escrow_id BIGINT NOT NULL REFERENCES escrows(id),
    milestone_id BIGINT REFERENCES escrow_milestones(id),
    transaction_type ENUM('FUND', 'RELEASE', 'REFUND', 'FEE') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    reference_number VARCHAR(100),
    payment_method VARCHAR(50),
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'PENDING',
    processed_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_escrow (escrow_id),
    INDEX idx_type (transaction_type),
    INDEX idx_status (status)
);
```

### disputes
Escrow disputes between parties.

```sql
CREATE TABLE disputes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    escrow_id BIGINT NOT NULL REFERENCES escrows(id),
    raised_by BIGINT NOT NULL REFERENCES users(id),
    reason ENUM('QUALITY_ISSUE', 'DELIVERY_DELAY', 'WRONG_PRODUCT', 'DAMAGED_GOODS', 'QUANTITY_MISMATCH', 'PAYMENT_ISSUE', 'OTHER') NOT NULL,
    description TEXT NOT NULL,
    status ENUM('OPEN', 'UNDER_REVIEW', 'MEDIATION', 'RESOLVED_BUYER', 'RESOLVED_SELLER', 'CLOSED') DEFAULT 'OPEN',
    resolution TEXT,
    resolved_by BIGINT REFERENCES users(id),
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_escrow (escrow_id),
    INDEX idx_status (status)
);
```

---

## Shipment Tables

### shipments
Shipment tracking for orders.

```sql
CREATE TABLE shipments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    shipment_number VARCHAR(50) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    carrier VARCHAR(100),
    tracking_number VARCHAR(100),
    origin_port VARCHAR(100),
    origin_country VARCHAR(3),
    destination_port VARCHAR(100),
    destination_country VARCHAR(3),
    mode_of_transport ENUM('SEA', 'AIR', 'RAIL', 'ROAD', 'MULTIMODAL') DEFAULT 'SEA',
    container_number VARCHAR(50),
    container_type VARCHAR(20),
    weight_kg DECIMAL(10,2),
    volume_cbm DECIMAL(10,2),
    status ENUM('BOOKED', 'PICKED_UP', 'DEPARTED_ORIGIN', 'IN_TRANSIT', 'ARRIVED_PORT', 'CUSTOMS_CLEARANCE', 'OUT_FOR_DELIVERY', 'DELIVERED') DEFAULT 'BOOKED',
    estimated_departure DATE,
    actual_departure DATE,
    estimated_arrival DATE,
    actual_arrival DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_order (order_id),
    INDEX idx_tracking (tracking_number),
    INDEX idx_status (status)
);
```

### shipment_events
Tracking events for shipments.

```sql
CREATE TABLE shipment_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    shipment_id BIGINT NOT NULL REFERENCES shipments(id),
    status VARCHAR(50) NOT NULL,
    location VARCHAR(200),
    description TEXT,
    event_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_shipment (shipment_id),
    INDEX idx_event_time (event_time)
);
```

---

## Communication Tables

### messages
Direct messages between users.

```sql
CREATE TABLE messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL REFERENCES users(id),
    recipient_id BIGINT NOT NULL REFERENCES users(id),
    subject VARCHAR(255),
    body TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    related_order_id BIGINT REFERENCES orders(id),
    related_rfq_id BIGINT REFERENCES rfqs(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_conversation (conversation_id),
    INDEX idx_sender (sender_id),
    INDEX idx_recipient (recipient_id),
    INDEX idx_read (is_read)
);
```

---

## Audit & Security Tables

### audit_logs
Comprehensive audit trail for all actions.

```sql
CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100),
    old_value JSON,
    new_value JSON,
    ip_address VARCHAR(45),
    user_agent TEXT,
    session_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_user (user_id),
    INDEX idx_action (action),
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_created (created_at)
);
```

### dual_control_approvals
Two-person approval for sensitive operations.

```sql
CREATE TABLE dual_control_approvals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    action_type ENUM('ESCROW_RELEASE', 'LARGE_REFUND', 'ACCOUNT_SUSPENSION', 'CONFIGURATION_CHANGE') NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2),
    currency VARCHAR(3),
    requested_by BIGINT NOT NULL REFERENCES users(id),
    approved_by BIGINT REFERENCES users(id),
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED') DEFAULT 'PENDING',
    request_notes TEXT,
    approval_notes TEXT,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP,
    
    INDEX idx_status (status),
    INDEX idx_requested_by (requested_by),
    INDEX idx_entity (entity_type, entity_id)
);
```

### rate_limit_records
Rate limiting tracking.

```sql
CREATE TABLE rate_limit_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    identifier VARCHAR(100) NOT NULL,  -- IP or user ID
    endpoint VARCHAR(200) NOT NULL,
    request_count INT DEFAULT 1,
    window_start TIMESTAMP NOT NULL,
    blocked_until TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_identifier (identifier),
    INDEX idx_window (window_start),
    UNIQUE idx_identifier_endpoint_window (identifier, endpoint, window_start)
);
```

---

## Indexes & Performance

### Key Indexes

```sql
-- Composite indexes for common queries
CREATE INDEX idx_orders_buyer_status ON orders(buyer_id, status);
CREATE INDEX idx_orders_seller_status ON orders(seller_id, status);
CREATE INDEX idx_rfqs_status_expires ON rfqs(status, expires_at);
CREATE INDEX idx_escrows_status_amount ON escrows(status, total_amount);
CREATE INDEX idx_audit_user_action ON audit_logs(user_id, action, created_at);
```

### Full-Text Search

```sql
-- Full-text indexes for search functionality
ALTER TABLE products ADD FULLTEXT INDEX ft_products (name, description);
ALTER TABLE rfqs ADD FULLTEXT INDEX ft_rfqs (title, description);
ALTER TABLE companies ADD FULLTEXT INDEX ft_companies (name, description);
```

---

## Data Retention

| Table | Retention Period | Policy |
|-------|-----------------|--------|
| audit_logs | 7 years | Required for compliance |
| orders | 7 years | Tax/legal requirements |
| messages | 3 years | Archiving policy |
| escrow_transactions | 7 years | Financial records |
| shipment_events | 2 years | Operational data |
| rate_limit_records | 7 days | Cleanup job |
