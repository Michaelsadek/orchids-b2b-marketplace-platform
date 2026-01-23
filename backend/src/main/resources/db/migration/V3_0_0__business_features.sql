-- ============================================================
-- Teleport B2B Marketplace - Business Features Schema
-- Includes: Anti-Fraud, Freight Calculator, Unclaimed Cargo,
--           Subscriptions, Trade Events
-- ============================================================

-- ============================================================
-- PHASE 1: ANTI-FRAUD & SECURITY TABLES
-- ============================================================

-- Bank Account Verification (via Plaid/Stripe)
CREATE TABLE IF NOT EXISTS bank_accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    company_id BIGINT REFERENCES companies(id),
    
    -- Plaid/Stripe identifiers
    plaid_account_id VARCHAR(255),
    stripe_bank_account_id VARCHAR(255),
    
    -- Account details (masked)
    account_name VARCHAR(255),
    account_type VARCHAR(50), -- checking, savings, business
    institution_name VARCHAR(255),
    institution_id VARCHAR(100),
    account_mask VARCHAR(10), -- Last 4 digits
    
    -- Verification
    verification_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, VERIFIED, FAILED, EXPIRED
    verified_at TIMESTAMP,
    verification_method VARCHAR(50), -- PLAID_INSTANT, MICRO_DEPOSITS, MANUAL
    name_match_score DECIMAL(5,2), -- 0-100 how well name matches user/company
    
    -- Risk indicators
    is_primary BOOLEAN DEFAULT FALSE,
    risk_flags TEXT[], -- Array of risk indicators
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES users(id),
    
    CONSTRAINT check_owner CHECK (user_id IS NOT NULL OR company_id IS NOT NULL)
);

CREATE INDEX idx_bank_accounts_user ON bank_accounts(user_id);
CREATE INDEX idx_bank_accounts_company ON bank_accounts(company_id);
CREATE INDEX idx_bank_accounts_status ON bank_accounts(verification_status);

-- Device Fingerprints (for fraud detection)
CREATE TABLE IF NOT EXISTS device_fingerprints (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    
    -- Fingerprint data
    fingerprint_hash VARCHAR(255) NOT NULL,
    browser_hash VARCHAR(255),
    canvas_hash VARCHAR(255),
    webgl_hash VARCHAR(255),
    
    -- Device info
    user_agent TEXT,
    platform VARCHAR(100),
    screen_resolution VARCHAR(50),
    timezone VARCHAR(100),
    language VARCHAR(50),
    
    -- Network info
    ip_address VARCHAR(45),
    ip_country VARCHAR(2),
    ip_city VARCHAR(100),
    ip_asn VARCHAR(100),
    
    -- Risk indicators
    is_vpn BOOLEAN DEFAULT FALSE,
    is_tor BOOLEAN DEFAULT FALSE,
    is_proxy BOOLEAN DEFAULT FALSE,
    is_datacenter BOOLEAN DEFAULT FALSE,
    risk_score INT DEFAULT 0, -- 0-100
    
    -- Usage tracking
    first_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    login_count INT DEFAULT 1,
    
    -- Flags
    is_trusted BOOLEAN DEFAULT FALSE,
    is_blocked BOOLEAN DEFAULT FALSE,
    block_reason VARCHAR(255)
);

CREATE INDEX idx_device_fingerprints_user ON device_fingerprints(user_id);
CREATE INDEX idx_device_fingerprints_hash ON device_fingerprints(fingerprint_hash);
CREATE INDEX idx_device_fingerprints_ip ON device_fingerprints(ip_address);

-- Cross-account detection (same device, multiple accounts)
CREATE TABLE IF NOT EXISTS device_account_links (
    id BIGSERIAL PRIMARY KEY,
    fingerprint_hash VARCHAR(255) NOT NULL,
    user_id BIGINT REFERENCES users(id),
    ip_address VARCHAR(45),
    first_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(fingerprint_hash, user_id)
);

CREATE INDEX idx_device_links_fingerprint ON device_account_links(fingerprint_hash);

