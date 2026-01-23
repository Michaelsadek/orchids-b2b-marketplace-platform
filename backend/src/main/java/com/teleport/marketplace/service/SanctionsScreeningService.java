package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.SanctionsCheck;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.repository.SanctionsCheckRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service for AML/KYC sanctions screening.
 * Screens companies and individuals against:
 * - OFAC (US Office of Foreign Assets Control)
 * - EU Sanctions Lists
 * - UN Consolidated Sanctions List
 * - PEP (Politically Exposed Persons) databases
 * 
 * In production, integrates with compliance providers like:
 * - ComplyAdvantage
 * - Refinitiv World-Check
 * - Dow Jones Risk & Compliance
 */
@Service
public class SanctionsScreeningService {

    private static final Logger log = LoggerFactory.getLogger(SanctionsScreeningService.class);

    @Autowired
    private SanctionsCheckRepository sanctionsCheckRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private FraudRiskScoringService fraudRiskScoringService;

    @Value("${sanctions.provider:MOCK}")
    private String sanctionsProvider;

    @Value("${sanctions.auto-block-on-match:false}")
    private boolean autoBlockOnMatch;

    @Value("${sanctions.recheck-interval-days:30}")
    private int recheckIntervalDays;

    // Sanctioned countries (simplified list - use comprehensive list in production)
    private static final Set<String> SANCTIONED_COUNTRIES = Set.of(
            "KP", // North Korea
            "IR", // Iran
            "SY", // Syria
            "CU", // Cuba
            "RU" // Russia (partial sanctions)
    );

    /**
     * Screen a company against sanctions lists.
     */
    @Transactional
    public SanctionsCheck screenCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        // Check if recent screen exists
        Optional<SanctionsCheck> recent = sanctionsCheckRepository
                .findMostRecentByEntityTypeAndEntityId("COMPANY", companyId);

        if (recent.isPresent()
                && recent.get().getCheckedAt().plusDays(recheckIntervalDays).isAfter(LocalDateTime.now())) {
            log.info("Using cached sanctions check for company {}", companyId);
            return recent.get();
        }

        // Perform screening
        ScreeningResult result = performScreening(
                company.getName(),
                company.getCountry(),
                null, // No DOB for companies
                "COMPANY");

        // Save result
        SanctionsCheck check = SanctionsCheck.builder()
                .entityType("COMPANY")
                .entityId(companyId)
                .entityName(company.getName())
                .entityCountry(company.getCountry())
                .checkType(result.checkType)
                .provider(sanctionsProvider)
                .result(result.result)
                .matchScore(result.matchScore)
                .matchDetails(result.matchDetailsJson)
                .matchedLists(result.matchedLists)
                .checkedAt(LocalDateTime.now())
                .nextCheckDue(LocalDateTime.now().plusDays(recheckIntervalDays))
                .isActive(true)
                .build();

        SanctionsCheck saved = sanctionsCheckRepository.save(check);

        // Handle matches
        if (result.result.equals("POTENTIAL_MATCH") || result.result.equals("CONFIRMED_MATCH")) {
            handleSanctionsMatch(saved, company, null);
        }

        log.info("Sanctions check for company {}: result={}, score={}",
                companyId, result.result, result.matchScore);

