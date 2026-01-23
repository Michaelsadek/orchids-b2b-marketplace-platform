package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.RecommendationDTO;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final CompanyRepository companyRepository;
    private final ProductRepository productRepository;
    private final TrustScoreRepository trustScoreRepository;
    private final CompanyBadgeRepository companyBadgeRepository;

    public RecommendationDTO.RecommendationResponse getRecommendations(
            RecommendationDTO.RecommendationRequest request) {
        List<RecommendationDTO.ExporterRecommendation> exporters = recommendExporters(request);
        List<RecommendationDTO.ShippingRecommendation> shipping = recommendShippingCompanies(request);
        List<RecommendationDTO.ProductRecommendation> products = recommendProducts(request);

        return RecommendationDTO.RecommendationResponse.builder()
                .recommendedExporters(exporters)
                .recommendedShipping(shipping)
                .similarProducts(products)
                .searchCriteria(buildSearchCriteria(request))
                .build();
    }

    public List<RecommendationDTO.ExporterRecommendation> recommendExporters(
            RecommendationDTO.RecommendationRequest request) {
        // Get all exporters
        List<Company> exporters = companyRepository.findByBusinessType(Company.BusinessType.EXPORTER);

        List<RecommendationDTO.ExporterRecommendation> recommendations = new ArrayList<>();

        for (Company exporter : exporters) {
            double matchScore = calculateExporterMatchScore(exporter, request);

            if (matchScore > 0) {
                TrustScore trustScore = trustScoreRepository.findByCompanyId(exporter.getId()).orElse(null);
                List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(exporter.getId());

                recommendations.add(RecommendationDTO.ExporterRecommendation.builder()
                        .companyId(exporter.getId())
                        .companyName(exporter.getLegalName())
                        .country(exporter.getCountry())
                        .trustScore(trustScore != null ? trustScore.getOverallScore() : BigDecimal.ZERO)
                        .completedTransactions(trustScore != null ? trustScore.getCompletedTransactions() : 0)
                        .matchScore(matchScore)
                        .badges(badges.stream().map(b -> b.getBadgeType().name()).collect(Collectors.toList()))
                        .matchReason(generateMatchReason(exporter, request))
                        .avgPrice(BigDecimal.ZERO) // Would be calculated from historical data
                        .responseTime(24) // Would be calculated from response data
                        .build());
            }
        }

        // Sort by match score and trust score
        recommendations.sort((a, b) -> {
            int scoreCompare = Double.compare(b.getMatchScore(), a.getMatchScore());
            if (scoreCompare != 0)
                return scoreCompare;
            return b.getTrustScore().compareTo(a.getTrustScore());
        });

        return recommendations.stream().limit(10).collect(Collectors.toList());
    }

    public List<RecommendationDTO.ShippingRecommendation> recommendShippingCompanies(
            RecommendationDTO.RecommendationRequest request) {
        // Get all shipping companies
        List<Company> shippingCompanies = companyRepository.findByBusinessType(Company.BusinessType.SHIPPING_COMPANY);

        List<RecommendationDTO.ShippingRecommendation> recommendations = new ArrayList<>();

        for (Company company : shippingCompanies) {
            double matchScore = calculateShippingMatchScore(company, request);

            if (matchScore > 0) {
                TrustScore trustScore = trustScoreRepository.findByCompanyId(company.getId()).orElse(null);

                recommendations.add(RecommendationDTO.ShippingRecommendation.builder()
                        .companyId(company.getId())
                        .companyName(company.getLegalName())
                        .trustScore(trustScore != null ? trustScore.getOverallScore() : BigDecimal.ZERO)
                        .matchScore(matchScore)
                        .matchReason(generateShippingMatchReason(company, request))
                        .estimatedDays(
                                calculateEstimatedDays(request.getOriginCountry(), request.getDestinationCountry()))
                        .estimatedPrice(calculateEstimatedPrice(request))
                        .currency("USD")
                        .availableModes(Arrays.asList("SEA", "AIR", "LAND"))
                        .build());
            }
        }

        recommendations.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

        return recommendations.stream().limit(5).collect(Collectors.toList());
    }

    public List<RecommendationDTO.ProductRecommendation> recommendProducts(
            RecommendationDTO.RecommendationRequest request) {
        List<Product> products;

        if (request.getProductCategory() != null) {
            products = productRepository.findByCategoryNameAndIsActiveTrue(request.getProductCategory(),
                    PageRequest.of(0, 20));
        } else {
            products = productRepository.findByIsActiveTrue(PageRequest.of(0, 20)).getContent();
        }

        List<RecommendationDTO.ProductRecommendation> recommendations = new ArrayList<>();

        for (Product product : products) {
            double matchScore = calculateProductMatchScore(product, request);

            if (matchScore > 0) {
                Company company = product.getCompany();
                List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(company.getId());
                boolean isVerified = badges.stream()
                        .anyMatch(b -> b.getBadgeType() == CompanyBadge.BadgeType.VERIFIED_EXPORTER);

                recommendations.add(RecommendationDTO.ProductRecommendation.builder()
                        .productId(product.getId())
                        .title(product.getTitle())
                        .companyId(company.getId())
                        .companyName(company.getLegalName())
                        .category(product.getCategory() != null ? product.getCategory().getName() : null)
                        .priceMin(product.getPriceMin())
                        .priceMax(product.getPriceMax())
                        .currency(product.getCurrency())
                        .matchScore(matchScore)
                        .matchReason(generateProductMatchReason(product, request))
                        .imageUrl(product.getImages() != null && !product.getImages().isEmpty()
                                ? product.getImages().get(0)
                                : null)
                        .isVerifiedSupplier(isVerified)
                        .build());
            }
        }

        recommendations.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));

        return recommendations.stream().limit(10).collect(Collectors.toList());
    }

    private double calculateExporterMatchScore(Company exporter, RecommendationDTO.RecommendationRequest request) {
        double score = 0;

        // Country match (30% weight)
        if (request.getOriginCountry() != null && exporter.getCountry() != null) {
            if (exporter.getCountry().equalsIgnoreCase(request.getOriginCountry())) {
                score += 30;
            }
        } else {
            score += 15; // Partial score if no country filter
        }

        // Trust score component (40% weight)
        TrustScore trustScore = trustScoreRepository.findByCompanyId(exporter.getId()).orElse(null);
        if (trustScore != null && trustScore.getOverallScore() != null) {
            score += trustScore.getOverallScore().doubleValue() * 0.4;
        }

        // Verification status (15% weight)
        List<CompanyBadge> badges = companyBadgeRepository.findByCompanyIdAndIsActiveTrue(exporter.getId());
        if (badges.stream().anyMatch(b -> b.getBadgeType() == CompanyBadge.BadgeType.VERIFIED_EXPORTER)) {
            score += 15;
        }

        // Transaction history (15% weight)
        if (trustScore != null && trustScore.getCompletedTransactions() != null) {
            int transactions = trustScore.getCompletedTransactions();
            if (transactions >= 100)
                score += 15;
            else if (transactions >= 50)
                score += 10;
            else if (transactions >= 10)
                score += 5;
        }

        return score;
    }

    private double calculateShippingMatchScore(Company company, RecommendationDTO.RecommendationRequest request) {
        double score = 50; // Base score

        // Trust score component
        TrustScore trustScore = trustScoreRepository.findByCompanyId(company.getId()).orElse(null);
        if (trustScore != null && trustScore.getOverallScore() != null) {
            score += trustScore.getOverallScore().doubleValue() * 0.5;
        }

        return score;
    }

    private double calculateProductMatchScore(Product product, RecommendationDTO.RecommendationRequest request) {
        double score = 0;

        // Category match (40% weight)
        if (request.getProductCategory() != null && product.getCategory() != null) {
            if (product.getCategory().getName().equalsIgnoreCase(request.getProductCategory())) {
                score += 40;
            }
        } else {
            score += 20; // Partial score
        }

        // Price range match (30% weight)
        if (request.getBudget() != null && product.getPriceMin() != null) {
            if (product.getPriceMin().compareTo(request.getBudget()) <= 0) {
                score += 30;
            } else if (product.getPriceMin().compareTo(request.getBudget().multiply(new BigDecimal("1.2"))) <= 0) {
                score += 15; // Within 20% of budget
            }
        } else {
            score += 15;
        }

        // Origin country match (30% weight)
        if (request.getOriginCountry() != null && product.getOriginCountry() != null) {
            if (product.getOriginCountry().equalsIgnoreCase(request.getOriginCountry())) {
                score += 30;
            }
        } else {
            score += 15;
        }

        return score;
    }

    private String generateMatchReason(Company exporter, RecommendationDTO.RecommendationRequest request) {
        List<String> reasons = new ArrayList<>();

        if (request.getOriginCountry() != null && exporter.getCountry() != null &&
                exporter.getCountry().equalsIgnoreCase(request.getOriginCountry())) {
            reasons.add("Located in " + request.getOriginCountry());
        }

        TrustScore trustScore = trustScoreRepository.findByCompanyId(exporter.getId()).orElse(null);
        if (trustScore != null && trustScore.getOverallScore() != null &&
                trustScore.getOverallScore().compareTo(new BigDecimal("80")) >= 0) {
            reasons.add("High trust score");
        }

        if (trustScore != null && trustScore.getCompletedTransactions() != null &&
                trustScore.getCompletedTransactions() >= 50) {
            reasons.add("Experienced trader");
        }

        return reasons.isEmpty() ? "Matches your criteria" : String.join(", ", reasons);
    }

    private String generateShippingMatchReason(Company company, RecommendationDTO.RecommendationRequest request) {
        return "Reliable shipping partner with good track record";
    }

    private String generateProductMatchReason(Product product, RecommendationDTO.RecommendationRequest request) {
        List<String> reasons = new ArrayList<>();

        if (request.getProductCategory() != null && product.getCategory() != null &&
                product.getCategory().getName().equalsIgnoreCase(request.getProductCategory())) {
            reasons.add("Matches category");
        }

        if (request.getBudget() != null && product.getPriceMin() != null &&
                product.getPriceMin().compareTo(request.getBudget()) <= 0) {
            reasons.add("Within budget");
        }

        return reasons.isEmpty() ? "Similar product" : String.join(", ", reasons);
    }

    private int calculateEstimatedDays(String origin, String destination) {
        // Simplified estimation - in production would use actual shipping data
        if (origin == null || destination == null)
            return 30;
        if (origin.equals(destination))
            return 5;
        return 21; // Default international shipping estimate
    }

    private BigDecimal calculateEstimatedPrice(RecommendationDTO.RecommendationRequest request) {
        // Simplified estimation - in production would use actual shipping rates
        return new BigDecimal("500"); // Default estimate
    }

    private String buildSearchCriteria(RecommendationDTO.RecommendationRequest request) {
        List<String> criteria = new ArrayList<>();
        if (request.getProductCategory() != null)
            criteria.add("Category: " + request.getProductCategory());
        if (request.getOriginCountry() != null)
            criteria.add("Origin: " + request.getOriginCountry());
        if (request.getDestinationCountry() != null)
            criteria.add("Destination: " + request.getDestinationCountry());
        if (request.getBudget() != null)
            criteria.add("Budget: " + request.getBudget());
        return String.join(", ", criteria);
    }
}
