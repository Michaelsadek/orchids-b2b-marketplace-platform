package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.BankAccount;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.BankAccountRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for bank account verification and payment source validation.
 * Integrates with Plaid or Stripe Financial Connections for instant
 * verification.
 * 
 * Key anti-fraud features:
 * - Verify account ownership matches user/company name
 * - Track payment source history
 * - Flag mismatched or suspicious accounts
 */
@Service
public class BankVerificationService {

    private static final Logger log = LoggerFactory.getLogger(BankVerificationService.class);

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private FraudRiskScoringService fraudRiskScoringService;

    @Value("${plaid.enabled:false}")
    private boolean plaidEnabled;

    @Value("${bank.verification.name-match-threshold:70}")
    private int nameMatchThreshold;

    /**
     * Link a bank account to a user via Plaid public token exchange.
     */
    @Transactional
    public BankAccount linkUserBankAccount(Long userId, String plaidPublicToken, String accountId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Exchange public token for access token (Plaid integration)
        PlaidAccountInfo accountInfo = exchangePlaidToken(plaidPublicToken, accountId);

        // Check if account already linked
        Optional<BankAccount> existing = bankAccountRepository.findByPlaidAccountId(accountInfo.accountId);
        if (existing.isPresent()) {
            BankAccount existingAccount = existing.get();
            if (existingAccount.getUserId() != null && !existingAccount.getUserId().equals(userId)) {
                // Account linked to different user - potential fraud!
                log.warn("Bank account {} already linked to different user. Current: {}, Attempting: {}",
                        accountInfo.accountId, existingAccount.getUserId(), userId);
                fraudRiskScoringService.flagUser(user,
                        com.teleport.marketplace.entity.FraudFlag.Severity.HIGH,
                        "DUPLICATE_BANK_ACCOUNT",
                        "Attempted to link bank account already belonging to another user");
                throw new BadRequestException("This bank account is already linked to another account");
            }
            return existingAccount;
        }

        // Calculate name match score
        BigDecimal nameMatchScore = calculateNameMatchScore(accountInfo.accountHolderName, user.getEmail());

        // Create bank account record
        BankAccount bankAccount = BankAccount.builder()
                .userId(userId)
                .plaidAccountId(accountInfo.accountId)
                .accountName(accountInfo.accountHolderName)
                .accountType(accountInfo.accountType)
                .institutionName(accountInfo.institutionName)
                .institutionId(accountInfo.institutionId)
                .accountMask(accountInfo.mask)
                .verificationStatus(BankAccount.VerificationStatus.PENDING)
                .verificationMethod("PLAID_INSTANT")
                .nameMatchScore(nameMatchScore)
                .isPrimary(bankAccountRepository.countByUserId(userId) == 0)
                .riskFlags(new ArrayList<>())
                .createdBy(userId)
                .build();

        // Add risk flags based on verification
        List<String> riskFlags = new ArrayList<>();
        if (nameMatchScore.compareTo(BigDecimal.valueOf(nameMatchThreshold)) < 0) {
            riskFlags.add("LOW_NAME_MATCH");
            bankAccount.setVerificationStatus(BankAccount.VerificationStatus.PENDING);
        } else {
            bankAccount.setVerificationStatus(BankAccount.VerificationStatus.VERIFIED);
            bankAccount.setVerifiedAt(LocalDateTime.now());
        }
        bankAccount.setRiskFlags(riskFlags);

        BankAccount saved = bankAccountRepository.save(bankAccount);

        auditLogService.log(user, "BANK_ACCOUNT_LINKED", "BANK_ACCOUNT", saved.getId(),
                "Bank account linked: " + accountInfo.institutionName + " ****" + accountInfo.mask,
                null, null);

        log.info("Bank account linked for user {}: {} ****{}", userId, accountInfo.institutionName, accountInfo.mask);

        return saved;
    }

