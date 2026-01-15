-- Investor Grade Features Schema
-- V6__investor_grade_features.sql

-- 1. Subscription Module
CREATE TABLE subscription_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    monthly_price DECIMAL(19, 2) NOT NULL,
    yearly_price DECIMAL(19, 2) NOT NULL,
    rfq_limit INTEGER NOT NULL,
    product_limit INTEGER NOT NULL,
    commission_rate DOUBLE NOT NULL,
    features_json TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE company_subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT UNIQUE NOT NULL,
    plan_id BIGINT NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    is_auto_renew BOOLEAN DEFAULT TRUE,
    status VARCHAR(20) NOT NULL, -- ACTIVE, CANCELED, EXPIRED, PAST_DUE
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id),
    FOREIGN KEY (plan_id) REFERENCES subscription_plans(id)
);

-- 2. Referral & Promo Module
CREATE TABLE referrals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    referrer_company_id BIGINT NOT NULL,
    referred_company_id BIGINT UNIQUE NOT NULL,
    referral_code VARCHAR(50) NOT NULL,
    reward_amount DECIMAL(19, 2),
    is_reward_paid BOOLEAN DEFAULT FALSE,
    conversion_date TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, CONVERTED, EXPIRED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (referrer_company_id) REFERENCES companies(id),
    FOREIGN KEY (referred_company_id) REFERENCES companies(id),
    INDEX idx_referral_code (referral_code)
);

CREATE TABLE promo_codes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    type VARCHAR(20) NOT NULL, -- PERCENTAGE, FIXED_AMOUNT
    value DECIMAL(19, 2) NOT NULL,
    max_uses INTEGER,
    used_count INTEGER DEFAULT 0,
    expiry_date TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 3. Revenue & Monetization Invoices
CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(50) UNIQUE NOT NULL,
    company_id BIGINT NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    tax DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    issue_date TIMESTAMP NOT NULL,
    due_date TIMESTAMP NOT NULL,
    paid_date TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL, -- DRAFT, OPEN, PAID, UNCOLLECTIBLE, VOID
    stripe_invoice_id VARCHAR(255),
    pdf_url VARCHAR(511),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id),
    INDEX idx_invoice_number (invoice_number)
);

-- 4. Operational Readiness & Analytics
CREATE TABLE system_flags (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    flag_key VARCHAR(100) UNIQUE NOT NULL,
    flag_value VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    is_enabled BOOLEAN DEFAULT TRUE,
    flag_type VARCHAR(50) NOT NULL, -- FEATURE_FLAG, ENVIRONMENT_TOGGLE, MAINTENANCE_MODE
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE admin_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    metric_name VARCHAR(100) NOT NULL,
    metric_value DECIMAL(19, 4) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    period VARCHAR(20), -- DAILY, WEEKLY, MONTHLY
    metadata_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_metric_name_time (metric_name, timestamp)
);

-- Seed Initial Plans
INSERT INTO subscription_plans (name, monthly_price, yearly_price, rfq_limit, product_limit, commission_rate, features_json) VALUES
('FREE', 0.00, 0.00, 5, 10, 5.0, '{"chat": true, "rfq": true}'),
('PRO', 99.00, 990.00, 50, 100, 3.0, '{"chat": true, "rfq": true, "verified_badge": true, "analytics": true}'),
('ENTERPRISE', 499.00, 4990.00, 999999, 999999, 2.0, '{"chat": true, "rfq": true, "verified_badge": true, "analytics": true, "priority_support": true, "dedicated_manager": true}');

-- Seed Initial Operational Flags
INSERT INTO system_flags (flag_key, flag_value, description, flag_type) VALUES
('maintenance_mode', 'false', 'Global maintenance mode', 'MAINTENANCE_MODE'),
('referral_system_enabled', 'true', 'Enable referral system', 'FEATURE_FLAG'),
('registration_open', 'true', 'Allow new user registrations', 'ENVIRONMENT_TOGGLE');

-- Add Growth Fields to Companies
ALTER TABLE companies ADD COLUMN cohort VARCHAR(50);
ALTER TABLE companies ADD COLUMN profile_completeness INTEGER DEFAULT 0;
ALTER TABLE companies ADD COLUMN is_featured BOOLEAN DEFAULT FALSE;
ALTER TABLE companies ADD COLUMN featured_until TIMESTAMP NULL;
