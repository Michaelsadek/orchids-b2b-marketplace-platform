package com.tradehub.marketplace.security;

import com.tradehub.marketplace.entity.VerificationDocument;
import com.tradehub.marketplace.security.UserDetailsImpl;
import com.tradehub.marketplace.service.OwnershipValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("resourceAccessEvaluator")
@RequiredArgsConstructor
public class ResourceAccessEvaluator {

    private final OwnershipValidationService ownershipValidationService;

    public boolean canAccessRFQ(Authentication authentication, Long rfqId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessRFQ(userId, rfqId);
    }

    public boolean canAccessBid(Authentication authentication, Long bidId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessBid(userId, bidId);
    }

    public boolean canAccessShipment(Authentication authentication, Long shipmentId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessShipment(userId, shipmentId);
    }

    public boolean canAccessDocument(Authentication authentication, Long documentId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessDocument(userId, documentId);
    }

    public boolean canAccessEscrow(Authentication authentication, Long escrowId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessEscrow(userId, escrowId);
    }

    public boolean canAccessDispute(Authentication authentication, Long disputeId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessDispute(userId, disputeId);
    }

    public boolean canAccessVerificationDocument(Authentication authentication, Long documentId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessVerificationDocument(userId, documentId);
    }

    public boolean canAccessEscrowPayment(Authentication authentication, Long escrowId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessEscrowPayment(userId, escrowId);
    }

    public boolean canAccessPaymentMilestone(Authentication authentication, Long milestoneId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessPaymentMilestone(userId, milestoneId);
    }

    public boolean canUpdateCompany(Authentication authentication, Long companyId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canUpdateCompany(userId, companyId);
    }

    public boolean canAccessCompanyData(Authentication authentication, Long companyId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canAccessCompanyData(userId, companyId);
    }

    public boolean canUploadToEntity(Authentication authentication, VerificationDocument.EntityType entityType,
            Long entityId) {
        if (!authentication.isAuthenticated())
            return false;
        if (isAdmin(authentication))
            return true;

        Long userId = getUserId(authentication);
        return ownershipValidationService.canUploadToEntity(userId, entityType, entityId);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long getUserId(Authentication authentication) {
        if (authentication.getPrincipal() instanceof UserDetailsImpl) {
            return ((UserDetailsImpl) authentication.getPrincipal()).getId();
        }
        throw new IllegalStateException("Authentication principal is not of type UserDetailsImpl");
    }
}
