package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.KybDTO;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.KybVerification;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.entity.VerificationStatus;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.KybVerificationRepository;
import com.teleport.marketplace.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"null"})
@Service
public class KybVerificationService {

    private final KybVerificationRepository kybRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final TrustScoreService trustScoreService;

    public KybVerificationService(KybVerificationRepository kybRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            TrustScoreService trustScoreService) {
        this.kybRepository = kybRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.trustScoreService = trustScoreService;
    }

    @Transactional
    public KybDTO.KybResponse initiateKyb(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        KybVerification kyb = kybRepository.findByCompanyId(companyId)
                .orElseGet(() -> {
                    KybVerification newKyb = new KybVerification();
                    newKyb.setCompany(company);
                    newKyb.setStatus(VerificationStatus.NOT_STARTED);
                    return kybRepository.save(newKyb);
                });

        auditLogService.log(company.getUser(), "KYB_INITIATED", "COMPANY", companyId, "KYB initiated", null, null);
        return mapToResponse(kyb);
    }

    @Transactional
    public KybDTO.KybResponse submitKyb(Long companyId, KybDTO.KybSubmissionRequest request) {
        KybVerification kyb = kybRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new RuntimeException("KYB process not initiated"));

        kyb.setBusinessRegistrationNumber(request.getBusinessRegistrationNumber());
        kyb.setBusinessRegistrationCountry(request.getBusinessRegistrationCountry());
        kyb.setBusinessRegistrationDate(request.getBusinessRegistrationDate());
        kyb.setVatNumber(request.getVatNumber());
        kyb.setTaxCertificateNumber(request.getTaxCertificateNumber());
        kyb.setImportExportLicenseNumber(request.getImportExportLicenseNumber());
        kyb.setImportExportLicenseExpiry(request.getImportExportLicenseExpiry());
        kyb.setCompanyAddressLine1(request.getCompanyAddressLine1());
        kyb.setCompanyAddressLine2(request.getCompanyAddressLine2());
        kyb.setCompanyCity(request.getCompanyCity());
        kyb.setCompanyState(request.getCompanyState());
        kyb.setCompanyPostalCode(request.getCompanyPostalCode());
        kyb.setCompanyCountry(request.getCompanyCountry());
        kyb.setSignatoryName(request.getSignatoryName());
        kyb.setSignatoryTitle(request.getSignatoryTitle());
        kyb.setBeneficialOwnersDeclared(request.getBeneficialOwnersDeclared());
        kyb.setBeneficialOwnersData(request.getBeneficialOwnersData());
        kyb.setAnnualRevenueRange(request.getAnnualRevenueRange());
        kyb.setEmployeeCountRange(request.getEmployeeCountRange());
        kyb.setYearsInBusiness(request.getYearsInBusiness());
        kyb.setPrimaryTradeCategories(request.getPrimaryTradeCategories());
        kyb.setPrimaryTradeCountries(request.getPrimaryTradeCountries());
        kyb.setBankName(request.getBankName());
        kyb.setBankCountry(request.getBankCountry());
        kyb.setBankAccountHolder(request.getBankAccountHolder());

        kyb.setSubmittedAt(LocalDateTime.now());
        kyb.setStatus(VerificationStatus.PENDING);

        Company company = kyb.getCompany();
        if (request.getBankAccountHolder() != null) {
            company.setLegalName(request.getBankAccountHolder());
        }
        if (request.getCompanyAddressLine1() != null && request.getCompanyCity() != null) {
            company.setAddress(request.getCompanyAddressLine1() + ", " + request.getCompanyCity());
        }

        company.setKybStatus(Company.KybStatus.PENDING);
        companyRepository.save(company);

        KybVerification saved = kybRepository.save(kyb);
        auditLogService.log(company.getUser(), "KYB_SUBMITTED", "COMPANY", companyId, "KYB submitted", null, null);