    /**
     * Link a bank account to a company for business verification.
     */
    @Transactional
    public BankAccount linkCompanyBankAccount(Long companyId, String plaidPublicToken, String accountId,
            Long requestingUserId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        User requestingUser = userRepository.findById(requestingUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PlaidAccountInfo accountInfo = exchangePlaidToken(plaidPublicToken, accountId);

        // Calculate name match against company name
        BigDecimal nameMatchScore = calculateNameMatchScore(accountInfo.accountHolderName, company.getName());

        BankAccount bankAccount = BankAccount.builder()
                .companyId(companyId)
                .plaidAccountId(accountInfo.accountId)
                .accountName(accountInfo.accountHolderName)
                .accountType(accountInfo.accountType)
                .institutionName(accountInfo.institutionName)
                .institutionId(accountInfo.institutionId)
                .accountMask(accountInfo.mask)
                .verificationMethod("PLAID_INSTANT")
                .nameMatchScore(nameMatchScore)
                .isPrimary(bankAccountRepository.countByCompanyId(companyId) == 0)
                .riskFlags(new ArrayList<>())
                .createdBy(requestingUserId)
                .build();

        // Business accounts require higher scrutiny
        List<String> riskFlags = new ArrayList<>();
        if (nameMatchScore.compareTo(BigDecimal.valueOf(80)) < 0) {
            riskFlags.add("BUSINESS_NAME_MISMATCH");
            bankAccount.setVerificationStatus(BankAccount.VerificationStatus.PENDING);
        } else if (!accountInfo.accountType.equalsIgnoreCase("business") &&
                !accountInfo.accountType.equalsIgnoreCase("checking")) {
            riskFlags.add("NON_BUSINESS_ACCOUNT");
            bankAccount.setVerificationStatus(BankAccount.VerificationStatus.PENDING);
        } else {
            bankAccount.setVerificationStatus(BankAccount.VerificationStatus.VERIFIED);
            bankAccount.setVerifiedAt(LocalDateTime.now());
        }
        bankAccount.setRiskFlags(riskFlags);

        BankAccount saved = bankAccountRepository.save(bankAccount);

        auditLogService.log(requestingUser, "COMPANY_BANK_LINKED", "BANK_ACCOUNT", saved.getId(),
                "Company bank account linked: " + company.getName(), null, null);

        return saved;
    }

    /**
     * Get all bank accounts for a user.
     */
    public List<BankAccount> getUserBankAccounts(Long userId) {
        return bankAccountRepository.findByUserId(userId);
    }

    /**
     * Get all bank accounts for a company.
     */
    public List<BankAccount> getCompanyBankAccounts(Long companyId) {
        return bankAccountRepository.findByCompanyId(companyId);
    }

    /**
     * Verify that a payment source is valid for a transaction.
     */
    public boolean isPaymentSourceVerified(Long userId, Long companyId) {
        if (companyId != null) {
            return bankAccountRepository.existsByCompanyIdAndVerificationStatus(
                    companyId, BankAccount.VerificationStatus.VERIFIED);
        } else if (userId != null) {
            return bankAccountRepository.existsByUserIdAndVerificationStatus(
                    userId, BankAccount.VerificationStatus.VERIFIED);
        }
        return false;
    }

    /**
     * Get payment history summary for fraud analysis.
     */
    public PaymentSourceSummary getPaymentSourceSummary(Long userId, Long companyId) {
        List<BankAccount> accounts;
        if (companyId != null) {
            accounts = bankAccountRepository.findByCompanyId(companyId);
        } else {
            accounts = bankAccountRepository.findByUserId(userId);
        }

        PaymentSourceSummary summary = new PaymentSourceSummary();
        summary.totalAccounts = accounts.size();
        summary.verifiedAccounts = (int) accounts.stream()
                .filter(a -> a.getVerificationStatus() == BankAccount.VerificationStatus.VERIFIED)
                .count();
        summary.hasRiskFlags = accounts.stream()
                .anyMatch(a -> a.getRiskFlags() != null && !a.getRiskFlags().isEmpty());
        summary.uniqueInstitutions = (int) accounts.stream()
                .map(BankAccount::getInstitutionId)
                .distinct()
                .count();

        // Risk: Many different banks in short time = suspicious
        summary.riskLevel = calculatePaymentSourceRisk(accounts);

        return summary;
    }

    /**
     * Manually verify a bank account (admin action).
     */
    @Transactional
    public BankAccount manuallyVerify(Long bankAccountId, Long adminUserId, String notes) {
        BankAccount account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        account.setVerificationStatus(BankAccount.VerificationStatus.VERIFIED);
        account.setVerifiedAt(LocalDateTime.now());
        account.setVerificationMethod("MANUAL");

        BankAccount saved = bankAccountRepository.save(account);

        User admin = userRepository.findById(adminUserId).orElse(null);
        auditLogService.log(admin, "BANK_ACCOUNT_MANUAL_VERIFY", "BANK_ACCOUNT", bankAccountId,
                "Manually verified: " + notes, null, null);

        return saved;
    }

    /**
     * Flag a bank account as suspicious (admin action).
     */
    @Transactional
    public BankAccount flagAsSuspicious(Long bankAccountId, Long adminUserId, String reason) {
        BankAccount account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        List<String> flags = account.getRiskFlags() != null ? new ArrayList<>(account.getRiskFlags())
                : new ArrayList<>();
        flags.add("MANUALLY_FLAGGED:" + reason);
        account.setRiskFlags(flags);
        account.setVerificationStatus(BankAccount.VerificationStatus.FAILED);

        BankAccount saved = bankAccountRepository.save(account);

        // Also flag the user/company
        if (account.getUserId() != null) {
            User user = userRepository.findById(account.getUserId()).orElse(null);
            if (user != null) {
                fraudRiskScoringService.flagUser(user,
                        com.teleport.marketplace.entity.FraudFlag.Severity.MEDIUM,
                        "SUSPICIOUS_BANK_ACCOUNT", reason);
            }
        }

        return saved;
    }

    // ============================================================
    // PRIVATE HELPER METHODS
    // ============================================================

    /**
     * Exchange Plaid public token for account info.
     * In production, this calls the actual Plaid API.
     */
    private PlaidAccountInfo exchangePlaidToken(String publicToken, String accountId) {
        if (!plaidEnabled) {
            // Mock response for development
            log.warn("Plaid not enabled, using mock data");
            return new PlaidAccountInfo(
                    "mock_" + System.currentTimeMillis(),
                    "Test User",
                    "checking",
                    "Test Bank",
                    "inst_mock",
                    "1234");
        }

        // TODO: Implement actual Plaid API call
        // PlaidApi plaidClient = ...
        // ItemPublicTokenExchangeResponse response =
        // plaidClient.itemPublicTokenExchange(publicToken);
        // String accessToken = response.getAccessToken();
        // AccountsGetResponse accounts = plaidClient.accountsGet(accessToken);

        throw new UnsupportedOperationException("Plaid integration not yet implemented");
    }

    /**
     * Calculate how well account holder name matches expected name.
     * Returns 0-100 score.
     */
    private BigDecimal calculateNameMatchScore(String accountName, String expectedName) {
        if (accountName == null || expectedName == null) {
            return BigDecimal.ZERO;
        }

        String normalizedAccount = accountName.toLowerCase().replaceAll("[^a-z0-9]", "");
        String normalizedExpected = expectedName.toLowerCase().replaceAll("[^a-z0-9]", "");

        if (normalizedAccount.isEmpty() || normalizedExpected.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Simple Levenshtein-based similarity
        int maxLen = Math.max(normalizedAccount.length(), normalizedExpected.length());
        int distance = levenshteinDistance(normalizedAccount, normalizedExpected);
        double similarity = 1.0 - ((double) distance / maxLen);

        return BigDecimal.valueOf(similarity * 100).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                            dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }

    private String calculatePaymentSourceRisk(List<BankAccount> accounts) {
        if (accounts.isEmpty())
            return "NONE";

        int riskScore = 0;

        // Multiple accounts = slightly higher risk
        if (accounts.size() > 3)
            riskScore += 20;

        // Accounts from many different institutions = higher risk
        long uniqueInstitutions = accounts.stream()
                .map(BankAccount::getInstitutionId)
                .distinct()
                .count();
        if (uniqueInstitutions > 2)
            riskScore += 15;

        // Any failed verifications = higher risk
        if (accounts.stream().anyMatch(a -> a.getVerificationStatus() == BankAccount.VerificationStatus.FAILED)) {
            riskScore += 30;
        }

        // Any risk flags = higher risk
        if (accounts.stream().anyMatch(a -> a.getRiskFlags() != null && !a.getRiskFlags().isEmpty())) {
            riskScore += 25;
        }

        if (riskScore >= 50)
            return "HIGH";
        if (riskScore >= 25)
            return "MEDIUM";
        return "LOW";
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    private static class PlaidAccountInfo {
        String accountId;
        String accountHolderName;
        String accountType;
        String institutionName;
        String institutionId;
        String mask;

        PlaidAccountInfo(String accountId, String accountHolderName, String accountType,
                String institutionName, String institutionId, String mask) {
            this.accountId = accountId;
            this.accountHolderName = accountHolderName;
            this.accountType = accountType;
            this.institutionName = institutionName;
            this.institutionId = institutionId;
            this.mask = mask;
        }
    }

    public static class PaymentSourceSummary {
        public int totalAccounts;
        public int verifiedAccounts;
        public boolean hasRiskFlags;
        public int uniqueInstitutions;
        public String riskLevel;
    }
}
