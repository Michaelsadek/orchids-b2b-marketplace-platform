package com.teleport.marketplace.entity;

/**
 * User roles for Role-Based Access Control (RBAC).
 * 
 * Role Hierarchy:
 * - ADMIN: Full platform access, user management, dispute resolution
 * - BUYER (alias: IMPORTER): Can create RFQs, view own RFQs, manage payments
 * - SELLER (alias: EXPORTER): Can respond to RFQs, manage products
 * - SUPPORT: Read-only access for compliance and customer support
 * - SHIPPING: Logistics partner role
 * - GUEST: Limited pre-registration access
 */
public enum Role {
    // Primary roles (MVP required)
    ADMIN,
    BUYER, // Creates RFQs, initiates purchases
    SELLER, // Responds to RFQs, fulfills orders
    SUPPORT, // Compliance / Customer Support (read-only + escalation)

    // Legacy/Domain-specific aliases (backwards compatible)
    IMPORTER, // Alias for BUYER in trade context
    EXPORTER, // Alias for SELLER in trade context
    SHIPPING, // Logistics partner
    ASSISTED_TRADER,
    GUEST;

    /**
     * Check if role has buyer-like permissions (can create RFQs)
     */
    public boolean isBuyer() {
        return this == BUYER || this == IMPORTER;
    }

    /**
     * Check if role has seller-like permissions (can respond to RFQs)
     */
    public boolean isSeller() {
        return this == SELLER || this == EXPORTER;
    }

    /**
     * Check if role has elevated privileges
     */
    public boolean isPrivileged() {
        return this == ADMIN || this == SUPPORT;
    }
}
