package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.TrustDTO;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings({"unused", "null"})
@Service
@RequiredArgsConstructor
public class TrustScoreService {

    private final TrustScoreRepository trustScoreRepository;
    private final CompanyBadgeRepository companyBadgeRepository;
    private final CompanyRepository companyRepository;
    private final DisputeRepository disputeRepository;

    // Weight factors for score calculation
    private static final BigDecimal TRANSACTION_WEIGHT = new BigDecimal("0.35");
    private static final BigDecimal COMPLIANCE_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal REVIEW_WEIGHT = new BigDecimal("0.25");
    private static final BigDecimal DISPUTE_WEIGHT = new BigDecimal("0.15");

    @Transactional
    public void calculateInitialScore(Long companyId) {
        initializeTrustScore(companyId);
        recalculateTrustScore(companyId);
    }

    public TrustDTO.TrustScoreDTO getTrustScore(Long companyId) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(companyId);

        return mapToDTO(trustScore, badges);
    }

    public TrustDTO.TrustScoreSummary getTrustScoreSummary(Long companyId) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(companyId);
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        return TrustDTO.TrustScoreSummary.builder()
                .companyId(companyId)
                .companyName(company.getLegalName())
                .overallScore(trustScore.getAdminOverride() != null && trustScore.getAdminOverride()
                        ? trustScore.getAdminOverrideScore()
                        : trustScore.getOverallScore())
                .scoreLevel(getScoreLevel(trustScore.getOverallScore()))
                .badgeCount(badges.size())
                .isVerified(company.isVerified())
                .topBadges(badges.stream()
                        .limit(3)
                        .map(b -> b.getBadgeType().name())
                        .collect(Collectors.toList()))
                .build();
    }

    @Transactional
    public TrustDTO.TrustScoreDTO recalculateTrustScore(Long companyId) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        // Calculate transaction score (completed / total)
        BigDecimal transactionScore = BigDecimal.ZERO;
        if (trustScore.getTotalTransactions() > 0) {
            transactionScore = new BigDecimal(trustScore.getCompletedTransactions())
                    .divide(new BigDecimal(trustScore.getTotalTransactions()), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // Calculate compliance score (documents verified / total)
        BigDecimal complianceScore = BigDecimal.ZERO;
        if (trustScore.getTotalDocuments() > 0) {
            complianceScore = new BigDecimal(trustScore.getDocumentsVerified())
                    .divide(new BigDecimal(trustScore.getTotalDocuments()), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // Calculate review score (positive / total)
        BigDecimal reviewScore = BigDecimal.ZERO;
        if (trustScore.getTotalReviews() > 0) {
            reviewScore = new BigDecimal(trustScore.getPositiveReviews())
                    .divide(new BigDecimal(trustScore.getTotalReviews()), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // Calculate dispute score (inverse - fewer lost disputes = higher score)
        BigDecimal disputeScore = new BigDecimal("100");
        if (trustScore.getTotalDisputes() > 0) {
            BigDecimal lostRatio = new BigDecimal(trustScore.getDisputesLost())
                    .divide(new BigDecimal(trustScore.getTotalDisputes()), 2, RoundingMode.HALF_UP);
            disputeScore = new BigDecimal("100").subtract(lostRatio.multiply(new BigDecimal("100")));
        }

        // Calculate overall score
        BigDecimal overallScore = transactionScore.multiply(TRANSACTION_WEIGHT)
                .add(complianceScore.multiply(COMPLIANCE_WEIGHT))
                .add(reviewScore.multiply(REVIEW_WEIGHT))
                .add(disputeScore.multiply(DISPUTE_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);

        // Update scores
        trustScore.setTransactionScore(transactionScore);
        trustScore.setComplianceScore(complianceScore);
        trustScore.setReviewScore(reviewScore);
        trustScore.setDisputeScore(disputeScore);
        trustScore.setOverallScore(overallScore);
        trustScore.setLastCalculatedAt(LocalDateTime.now());

        trustScore = trustScoreRepository.save(trustScore);

        // Check and award badges based on score
        checkAndAwardBadges(trustScore);

        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(companyId);
        return mapToDTO(trustScore, badges);
    }

    @Transactional
    public TrustDTO.TrustScoreDTO adminOverrideScore(TrustDTO.AdminOverrideRequest request, User admin) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(request.getCompanyId())
                .orElseGet(() -> initializeTrustScore(request.getCompanyId()));

        trustScore.setAdminOverride(true);
        trustScore.setAdminOverrideScore(request.getOverrideScore());
        trustScore.setAdminOverrideReason(request.getReason());
        trustScore.setAdminOverrideBy(admin);

        trustScore = trustScoreRepository.save(trustScore);

        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(request.getCompanyId());
        return mapToDTO(trustScore, badges);
    }

    @Transactional
    public TrustDTO.TrustScoreDTO removeAdminOverride(Long companyId) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("TrustScore", "companyId", companyId));

        trustScore.setAdminOverride(false);
        trustScore.setAdminOverrideScore(null);
        trustScore.setAdminOverrideReason(null);
        trustScore.setAdminOverrideBy(null);

        trustScore = trustScoreRepository.save(trustScore);

        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(companyId);
        return mapToDTO(trustScore, badges);
    }

    @Transactional
    public TrustDTO.BadgeDTO awardBadge(TrustDTO.AwardBadgeRequest request, User awardedBy) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", request.getCompanyId()));

        CompanyBadge badge = CompanyBadge.builder()
                .company(company)
                .badgeType(request.getBadgeType())
                .awardedAt(LocalDateTime.now())
                .expiresAt(request.getExpiresAt())
                .isActive(true)
                .awardedBy(awardedBy)
                .reason(request.getReason())
                .build();

        badge = companyBadgeRepository.save(badge);
        return mapToBadgeDTO(badge);
    }

    @Transactional
    public void revokeBadge(Long badgeId) {
        CompanyBadge badge = companyBadgeRepository.findById(badgeId)
                .orElseThrow(() -> new ResourceNotFoundException("Badge", "id", badgeId));
        badge.setIsActive(false);
        companyBadgeRepository.save(badge);
    }

    public List<TrustDTO.BadgeDTO> getCompanyBadges(Long companyId) {
        return companyBadgeRepository.findByCompanyIdAndIsActiveTrue(companyId).stream()
                .map(this::mapToBadgeDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateTransactionStats(Long companyId, boolean completed) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        trustScore.setTotalTransactions(trustScore.getTotalTransactions() + 1);
        if (completed) {
            trustScore.setCompletedTransactions(trustScore.getCompletedTransactions() + 1);
        }
        trustScoreRepository.save(trustScore);
    }

    @Transactional
    public void updateDocumentStats(Long companyId, boolean verified) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        trustScore.setTotalDocuments(trustScore.getTotalDocuments() + 1);
        if (verified) {
            trustScore.setDocumentsVerified(trustScore.getDocumentsVerified() + 1);
        }
        trustScoreRepository.save(trustScore);
    }

    @Transactional
    public void updateReviewStats(Long companyId, boolean positive) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        trustScore.setTotalReviews(trustScore.getTotalReviews() + 1);
        if (positive) {
            trustScore.setPositiveReviews(trustScore.getPositiveReviews() + 1);
        }
        trustScoreRepository.save(trustScore);
    }

    @Transactional
    public void updateDisputeStats(Long companyId, boolean lost) {
        TrustScore trustScore = trustScoreRepository.findByCompanyId(companyId)
                .orElseGet(() -> initializeTrustScore(companyId));

        trustScore.setTotalDisputes(trustScore.getTotalDisputes() + 1);
        if (lost) {
            trustScore.setDisputesLost(trustScore.getDisputesLost() + 1);
        }
        trustScoreRepository.save(trustScore);
    }

    private TrustScore initializeTrustScore(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        TrustScore trustScore = TrustScore.builder()
                .company(company)
                .overallScore(BigDecimal.ZERO)
                .transactionScore(BigDecimal.ZERO)
                .complianceScore(BigDecimal.ZERO)
                .reviewScore(BigDecimal.ZERO)
                .disputeScore(new BigDecimal("100"))
                .completedTransactions(0)
                .totalTransactions(0)
                .documentsVerified(0)
                .totalDocuments(0)
                .positiveReviews(0)
                .totalReviews(0)
                .disputesLost(0)
                .totalDisputes(0)
                .adminOverride(false)
                .build();

        return trustScoreRepository.save(trustScore);
    }

    private void checkAndAwardBadges(TrustScore trustScore) {
        Long companyId = trustScore.getCompany().getId();
        Company company = trustScore.getCompany();

        // Award TOP_RATED_SUPPLIER badge if score >= 90
        if (trustScore.getOverallScore().compareTo(new BigDecimal("90")) >= 0) {
            awardBadgeIfNotExists(companyId, CompanyBadge.BadgeType.TOP_RATED_SUPPLIER);
        }

        // Award HIGH_VOLUME_TRADER badge if transactions >= 50
        if (trustScore.getCompletedTransactions() >= 50) {
            awardBadgeIfNotExists(companyId, CompanyBadge.BadgeType.HIGH_VOLUME_TRADER);
        }

        // Award COMPLIANCE_LEADER badge if compliance score >= 95
        if (trustScore.getComplianceScore().compareTo(new BigDecimal("95")) >= 0) {
            awardBadgeIfNotExists(companyId, CompanyBadge.BadgeType.COMPLIANCE_LEADER);
        }
    }

    private void awardBadgeIfNotExists(Long companyId, CompanyBadge.BadgeType badgeType) {
        List<CompanyBadge> existing = companyBadgeRepository.findActiveByCompanyAndType(companyId, badgeType);
        if (existing.isEmpty()) {
            Company company = companyRepository.findById(companyId).orElse(null);
            if (company != null) {
                CompanyBadge badge = CompanyBadge.builder()
                        .company(company)
                        .badgeType(badgeType)
                        .awardedAt(LocalDateTime.now())
                        .isActive(true)
                        .reason("Automatically awarded based on performance metrics")
                        .build();
                companyBadgeRepository.save(badge);
            }
        }
    }

    private String getScoreLevel(BigDecimal score) {
        if (score == null)
            return "NEW";
        if (score.compareTo(new BigDecimal("90")) >= 0)
            return "EXCELLENT";
        if (score.compareTo(new BigDecimal("75")) >= 0)
            return "GOOD";
        if (score.compareTo(new BigDecimal("50")) >= 0)
            return "AVERAGE";
        if (score.compareTo(new BigDecimal("25")) >= 0)
            return "BELOW_AVERAGE";
        return "POOR";
    }

    private TrustDTO.TrustScoreDTO mapToDTO(TrustScore ts, List<CompanyBadge> badges) {
        return TrustDTO.TrustScoreDTO.builder()
                .id(ts.getId())
                .companyId(ts.getCompany().getId())
                .companyName(ts.getCompany().getLegalName())
                .overallScore(ts.getAdminOverride() != null && ts.getAdminOverride()
                        ? ts.getAdminOverrideScore()
                        : ts.getOverallScore())
                .transactionScore(ts.getTransactionScore())
                .complianceScore(ts.getComplianceScore())
                .reviewScore(ts.getReviewScore())
                .disputeScore(ts.getDisputeScore())
                .completedTransactions(ts.getCompletedTransactions())
                .totalTransactions(ts.getTotalTransactions())
                .documentsVerified(ts.getDocumentsVerified())
                .totalDocuments(ts.getTotalDocuments())
                .positiveReviews(ts.getPositiveReviews())
                .totalReviews(ts.getTotalReviews())
                .disputesLost(ts.getDisputesLost())
                .totalDisputes(ts.getTotalDisputes())
                .adminOverride(ts.getAdminOverride())
                .lastCalculatedAt(ts.getLastCalculatedAt())
                .badges(badges.stream().map(this::mapToBadgeDTO).collect(Collectors.toList()))
                .build();
    }

    private TrustDTO.BadgeDTO mapToBadgeDTO(CompanyBadge badge) {
        return TrustDTO.BadgeDTO.builder()
                .id(badge.getId())
                .companyId(badge.getCompany().getId())
                .badgeType(badge.getBadgeType())
                .badgeName(formatBadgeName(badge.getBadgeType()))
                .badgeDescription(getBadgeDescription(badge.getBadgeType()))
                .awardedAt(badge.getAwardedAt())
                .expiresAt(badge.getExpiresAt())
                .isActive(badge.getIsActive())
                .reason(badge.getReason())
                .build();
    }

    private String formatBadgeName(CompanyBadge.BadgeType type) {
        return type.name().replace("_", " ");
    }

    private String getBadgeDescription(CompanyBadge.BadgeType type) {
        return switch (type) {
            case VERIFIED_EXPORTER -> "Verified exporter with authenticated business credentials";
            case VERIFIED_IMPORTER -> "Verified importer with authenticated business credentials";
            case VERIFIED_SHIPPING -> "Verified shipping company with authenticated credentials";
            case TOP_RATED_SUPPLIER -> "Achieved excellence rating of 90% or higher";
            case TRUSTED_PARTNER -> "Recognized as a trusted business partner";
            case PREMIUM_MEMBER -> "Premium platform member with enhanced features";
            case FAST_RESPONDER -> "Consistently responds to inquiries within 24 hours";
            case HIGH_VOLUME_TRADER -> "Completed 50+ successful transactions";
            case COMPLIANCE_LEADER -> "Maintains 95%+ document compliance rate";
        };
    }
}
