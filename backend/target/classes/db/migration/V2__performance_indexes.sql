-- ============================================================
-- TradeHub B2B Marketplace - Database Performance Indexing
-- Version: 1.0
-- Target: MySQL 8.0+
-- ============================================================
-- 
-- EXECUTION ORDER:
-- 1. Run on a maintenance window or read replica first
-- 2. Monitor query performance after each index creation
-- 3. Use EXPLAIN ANALYZE to verify index usage
--
-- INDEX NAMING CONVENTION:
-- idx_{table}_{column(s)}_{purpose}
-- ============================================================

-- ============================================================
-- 1. PRODUCTS TABLE INDEXES
-- High-traffic table for search and catalog browsing
-- ============================================================

-- Composite index for product search by category and status
-- Covers: Category filtering, active product listings, pagination
CREATE INDEX idx_products_category_active_created 
ON products (category_id, is_active, created_at DESC);

-- Index for company product listings
-- Covers: Company profile product tabs, seller dashboards
CREATE INDEX idx_products_company_active 
ON products (company_id, is_active, created_at DESC);

-- Index for promoted products (homepage, featured sections)
CREATE INDEX idx_products_promoted 
ON products (is_promoted, promoted_until, is_active) 
WHERE is_promoted = TRUE;

-- Full-text search index for product search
-- Covers: Title and description keyword search
CREATE FULLTEXT INDEX idx_products_fulltext 
ON products (title, description);

-- Index for price range queries
CREATE INDEX idx_products_price_range 
ON products (price_min, price_max, currency);

-- Index for origin country filtering (trade compliance)
CREATE INDEX idx_products_origin 
ON products (origin_country, hs_code);


-- ============================================================
-- 2. RFQS TABLE INDEXES
-- Critical for RFQ matching and bid management
-- ============================================================

-- Composite index for RFQ listing by importer
-- Covers: User's RFQ dashboard, my RFQs page
CREATE INDEX idx_rfqs_importer_status_created 
ON rfqs (importer_id, status, created_at DESC);

-- Index for open RFQs discovery (exporters browsing)
-- Covers: RFQ marketplace, matching algorithms
CREATE INDEX idx_rfqs_status_category_closing 
ON rfqs (status, product_category, closing_date);

-- Index for destination country filtering
CREATE INDEX idx_rfqs_destination_status 
ON rfqs (destination_country, status, created_at DESC);

-- Full-text search for RFQ titles
CREATE FULLTEXT INDEX idx_rfqs_fulltext 
ON rfqs (title, description);


-- ============================================================
-- 3. RFQ_BIDS TABLE INDEXES
-- High-write table for bid submissions
-- ============================================================

-- Composite index for bids by RFQ (most common query)
CREATE INDEX idx_rfq_bids_rfq_created 
ON rfq_bids (rfq_id, created_at DESC);

-- Index for seller's submitted bids
CREATE INDEX idx_rfq_bids_bidder_status 
ON rfq_bids (bidder_id, status, created_at DESC);

-- Index for bid status filtering
CREATE INDEX idx_rfq_bids_status 
ON rfq_bids (status, created_at DESC);


-- ============================================================
-- 4. SHIPMENTS TABLE INDEXES
-- Critical for logistics tracking and status updates
-- ============================================================

-- Composite index for shipment tracking by participants
CREATE INDEX idx_shipments_importer_status 
ON shipments (importer_id, status, created_at DESC);

CREATE INDEX idx_shipments_exporter_status 
ON shipments (exporter_id, status, created_at DESC);

-- Index for shipping company dashboard
CREATE INDEX idx_shipments_company_status 
ON shipments (shipping_company_id, status, estimated_delivery);

-- Index for tracking number lookups (frequent external API calls)
CREATE UNIQUE INDEX idx_shipments_tracking 
ON shipments (tracking_number) 
WHERE tracking_number IS NOT NULL;

-- Index for route-based queries
CREATE INDEX idx_shipments_route 
ON shipments (origin, destination, mode);


-- ============================================================
-- 5. COMPANIES TABLE INDEXES
-- Used for supplier/buyer search and verification
-- ============================================================

-- Index for company search by type and verification
CREATE INDEX idx_companies_type_verified 
ON companies (business_type, verification_status, verified);

