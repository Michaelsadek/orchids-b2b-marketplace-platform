package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.UnclaimedCargo;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.UnclaimedCargoRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing the unclaimed cargo marketplace.
 * Allows shipping companies to sell abandoned or surplus cargo at a discount.
 */
@Service
public class UnclaimedCargoService {

    private static final Logger log = LoggerFactory.getLogger(UnclaimedCargoService.class);

    @Autowired
    private UnclaimedCargoRepository repo;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * Create a new unclaimed cargo listing.
     */
    @Transactional
    public UnclaimedCargo createListing(Long companyId, Long userId, UnclaimedCargo listing) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        listing.setShippingCompany(company);
        listing.setStatus("AVAILABLE");
        listing.setIsSold(false);
        listing.setViewCount(0);
        listing.setInquiryCount(0);

        // Calculate discount percent
        if (listing.getOriginalValue() != null && listing.getDiscountedPrice() != null) {
            BigDecimal discount = listing.getOriginalValue().subtract(listing.getDiscountedPrice());
            BigDecimal percent = discount.divide(listing.getOriginalValue(), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            listing.setDiscountPercent(percent);
        }

        UnclaimedCargo saved = repo.save(listing);

        User user = userRepository.findById(userId).orElse(null);
        auditLogService.log(user, "CARGO_LISTED", "UNCLAIMED_CARGO", saved.getId(),
                "Listed unclaimed cargo: " + saved.getTitle(), null, null);

        log.info("Unclaimed cargo listed: {}", saved.getId());
        return saved;
    }

    /**
     * Search for unclaimed cargo.
     */
    public Page<UnclaimedCargo> search(String query, String category, BigDecimal minPrice, BigDecimal maxPrice,
            Pageable pageable) {
        return repo.search(query, category, minPrice, maxPrice, pageable);
    }

    /**
     * Get details of a listing.
     */
    @Transactional
    public UnclaimedCargo getListing(Long id) {
        UnclaimedCargo cargo = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        // Increment view count
        cargo.setViewCount(cargo.getViewCount() + 1);
        return repo.save(cargo);
    }

    /**
     * Submit an inquiry for a listing.
     */
    @Transactional
    public void submitInquiry(Long listingId, Long inquirerId, String message) {
        UnclaimedCargo cargo = repo.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        cargo.setInquiryCount(cargo.getInquiryCount() + 1);
        repo.save(cargo);

        // TODO: Create message thread or notification
        // messageService.createThread(...)

        log.info("Inquiry submitted for cargo {} by user {}", listingId, inquirerId);
    }

    /**
     * Mark listing as sold.
     */
    @Transactional
    public UnclaimedCargo markAsSold(Long listingId, Long sellerId) {
        UnclaimedCargo cargo = repo.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        // Verify ownership (simplified)
        // if (!cargo.getShippingCompany().getId().equals(sellerCompanyId)) ...

        cargo.setStatus("SOLD");
        cargo.setIsSold(true);

        return repo.save(cargo);
    }

    /**
     * Get featured listings for homepage.
     */
    public List<UnclaimedCargo> getFeaturedListings() {
        return repo.findFeatured();
    }
}
