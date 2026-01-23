package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SuppressWarnings({"unused", "null"})
@Service
public class ComplianceService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ComplianceService.class);

    private final CompanyRepository companyRepository;
    private final AuditLogService auditLogService;

    public ComplianceService(CompanyRepository companyRepository, AuditLogService auditLogService) {
        this.companyRepository = companyRepository;
        this.auditLogService = auditLogService;
    }

    // Sanctions Gate
    public void ensureCompliance(User user) {
        Company company = companyRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Company profile not found"));

        if (company.getSanctionsStatus() != Company.SanctionsStatus.CLEARED) {
            log.warn("Compliance block: Company {} is {}", company.getId(), company.getSanctionsStatus());
            auditLogService.log("COMPLIANCE_BLOCK", "Company", company.getId(), user.getId(),
                    "Compliance verification required");
            throw new RuntimeException(
                    "Action blocked: Compliance verification required. Status: " + company.getSanctionsStatus());
        }
    }

    @Transactional
    public void updateSanctionsStatus(Long companyId, Company.SanctionsStatus status, String reason, User admin) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        Company.SanctionsStatus oldStatus = company.getSanctionsStatus();
        company.setSanctionsStatus(status);
        companyRepository.save(company);

        auditLogService.log(admin, "SANCTIONS_UPDATE", "Company", companyId,
                "Updated status from " + oldStatus + " to " + status + ". Reason: " + reason, null, null);
    }
}