        return mapToResponse(saved);
    }

    public KybDTO.KybResponse getKybStatus(Long companyId) {
        KybVerification kyb = kybRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new RuntimeException("KYB not found"));
        return mapToResponse(kyb);
    }

    public KybDTO.KybStatusResponse getKybPermissions(Long companyId) {
        Company company = companyRepository.findById(companyId).orElseThrow();
        boolean isApproved = company.getKybStatus() == Company.KybStatus.APPROVED;

        VerificationStatus status = VerificationStatus.NOT_STARTED;
        try {
            status = VerificationStatus.valueOf(company.getKybStatus().name());
        } catch (Exception e) {
            if (company.getKybStatus() == Company.KybStatus.APPROVED)
                status = VerificationStatus.APPROVED;
            else if (company.getKybStatus() == Company.KybStatus.REJECTED)
                status = VerificationStatus.REJECTED;
            else
                status = VerificationStatus.PENDING;
        }

        return KybDTO.KybStatusResponse.builder()
                .status(status)
                .canTrade(isApproved)
                .canMessage(isApproved)
                .canTransact(isApproved)
                .message(isApproved ? "Approved" : "Pending or Rejected")
                .completionPercentage(isApproved ? 100 : 50)
                .pendingSteps(isApproved ? Collections.emptyList() : List.of("Wait for approval"))
                .build();
    }

    public Page<KybDTO.KybResponse> getPendingReviews(Pageable pageable) {
        return kybRepository.findByStatus(VerificationStatus.PENDING, pageable)
                .map(this::mapToResponse);
    }

    public List<KybDTO.KybResponse> getHighRiskVerifications() {
        return Collections.emptyList();
    }

    @Transactional
    public KybDTO.KybResponse reviewKyb(Long kybId, Long adminId, KybDTO.KybReviewRequest request) {
        KybVerification kyb = kybRepository.findById(kybId)
                .orElseThrow(() -> new RuntimeException("KYB not found"));

        User admin = userRepository.findById(adminId).orElseThrow();

        kyb.setStatus(request.getDecision());
        kyb.setVerificationNotes(request.getVerificationNotes());
        kyb.setReviewedBy(admin);
        kyb.setReviewedAt(LocalDateTime.now());

        Company company = kyb.getCompany();
        if (request.getDecision() == VerificationStatus.APPROVED) {
            company.setKybStatus(Company.KybStatus.APPROVED);
            trustScoreService.calculateInitialScore(company.getId());
        } else if (request.getDecision() == VerificationStatus.REJECTED) {
            company.setKybStatus(Company.KybStatus.REJECTED);
        }

        companyRepository.save(company);
        KybVerification saved = kybRepository.save(kyb);

        auditLogService.log(admin, "KYB_REVIEWED", "KYB", kybId, "KYB decision: " + request.getDecision(), null, null);
        return mapToResponse(saved);
    }

    @Transactional
    public KybDTO.KybResponse reviewKyb(Long kybId, Boolean approved, String notes, User admin) {
        KybDTO.KybReviewRequest req = new KybDTO.KybReviewRequest();
        req.setDecision(approved != null && approved ? VerificationStatus.APPROVED : VerificationStatus.REJECTED);
        req.setVerificationNotes(notes);
        return reviewKyb(kybId, admin.getId(), req);
    }

    private KybDTO.KybResponse mapToResponse(KybVerification kyb) {
        return KybDTO.KybResponse.builder()
                .id(kyb.getId())
                .companyId(kyb.getCompany().getId())
                .companyName(kyb.getCompany().getCompanyName())
                .status(kyb.getStatus())
                .businessRegistrationCountry(kyb.getBusinessRegistrationCountry())
                .businessRegistrationDate(kyb.getBusinessRegistrationDate())
                .submittedAt(kyb.getSubmittedAt())
                .reviewedAt(kyb.getReviewedAt())
                .verificationNotes(kyb.getVerificationNotes())
                .build();
    }
}
