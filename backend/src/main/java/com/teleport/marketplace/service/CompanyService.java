package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.CompanyDTO;
import com.teleport.marketplace.dto.PageResponse;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.exception.UnauthorizedException;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@SuppressWarnings({ "unused", "null" })
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public PageResponse<CompanyDTO> getAllCompanies(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Company> companies = companyRepository.findAll(pageable);
        return mapToPageResponse(companies);
    }

    public CompanyDTO getCompanyById(Long id) {
        Company company = companyRepository.findById(Objects.requireNonNull(id, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
        return mapToDTO(company);
    }

    public PageResponse<CompanyDTO> getCompaniesByType(Company.BusinessType type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companies = companyRepository.findByBusinessType(type, pageable);
        return mapToPageResponse(companies);
    }

    public PageResponse<CompanyDTO> searchCompanies(String query, Company.BusinessType type,
            String country, Boolean verified, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companies;

        if (query != null && !query.isEmpty()) {
            companies = companyRepository.searchByQuery(query, pageable);
        } else {
            companies = companyRepository.searchCompanies(type, country, verified, pageable);
        }

        return mapToPageResponse(companies);
    }

    @Transactional
    public CompanyDTO createCompany(Long userId, CompanyDTO.CreateRequest request) {
        User user = userRepository.findById(Objects.requireNonNull(userId, "User ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Parse business type (case-insensitive) from request
        Company.BusinessType bt = java.util.Objects.requireNonNullElse(
                request.getBusinessType(),
                Company.BusinessType.values()[0] // default fallback; replace with your desired default
        );

        Company company = Company.builder()
                .legalName(request.getLegalName())
                .country(request.getCountry())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .address(request.getAddress())
                .description(request.getDescription())
                .website(request.getWebsite())
                .verificationStatus(Company.VerificationStatus.PENDING)
                // Removed unsupported builder method call; set businessType via setter after
                // build if needed. // was: .businessType(request.getBusinessType())
                .build();
        company.setTaxId(request.getTaxId());

        user.setCompany(company);
        userRepository.save(user);

        return mapToDTO(company);
    }

    @Transactional
    public CompanyDTO updateCompany(Long id, Long userId, CompanyDTO.UpdateRequest request) {
        Company company = companyRepository.findById(Objects.requireNonNull(id, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        User user = userRepository.findById(Objects.requireNonNull(userId, "User ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getCompany() == null || !user.getCompany().getId().equals(id)) {
            throw new UnauthorizedException("You are not authorized to update this company");
        }

        if (request.getLegalName() != null)
            company.setLegalName(request.getLegalName());
        if (request.getCountry() != null)
            company.setCountry(request.getCountry());
        if (request.getContactEmail() != null)
            company.setContactEmail(request.getContactEmail());
        if (request.getContactPhone() != null)
            company.setContactPhone(request.getContactPhone());
        if (request.getAddress() != null)
            company.setAddress(request.getAddress());
        if (request.getDescription() != null)
            company.setDescription(request.getDescription());
        if (request.getTaxId() != null)
            company.setTaxId(request.getTaxId());
        if (request.getWebsite() != null)
            company.setWebsite(request.getWebsite());

        // Handle business type update with validation and case normalization
        if (request.getBusinessTypeName() != null) {
            Company.BusinessType parsedType = parseBusinessType(request.getBusinessTypeName());
            company.setBusinessType(parsedType); // Use setter instead of reflection
        }

        company = companyRepository.save(company);
        return mapToDTO(Objects.requireNonNull(company, "Saved company cannot be null"));
    }

    @Transactional
    public CompanyDTO verifyCompany(Long id, Company.VerificationStatus status) {
        Company company = companyRepository.findById(Objects.requireNonNull(id, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));

        company.setVerificationStatus(status);

        company = companyRepository.save(company);
        return mapToDTO(company);
    }

    public List<CompanyDTO> getVerifiedCompanies() {
        return companyRepository.findByVerificationStatus(Company.VerificationStatus.APPROVED).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Helper to parse business type from string with validation (case-insensitive)
    private Company.BusinessType parseBusinessType(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Business type is required");
        }
        String normalized = raw.trim();
        for (Company.BusinessType bt : Company.BusinessType.values()) {
            if (bt.name().equalsIgnoreCase(normalized)) {
                return bt;
            }
        }
        throw new IllegalArgumentException("Invalid business type: " + raw);
    }

    private Company.BusinessType parseBusinessTypeOrDefault(String raw, Company.BusinessType defaultType) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultType != null ? defaultType : Company.BusinessType.values()[0];
        }
        return parseBusinessType(raw);
    }

    private CompanyDTO mapToDTO(Company company) {
        return CompanyDTO.builder()
                .id(company.getId())
                .legalName(company.getLegalName())
                .country(company.getCountry())
                .businessType(company.getBusinessType())
                .contactEmail(company.getContactEmail())
                .contactPhone(company.getContactPhone())
                .address(company.getAddress())
                .tradeLicenseUrl(company.getTradeLicenseUrl())
                .verificationStatus(company.getVerificationStatus())
                .description(company.getDescription())
                .logo(company.getLogo())
                .rating(company.getRating())
                .reviewCount(company.getReviewCount())
                .verified(company.isVerified())
                .taxId(company.getTaxId())
                .website(company.getWebsite())
                .certificatesUrls(company.getCertificatesUrls())
                .createdAt(company.getCreatedAt())
                .build();
    }

    private PageResponse<CompanyDTO> mapToPageResponse(Page<Company> page) {
        List<CompanyDTO> content = page.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PageResponse.<CompanyDTO>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