-- Index for country-based filtering
CREATE INDEX idx_companies_country_type 
ON companies (country, business_type, verification_status);

-- Full-text search for company profiles
CREATE FULLTEXT INDEX idx_companies_fulltext 
ON companies (name, description);


-- ============================================================
-- 6. USERS TABLE INDEXES
-- Authentication and user lookups
-- ============================================================

-- Unique index for email lookup (login)
CREATE UNIQUE INDEX idx_users_email 
ON users (email);

-- Index for company user listings
CREATE INDEX idx_users_company 
ON users (company_id, is_active);


-- ============================================================
-- 7. AUDIT_LOGS TABLE INDEXES
-- High-write table, optimize for compliance queries
-- ============================================================

-- Composite index for user activity auditing
CREATE INDEX idx_audit_logs_user_action_time 
ON audit_logs (user_id, action, timestamp DESC);

-- Index for entity-specific audit trails
CREATE INDEX idx_audit_logs_entity 
ON audit_logs (entity_type, entity_id, timestamp DESC);

-- Index for IP-based security investigations
CREATE INDEX idx_audit_logs_ip_time 
ON audit_logs (ip_address, timestamp DESC);

-- Partition suggestion for audit_logs (if table grows large)
-- Consider partitioning by month: PARTITION BY RANGE (YEAR(timestamp) * 100 + MONTH(timestamp))


-- ============================================================
-- 8. ESCROW_PAYMENTS TABLE INDEXES
-- Financial transactions - optimize for reconciliation
-- ============================================================

-- Index for payer/payee lookups
CREATE INDEX idx_escrow_payer_status 
ON escrow_payments (payer_id, status, created_at DESC);

CREATE INDEX idx_escrow_payee_status 
ON escrow_payments (payee_id, status, created_at DESC);

-- Index for RFQ-linked payments
CREATE INDEX idx_escrow_rfq 
ON escrow_payments (rfq_id);


-- ============================================================
-- 9. DOCUMENTS TABLE INDEXES
-- File management and compliance
-- ============================================================

-- Index for user document listings
CREATE INDEX idx_documents_uploader_type 
ON documents (uploader_id, document_type, created_at DESC);

-- Index for shipment documents
CREATE INDEX idx_documents_shipment 
ON documents (shipment_id, document_type);


-- ============================================================
-- 10. MESSAGES / CONVERSATIONS INDEXES
-- Real-time messaging optimization
-- ============================================================

-- Index for conversation message retrieval
CREATE INDEX idx_messages_conversation_time 
ON messages (conversation_id, created_at DESC);

-- Index for unread message counts
CREATE INDEX idx_messages_recipient_read 
ON messages (recipient_id, is_read, created_at DESC);

-- Index for user's conversations
CREATE INDEX idx_conversations_participants 
ON conversations (participant1_id, updated_at DESC);

CREATE INDEX idx_conversations_participant2 
ON conversations (participant2_id, updated_at DESC);


-- ============================================================
-- 11. NOTIFICATIONS TABLE INDEXES
-- High-read table for user notifications
-- ============================================================

CREATE INDEX idx_notifications_user_read_time 
ON notifications (user_id, is_read, created_at DESC);


-- ============================================================
-- QUERY OPTIMIZATION GUIDELINES
-- ============================================================
--
-- 1. AVOID N+1 QUERIES:
--    Use JPA @EntityGraph or JOIN FETCH for related entities
--    Example: Fetching RFQ with all bids in single query
--
-- 2. PAGINATION:
--    Always use LIMIT/OFFSET or keyset pagination
--    For large offsets, prefer keyset: WHERE id < :lastId ORDER BY id DESC LIMIT 20
--
-- 3. COVERING INDEXES:
--    Include frequently selected columns in composite indexes
--    MySQL can serve query entirely from index without table lookup
--
-- 4. SLOW QUERY MONITORING:
--    SET GLOBAL slow_query_log = 'ON';
--    SET GLOBAL long_query_time = 1;  -- Log queries > 1 second
--    SET GLOBAL log_queries_not_using_indexes = 'ON';
--
-- 5. INDEX MAINTENANCE:
--    ANALYZE TABLE products, rfqs, shipments;  -- Update statistics
--    OPTIMIZE TABLE audit_logs;  -- Reclaim space after bulk deletes
--
-- ============================================================