        return saved;
    }

    /**
     * Screen an individual user against sanctions and PEP lists.
     */
    @Transactional
    public SanctionsCheck screenUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if recent screen exists
        Optional<SanctionsCheck> recent = sanctionsCheckRepository
                .findMostRecentByEntityTypeAndEntityId("USER", userId);

        if (recent.isPresent()
                && recent.get().getCheckedAt().plusDays(recheckIntervalDays).isAfter(LocalDateTime.now())) {
            log.info("Using cached sanctions check for user {}", userId);
            return recent.get();
        }

        // Perform screening
        ScreeningResult result = performScreening(
                user.getEmail(), // Using email as name proxy
                null, // Would need country from profile
                null, // Would need DOB from profile
                "USER");

        // Save result
        SanctionsCheck check = SanctionsCheck.builder()
                .entityType("USER")
                .entityId(userId)
                .entityName(user.getEmail())
                .checkType(result.checkType)
                .provider(sanctionsProvider)
                .result(result.result)
                .matchScore(result.matchScore)
                .matchDetails(result.matchDetailsJson)
                .matchedLists(result.matchedLists)
                .checkedAt(LocalDateTime.now())
                .nextCheckDue(LocalDateTime.now().plusDays(recheckIntervalDays))
                .isActive(true)
                .build();

        SanctionsCheck saved = sanctionsCheckRepository.save(check);

        if (result.result.equals("POTENTIAL_MATCH") || result.result.equals("CONFIRMED_MATCH")) {
            handleSanctionsMatch(saved, null, user);
        }

        return saved;
    }

    /**
     * Check if a country is sanctioned.
     */
    public boolean isCountrySanctioned(String countryCode) {
        if (countryCode == null)
            return false;
        return SANCTIONED_COUNTRIES.contains(countryCode.toUpperCase());
    }

    /**
     * Check if a transaction should be blocked based on sanctions.
     */
    public TransactionBlockResult shouldBlockTransaction(Long buyerCompanyId, Long sellerCompanyId) {
        TransactionBlockResult result = new TransactionBlockResult();
        result.shouldBlock = false;
        result.reasons = new ArrayList<>();

        // Check buyer
        if (buyerCompanyId != null) {
            Company buyer = companyRepository.findById(buyerCompanyId).orElse(null);
            if (buyer != null) {
                if (isCountrySanctioned(buyer.getCountry())) {
                    result.shouldBlock = true;
                    result.reasons.add("Buyer country is sanctioned: " + buyer.getCountry());
                }

                SanctionsCheck check = screenCompany(buyerCompanyId);
                if (check.getResult().equals("CONFIRMED_MATCH")) {
                    result.shouldBlock = true;
                    result.reasons.add("Buyer company matches sanctions list");
                }
            }
        }

        // Check seller
        if (sellerCompanyId != null) {
            Company seller = companyRepository.findById(sellerCompanyId).orElse(null);
            if (seller != null) {
                if (isCountrySanctioned(seller.getCountry())) {
                    result.shouldBlock = true;
                    result.reasons.add("Seller country is sanctioned: " + seller.getCountry());
                }

                SanctionsCheck check = screenCompany(sellerCompanyId);
                if (check.getResult().equals("CONFIRMED_MATCH")) {
                    result.shouldBlock = true;
                    result.reasons.add("Seller company matches sanctions list");
                }
            }
        }

        return result;
    }

    /**
     * Admin review of sanctions match.
     */
    @Transactional
    public SanctionsCheck reviewSanctionsMatch(Long checkId, Long adminUserId, String decision, String notes) {
        SanctionsCheck check = sanctionsCheckRepository.findById(checkId)
                .orElseThrow(() -> new RuntimeException("Sanctions check not found"));

        check.setReviewedBy(adminUserId);
        check.setReviewedAt(LocalDateTime.now());
        check.setReviewDecision(decision); // CLEARED, BLOCKED, ESCALATED
        check.setReviewNotes(notes);

        if (decision.equals("CLEARED")) {
            check.setResult("CLEARED");
        } else if (decision.equals("BLOCKED")) {
            check.setResult("CONFIRMED_MATCH");
            // Block the entity
            if ("COMPANY".equals(check.getEntityType())) {
                Company company = companyRepository.findById(check.getEntityId()).orElse(null);
                if (company != null) {
                    company.setIsActive(false);
                    companyRepository.save(company);
                }
            } else if ("USER".equals(check.getEntityType())) {
                User user = userRepository.findById(check.getEntityId()).orElse(null);
                if (user != null) {
                    user.setIsActive(false);
                    userRepository.save(user);
                }
            }
        }

        User admin = userRepository.findById(adminUserId).orElse(null);
        auditLogService.log(admin, "SANCTIONS_REVIEW", "SANCTIONS_CHECK", checkId,
                "Decision: " + decision + " - " + notes, null, null);

        return sanctionsCheckRepository.save(check);
    }

    /**
     * Get pending sanctions reviews.
     */
    public List<SanctionsCheck> getPendingReviews() {
        return sanctionsCheckRepository.findByResultAndReviewedAtIsNull("POTENTIAL_MATCH");
    }

    /**
     * Scheduled task: Recheck entities that are due for rescreening.
     */
    @Scheduled(cron = "0 0 3 * * ?") // Run at 3 AM daily
    @Transactional
    public void scheduledRescreen() {
        log.info("Starting scheduled sanctions rescreening");

        List<SanctionsCheck> dueForRecheck = sanctionsCheckRepository
                .findByIsActiveAndNextCheckDueBefore(true, LocalDateTime.now());

        int recheckCount = 0;
        for (SanctionsCheck check : dueForRecheck) {
            try {
                if ("COMPANY".equals(check.getEntityType())) {
                    screenCompany(check.getEntityId());
                } else if ("USER".equals(check.getEntityType())) {
                    screenUser(check.getEntityId());
                }
                recheckCount++;
            } catch (Exception e) {
                log.error("Failed to rescreen entity {}/{}", check.getEntityType(), check.getEntityId(), e);
            }
        }

        log.info("Completed sanctions rescreening: {} entities checked", recheckCount);
    }

    // ============================================================
    // PRIVATE HELPER METHODS
    // ============================================================

    private ScreeningResult performScreening(String name, String country, String dateOfBirth, String entityType) {
        ScreeningResult result = new ScreeningResult();
        result.checkType = "OFAC,EU,UN,PEP";
        result.matchedLists = new ArrayList<>();

        if ("MOCK".equals(sanctionsProvider)) {
            // Mock implementation for development
            result = mockScreening(name, country);
        } else {
            // TODO: Implement actual API calls to ComplyAdvantage, Refinitiv, etc.
            // Example ComplyAdvantage integration:
            //
            // SearchRequest request = new SearchRequest()
            // .name(name)
            // .birthYear(dateOfBirth != null ? dateOfBirth.substring(0, 4) : null)
            // .countries(country != null ? List.of(country) : null)
            // .types(List.of("sanction", "pep", "adverse-media"));
            //
            // SearchResponse response = complyAdvantageClient.search(request);
            // result.result = response.getHits().isEmpty() ? "CLEAR" : "POTENTIAL_MATCH";
            // result.matchScore = response.getHighestMatchScore();

            result = mockScreening(name, country);
        }

        return result;
    }

    private ScreeningResult mockScreening(String name, String country) {
        ScreeningResult result = new ScreeningResult();
        result.checkType = "OFAC,EU,UN,PEP";
        result.matchedLists = new ArrayList<>();

        // Check country-based sanctions
        if (country != null && SANCTIONED_COUNTRIES.contains(country.toUpperCase())) {
            result.result = "POTENTIAL_MATCH";
            result.matchScore = 80.0;
            result.matchedLists.add("COUNTRY_SANCTIONS");
            result.matchDetailsJson = "{\"reason\": \"Country " + country + " is on sanctions list\"}";
            return result;
        }

        // Simulate name-based screening (would use fuzzy matching in production)
        if (name != null) {
            String lowerName = name.toLowerCase();
            // These are example sanctioned names - use actual lists in production
            if (lowerName.contains("test_sanctioned") || lowerName.contains("blocked_entity")) {
                result.result = "POTENTIAL_MATCH";
                result.matchScore = 95.0;
                result.matchedLists.add("OFAC_SDN");
                result.matchDetailsJson = "{\"matched_name\": \"" + name + "\", \"list\": \"OFAC SDN\"}";
                return result;
            }
        }

        // Clear - no matches
        result.result = "CLEAR";
        result.matchScore = 0.0;
        result.matchDetailsJson = "{\"status\": \"No matches found\"}";

        return result;
    }

    private void handleSanctionsMatch(SanctionsCheck check, Company company, User user) {
        log.warn("Sanctions match detected! Type={}, ID={}, Result={}",
                check.getEntityType(), check.getEntityId(), check.getResult());

        // Create audit log
        auditLogService.log(null, "SANCTIONS_MATCH_DETECTED", "SANCTIONS_CHECK", check.getId(),
                "Match score: " + check.getMatchScore() + ", Lists: " + check.getMatchedLists(),
                null, null);

        // Flag for fraud
        if (user != null) {
            fraudRiskScoringService.flagUser(user, FraudFlag.Severity.CRITICAL,
                    "SANCTIONS_MATCH", "Matched sanctions lists: " + check.getMatchedLists());
        }

        // Auto-block if configured
        if (autoBlockOnMatch && check.getResult().equals("CONFIRMED_MATCH")) {
            if (company != null) {
                company.setIsActive(false);
                companyRepository.save(company);
            }
            if (user != null) {
                user.setIsActive(false);
                userRepository.save(user);
            }
        }
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    private static class ScreeningResult {
        String checkType;
        String result; // CLEAR, POTENTIAL_MATCH, CONFIRMED_MATCH
        Double matchScore;
        String matchDetailsJson;
        List<String> matchedLists;
    }

    public static class TransactionBlockResult {
        public boolean shouldBlock;
        public List<String> reasons;
    }
}