-- Sanctions Screening Results
CREATE TABLE IF NOT EXISTS sanctions_checks (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL, -- USER, COMPANY
    entity_id BIGINT NOT NULL,
    entity_name VARCHAR(255),
    entity_country VARCHAR(2),
    
    -- Check details
    check_type VARCHAR(50) NOT NULL, -- OFAC, EU, UN, PEP, ADVERSE_MEDIA
    provider VARCHAR(100), -- ComplyAdvantage, Comply, etc.
    
    -- Results
    result VARCHAR(50) NOT NULL, -- CLEAR, POTENTIAL_MATCH, CONFIRMED_MATCH
    match_score DECIMAL(5,2), -- Confidence 0-100
    match_details JSONB, -- Full match data from provider
    matched_lists TEXT[], -- Which lists matched
    
    -- Actions
    reviewed_by BIGINT REFERENCES users(id),
    reviewed_at TIMESTAMP,
    review_decision VARCHAR(50), -- CLEARED, BLOCKED, ESCALATED
    review_notes TEXT,
    
    -- Scheduling
    checked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    next_check_due TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_sanctions_entity ON sanctions_checks(entity_type, entity_id);
CREATE INDEX idx_sanctions_result ON sanctions_checks(result);
CREATE INDEX idx_sanctions_next_check ON sanctions_checks(next_check_due) WHERE is_active = TRUE;

-- ============================================================
-- PHASE 2: FREIGHT CALCULATOR TABLES
-- ============================================================

-- Freight Quotes
CREATE TABLE IF NOT EXISTS freight_quotes (
    id BIGSERIAL PRIMARY KEY,
    
    -- Link to order/RFQ
    rfq_id BIGINT REFERENCES rfqs(id),
    order_id BIGINT REFERENCES orders(id),
    requested_by BIGINT REFERENCES users(id),
    
    -- Route
    origin_port VARCHAR(100),
    origin_country VARCHAR(2),
    destination_port VARCHAR(100),
    destination_country VARCHAR(2),
    
    -- Shipment details
    transport_mode VARCHAR(20) NOT NULL, -- SEA, AIR, RAIL, ROAD
    container_type VARCHAR(20), -- 20FT, 40FT, 40HC, LCL
    weight_kg DECIMAL(12,2),
    volume_cbm DECIMAL(12,3),
    is_hazardous BOOLEAN DEFAULT FALSE,
    commodity_description TEXT,
    
    -- Quote details
    carrier_name VARCHAR(100),
    carrier_code VARCHAR(20),
    quoted_price DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    transit_days INT,
    valid_until TIMESTAMP,
    
    -- Provider details
    quote_provider VARCHAR(50), -- FREIGHTOS, XENETA, FLEXPORT, MANUAL
    provider_quote_id VARCHAR(100),
    
    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, EXPIRED, BOOKED, CANCELLED
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_freight_quotes_rfq ON freight_quotes(rfq_id);
CREATE INDEX idx_freight_quotes_order ON freight_quotes(order_id);
CREATE INDEX idx_freight_quotes_route ON freight_quotes(origin_port, destination_port);

-- Freight Bookings
CREATE TABLE IF NOT EXISTS freight_bookings (
    id BIGSERIAL PRIMARY KEY,
    quote_id BIGINT REFERENCES freight_quotes(id),
    order_id BIGINT REFERENCES orders(id),
    booked_by BIGINT REFERENCES users(id),
    
    -- Booking details
    booking_reference VARCHAR(100),
    carrier_booking_id VARCHAR(100),
    
    -- Financials
    total_cost DECIMAL(12,2),
    our_commission DECIMAL(10,2),
    commission_rate DECIMAL(5,4), -- e.g., 0.05 for 5%
    
    -- Status
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, CONFIRMED, IN_TRANSIT, DELIVERED, CANCELLED
    
    -- Dates
    pickup_date DATE,
    estimated_arrival DATE,
    actual_arrival DATE,
    
    -- Documents
    bill_of_lading VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_freight_bookings_order ON freight_bookings(order_id);
CREATE INDEX idx_freight_bookings_status ON freight_bookings(status);

-- Load Calculations (container optimization)
CREATE TABLE IF NOT EXISTS load_calculations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    rfq_id BIGINT REFERENCES rfqs(id),
    
    -- Container
    container_type VARCHAR(20) NOT NULL,
    container_length_cm INT,
    container_width_cm INT,
    container_height_cm INT,
    max_weight_kg DECIMAL(10,2),
    
    -- Calculation results
    items_data JSONB, -- Array of items with dimensions
    layout_3d JSONB, -- 3D positioning of items
    utilization_percent DECIMAL(5,2),
    total_weight_kg DECIMAL(10,2),
    remaining_volume_cbm DECIMAL(10,3),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- PHASE 3: UNCLAIMED CARGO MARKETPLACE
-- ============================================================

CREATE TABLE IF NOT EXISTS unclaimed_cargo (
    id BIGSERIAL PRIMARY KEY,
    
    -- Seller (warehouse, port, shipping company)
    seller_company_id BIGINT REFERENCES companies(id),
    contact_user_id BIGINT REFERENCES users(id),
    
    -- Cargo details
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    commodity_code VARCHAR(20), -- HS code
    
    -- Condition
    condition VARCHAR(50), -- NEW, LIKE_NEW, DAMAGED, UNKNOWN
    condition_notes TEXT,
    
    -- Quantities
    quantity INT DEFAULT 1,
    unit VARCHAR(50), -- PALLETS, CONTAINERS, PIECES
    weight_kg DECIMAL(12,2),
    volume_cbm DECIMAL(12,3),
    
    -- Location
    current_location VARCHAR(255),
    port_name VARCHAR(100),
    warehouse_name VARCHAR(100),
    country VARCHAR(2),
    
    -- Timing
    days_at_location INT,
    demurrage_per_day DECIMAL(10,2),
    available_until DATE,
    
    -- Pricing
    original_value DECIMAL(12,2),
    asking_price DECIMAL(12,2),
    discount_percent DECIMAL(5,2),
    currency VARCHAR(3) DEFAULT 'USD',
    is_negotiable BOOLEAN DEFAULT TRUE,
    
    -- Status
    status VARCHAR(50) DEFAULT 'AVAILABLE', -- AVAILABLE, RESERVED, SOLD, WITHDRAWN
    
    -- Media
    images TEXT[], -- Array of image URLs
    documents TEXT[], -- Manifest, customs docs, etc.
    
    -- Metadata
    view_count INT DEFAULT 0,
    inquiry_count INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_unclaimed_cargo_status ON unclaimed_cargo(status);
CREATE INDEX idx_unclaimed_cargo_country ON unclaimed_cargo(country);
CREATE INDEX idx_unclaimed_cargo_category ON unclaimed_cargo(category);

-- Unclaimed Cargo Inquiries
CREATE TABLE IF NOT EXISTS unclaimed_cargo_inquiries (
    id BIGSERIAL PRIMARY KEY,
    cargo_id BIGINT REFERENCES unclaimed_cargo(id),
    buyer_user_id BIGINT REFERENCES users(id),
    buyer_company_id BIGINT REFERENCES companies(id),
    
    message TEXT,
    offered_price DECIMAL(12,2),
    
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, ACCEPTED, REJECTED, EXPIRED
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- PHASE 5: SUBSCRIPTION & REVENUE SYSTEM
-- ============================================================

-- Subscription Plans
CREATE TABLE IF NOT EXISTS subscription_plans (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL, -- FREE, PROFESSIONAL, ENTERPRISE
    
    -- Pricing
    monthly_price DECIMAL(10,2),
    annual_price DECIMAL(10,2),
    currency VARCHAR(3) DEFAULT 'USD',
    
    -- Commission rates
    transaction_commission_rate DECIMAL(5,4), -- e.g., 0.05 for 5%
    freight_commission_rate DECIMAL(5,4),
    
    -- Limits
    max_products INT,
    max_rfq_responses_per_month INT,
    max_team_members INT,
    
    -- Features (as flags)
    features JSONB, -- {"analytics": true, "priority_support": true, ...}
    
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default plans
INSERT INTO subscription_plans (name, code, monthly_price, annual_price, transaction_commission_rate, freight_commission_rate, max_products, max_rfq_responses_per_month, max_team_members, features) VALUES
('Free', 'FREE', 0, 0, 0.05, 0.10, 10, 5, 1, '{"basic_analytics": true}'),
('Professional', 'PROFESSIONAL', 99, 990, 0.03, 0.07, 100, 50, 5, '{"analytics": true, "priority_listing": true, "export_data": true}'),
('Enterprise', 'ENTERPRISE', 499, 4990, 0.02, 0.05, -1, -1, -1, '{"analytics": true, "priority_support": true, "dedicated_manager": true, "api_access": true, "white_label": true}')
ON CONFLICT (code) DO NOTHING;

-- Company Subscriptions
CREATE TABLE IF NOT EXISTS company_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT REFERENCES companies(id) NOT NULL,
    plan_id BIGINT REFERENCES subscription_plans(id) NOT NULL,
    
    -- Billing
    billing_cycle VARCHAR(20), -- MONTHLY, ANNUAL
    stripe_subscription_id VARCHAR(100),
    stripe_customer_id VARCHAR(100),
    
    -- Status
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, PAST_DUE, CANCELLED, EXPIRED
    
    -- Dates
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    current_period_start TIMESTAMP,
    current_period_end TIMESTAMP,
    cancelled_at TIMESTAMP,
    
    -- Usage this period
    products_used INT DEFAULT 0,
    rfq_responses_used INT DEFAULT 0,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_company_subscription_active ON company_subscriptions(company_id) WHERE status = 'ACTIVE';

-- Transaction Fees
CREATE TABLE IF NOT EXISTS transaction_fees (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    escrow_id BIGINT REFERENCES escrow_payments(id),
    
    -- Parties
    seller_company_id BIGINT REFERENCES companies(id),
    buyer_company_id BIGINT REFERENCES companies(id),
    
    -- Amounts
    transaction_amount DECIMAL(14,2),
    fee_rate DECIMAL(5,4),
    fee_amount DECIMAL(12,2),
    currency VARCHAR(3) DEFAULT 'USD',
    
    -- Collection
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, COLLECTED, WAIVED, REFUNDED
    collected_at TIMESTAMP,
    stripe_transfer_id VARCHAR(100),
    
    -- Audit
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_transaction_fees_order ON transaction_fees(order_id);
CREATE INDEX idx_transaction_fees_seller ON transaction_fees(seller_company_id);

-- ============================================================
-- PHASE 6: TRADE EVENT CALENDAR
-- ============================================================

CREATE TABLE IF NOT EXISTS trade_events (
    id BIGSERIAL PRIMARY KEY,
    
    -- Event details
    title VARCHAR(255) NOT NULL,
    description TEXT,
    event_type VARCHAR(50), -- TRADE_SHOW, CONFERENCE, WEBINAR, NETWORKING
    industry VARCHAR(100),
    
    -- Location
    venue_name VARCHAR(255),
    address TEXT,
    city VARCHAR(100),
    country VARCHAR(2),
    is_virtual BOOLEAN DEFAULT FALSE,
    virtual_link VARCHAR(500),
    
    -- Timing
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    timezone VARCHAR(50),
    
    -- Organizer
    organizer_name VARCHAR(255),
    organizer_company_id BIGINT REFERENCES companies(id),
    website VARCHAR(500),
    
    -- Pricing
    is_free BOOLEAN DEFAULT FALSE,
    ticket_price DECIMAL(10,2),
    currency VARCHAR(3) DEFAULT 'USD',
    
    -- Featured (paid promotion)
    is_featured BOOLEAN DEFAULT FALSE,
    featured_until TIMESTAMP,
    featured_fee_paid DECIMAL(10,2),
    
    -- Media
    banner_image VARCHAR(500),
    logo_image VARCHAR(500),
    
    -- Stats
    view_count INT DEFAULT 0,
    registration_count INT DEFAULT 0,
    
    status VARCHAR(50) DEFAULT 'UPCOMING', -- UPCOMING, ONGOING, COMPLETED, CANCELLED
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trade_events_date ON trade_events(start_date);
CREATE INDEX idx_trade_events_country ON trade_events(country);
CREATE INDEX idx_trade_events_industry ON trade_events(industry);
CREATE INDEX idx_trade_events_featured ON trade_events(is_featured) WHERE is_featured = TRUE;

-- Event Registrations
CREATE TABLE IF NOT EXISTS trade_event_registrations (
    id BIGSERIAL PRIMARY KEY,
    event_id BIGINT REFERENCES trade_events(id),
    user_id BIGINT REFERENCES users(id),
    company_id BIGINT REFERENCES companies(id),
    
    -- Registration details
    ticket_type VARCHAR(50), -- ATTENDEE, EXHIBITOR, SPEAKER, VIP
    registration_code VARCHAR(50),
    
    -- Status
    status VARCHAR(50) DEFAULT 'REGISTERED', -- REGISTERED, CONFIRMED, ATTENDED, CANCELLED
    
    -- Payment
    amount_paid DECIMAL(10,2),
    stripe_payment_id VARCHAR(100),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_event_registrations_event ON trade_event_registrations(event_id);
CREATE INDEX idx_event_registrations_user ON trade_event_registrations(user_id);
