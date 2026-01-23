package com.teleport.marketplace.security;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service for validating resource ownership and access permissions.
 * Prevents IDOR (Insecure Direct Object Reference) vulnerabilities.
 */
@SuppressWarnings({"unused", "null"})
@Service("ownershipValidator")
@RequiredArgsConstructor
@Slf4j
public class OwnershipValidationService {
    
    private final RFQRepository rfqRepository;
    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;
    private final ShipmentRepository shipmentRepository;
    private final DocumentRepository documentRepository;
    private final DisputeRepository disputeRepository;
    private final EscrowPaymentRepository escrowPaymentRepository;
    
    /**
     * Check if the current user owns or has access to the specified Escrow Payment (Invoice).
     */
    public boolean canAccessEscrowPayment(Long escrowId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return escrowPaymentRepository.findById(escrowId)
            .map(escrow -> {
                // Payer or Payee can access
                return escrow.getPayer().getId().equals(currentUser.getId()) ||
                       escrow.getPayee().getId().equals(currentUser.getId());
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user owns or has access to the specified RFQ.
     */
    public boolean canAccessRFQ(Long rfqId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        // Admin has full access
        if (isAdmin(currentUser)) return true;
        
        return rfqRepository.findById(rfqId)
            .map(rfq -> {
                // Creator can access
                if (rfq.getCreatedBy().getId().equals(currentUser.getId())) return true;
                
                // Company members can access
                if (currentUser.getCompany() != null) {
                    if (rfq.getImporter().getId().equals(currentUser.getCompany().getId())) return true;
                    
                    // Exporters who received this RFQ
                    if (rfq.getTargetExporters() != null && 
                        rfq.getTargetExporters().stream().anyMatch(c -> c.getId().equals(currentUser.getCompany().getId()))) {
                        return true;
                    }
                }
                return false;
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user can modify the specified RFQ.
     */
    public boolean canModifyRFQ(Long rfqId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return rfqRepository.findById(rfqId)
            .map(rfq -> rfq.getCreatedBy().getId().equals(currentUser.getId()))
            .orElse(false);
    }
    
    /**
     * Check if the current user owns or has access to the specified product.
     */
    public boolean canAccessProduct(Long productId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return productRepository.findById(productId)
            .map(product -> {
                // Public products are accessible to all
                if (product.getIsActive()) return true;
                
                // Private products only accessible to owner
                return currentUser.getCompany() != null &&
                       product.getCompany().getId().equals(currentUser.getCompany().getId());
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user can modify the specified product.
     */
    public boolean canModifyProduct(Long productId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return productRepository.findById(productId)
            .map(product -> currentUser.getCompany() != null &&
                           product.getCompany().getId().equals(currentUser.getCompany().getId()))
            .orElse(false);
    }
    
    /**
     * Check if the current user can access the specified company's private data.
     */
    public boolean canAccessCompanyData(Long companyId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return currentUser.getCompany() != null &&
               currentUser.getCompany().getId().equals(companyId);
    }
    
    /**
     * Check if the current user can modify company data.
     */
    public boolean canModifyCompany(Long companyId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        // Only company owners/admins can modify
        return currentUser.getCompany() != null &&
               currentUser.getCompany().getId().equals(companyId) &&
               (currentUser.getRole() == Role.ADMIN || isCompanyAdmin(currentUser, companyId));
    }
    
    /**
     * Check if the current user can access the specified shipment.
     */
    public boolean canAccessShipment(Long shipmentId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return shipmentRepository.findById(shipmentId)
            .map(shipment -> {
                if (currentUser.getCompany() == null) return false;
                Long companyId = currentUser.getCompany().getId();
                
                // Shipping company
                if (shipment.getShippingCompany().getId().equals(companyId)) return true;
                
                // Importer (from RFQ)
                if (shipment.getRfq() != null && 
                    shipment.getRfq().getImporter().getId().equals(companyId)) return true;
                
                // Exporter (from bid) — adapt to current Bid model where bidder represents exporter
                if (shipment.getBid() != null && shipment.getBid().getBidder() != null) {
                    Company exporterCompany = shipment.getBid().getBidder().getCompany();
                    if (exporterCompany != null && exporterCompany.getId().equals(companyId)) return true;
                }
                
                return false;
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user can modify shipment status.
     */
    public boolean canModifyShipment(Long shipmentId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return shipmentRepository.findById(shipmentId)
            .map(shipment -> currentUser.getCompany() != null &&
                           shipment.getShippingCompany().getId().equals(currentUser.getCompany().getId()))
            .orElse(false);
    }
    
    /**
     * Check if the current user can access the specified document.
     */
    public boolean canAccessDocument(Long documentId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return documentRepository.findById(documentId)
            .map(document -> {
                // Uploader can always access
                if (document.getUploadedBy().getId().equals(currentUser.getId())) return true;
                
                // Company members can access company documents
                if (currentUser.getCompany() != null && document.getCompany() != null) {
                    if (document.getCompany().getId().equals(currentUser.getCompany().getId())) return true;
                }
                
                // Check document sharing permissions
                if (document.getSharedWith() != null && currentUser.getCompany() != null) {
                    return document.getSharedWith().stream()
                        .anyMatch(c -> c.getId().equals(currentUser.getCompany().getId()));
                }
                
                return false;
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user can delete the specified document.
     */
    public boolean canDeleteDocument(Long documentId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return documentRepository.findById(documentId)
            .map(document -> document.getUploadedBy().getId().equals(currentUser.getId()))
            .orElse(false);
    }
    
    /**
     * Check if the current user can access the specified dispute.
     */
    public boolean canAccessDispute(Long disputeId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        if (isAdmin(currentUser)) return true;
        
        return disputeRepository.findById(disputeId)
            .map(dispute -> {
                // Creator can access
                if (dispute.getOpenedBy().getId().equals(currentUser.getId())) return true;
                
                // Company being disputed can access
                if (currentUser.getCompany() != null &&
                    dispute.getAgainstCompany().getId().equals(currentUser.getCompany().getId())) {
                    return true;
                }
                
                return false;
            })
            .orElse(false);
    }
    
    /**
     * Check if the current user belongs to specified company.
     */
    public boolean belongsToCompany(Long companyId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        return currentUser.getCompany() != null &&
               currentUser.getCompany().getId().equals(companyId);
    }
    
    /**
     * Check if the current user has the specified role.
     */
    public boolean hasRole(String role) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;
        
        return currentUser.getRole().name().equals(role);
    }
    
    /**
     * Check if the current user is an admin.
     */
    public boolean isCurrentUserAdmin() {
        User currentUser = getCurrentUser();
        return currentUser != null && isAdmin(currentUser);
    }
    
    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }
    
    private boolean isCompanyAdmin(User user, Long companyId) {
        // In a real system, you might have company-level roles
        // For now, we check if the user is associated with the company
        return user.getCompany() != null && user.getCompany().getId().equals(companyId);
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return (User) principal;
        }
        
        return null;
    }
    
    /**
     * Get the current user's company ID.
     */
    public Long getCurrentUserCompanyId() {
        User currentUser = getCurrentUser();
        if (currentUser == null || currentUser.getCompany() == null) {
            return null;
        }
        return currentUser.getCompany().getId();
    }
    
    /**
     * Get the current user's ID.
     */
    public Long getCurrentUserId() {
        User currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getId() : null;
    }
}
