package com.teleport.marketplace.service;

import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.LoginLink;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.LoginLinkCreateOnAccountParams;
import com.teleport.marketplace.entity.Company;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeConnectService {

    private final CompanyRepository companyRepository;
    private final AuditLogService auditLogService;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public Map<String, String> createConnectedAccount(Long companyId) throws StripeException {
        Company company = companyRepository.findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        if (company.getStripeAccountId() != null) {
            return createAccountLink(company.getStripeAccountId(), companyId);
        }

        AccountCreateParams.BusinessType businessType = switch (company.getBusinessType()) {
            case IMPORTER, EXPORTER, FREIGHT_FORWARDER, MANUFACTURER, DISTRIBUTOR ->
                AccountCreateParams.BusinessType.COMPANY;
            case SHIPPING_COMPANY -> AccountCreateParams.BusinessType.COMPANY;
        };

        AccountCreateParams params = AccountCreateParams.builder()
                .setType(AccountCreateParams.Type.EXPRESS)
                .setCountry(mapCountryCode(company.getCountry()))
                .setEmail(company.getContactEmail())
                .setBusinessType(businessType)
                .setCapabilities(AccountCreateParams.Capabilities.builder()
                        .setCardPayments(AccountCreateParams.Capabilities.CardPayments.builder()
                                .setRequested(true)
                                .build())
                        .setTransfers(AccountCreateParams.Capabilities.Transfers.builder()
                                .setRequested(true)
                                .build())
                        .build())
                .setBusinessProfile(AccountCreateParams.BusinessProfile.builder()
                        .setName(company.getLegalName())
                        .setUrl(company.getWebsite())
                        .build())
                .putMetadata("company_id", companyId.toString())
                .putMetadata("platform", "tradehub_marketplace")
                .build();

        Account account = Account.create(params);

        company.setStripeAccountId(account.getId());
        companyRepository.save(company);

        auditLogService.log(null, "STRIPE_ACCOUNT_CREATED", "Company", companyId,
                "Created Stripe Connect account: " + account.getId(), "system", "unknown");

        log.info("Created Stripe Connect account {} for company {}", account.getId(), companyId);

        return createAccountLink(account.getId(), companyId);
    }

    public Map<String, String> createAccountLink(String accountId, Long companyId) throws StripeException {
        AccountLinkCreateParams params = AccountLinkCreateParams.builder()
                .setAccount(accountId)
                .setRefreshUrl(frontendUrl + "/seller/onboarding?refresh=true&company=" + companyId)
                .setReturnUrl(frontendUrl + "/seller/onboarding/complete?company=" + companyId)
                .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                .build();

        AccountLink accountLink = AccountLink.create(params);

        Map<String, String> result = new HashMap<>();
        result.put("url", accountLink.getUrl());
        result.put("accountId", accountId);
        result.put("expiresAt", String.valueOf(accountLink.getExpiresAt()));
        return result;
    }

    @Transactional
    public Map<String, Object> getAccountStatus(Long companyId) throws StripeException {
        Company company = companyRepository.findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        Map<String, Object> result = new HashMap<>();

        if (company.getStripeAccountId() == null) {
            result.put("hasAccount", false);
            result.put("onboardingComplete", false);
            result.put("chargesEnabled", false);
            result.put("payoutsEnabled", false);
            return result;
        }

        Account account = Account.retrieve(company.getStripeAccountId());

        boolean chargesEnabled = account.getChargesEnabled();
        boolean payoutsEnabled = account.getPayoutsEnabled();
        boolean detailsSubmitted = account.getDetailsSubmitted();

        company.setStripeChargesEnabled(chargesEnabled);
        company.setStripePayoutsEnabled(payoutsEnabled);
        company.setStripeOnboardingComplete(detailsSubmitted && chargesEnabled && payoutsEnabled);
        companyRepository.save(company);

        result.put("hasAccount", true);
        result.put("accountId", company.getStripeAccountId());
        result.put("onboardingComplete", company.isStripeOnboardingComplete());
        result.put("chargesEnabled", chargesEnabled);
        result.put("payoutsEnabled", payoutsEnabled);
        result.put("detailsSubmitted", detailsSubmitted);

        if (account.getRequirements() != null) {
            result.put("currentlyDue", account.getRequirements().getCurrentlyDue());
            result.put("eventuallyDue", account.getRequirements().getEventuallyDue());
            result.put("pastDue", account.getRequirements().getPastDue());
        }

        return result;
    }

    public Map<String, String> createDashboardLink(Long companyId) throws StripeException {
        Company company = companyRepository.findById(Objects.requireNonNull(companyId, "Company ID cannot be null"))
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", companyId));

        if (company.getStripeAccountId() == null) {
            throw new BadRequestException("Company does not have a Stripe Connect account");
        }

        LoginLinkCreateOnAccountParams params = LoginLinkCreateOnAccountParams.builder().build();
        LoginLink loginLink = LoginLink.createOnAccount(
                company.getStripeAccountId(), params, null);

        Map<String, String> result = new HashMap<>();
        result.put("url", loginLink.getUrl());
        return result;
    }

    @Transactional
    public void handleAccountUpdated(String accountId) throws StripeException {
        Company company = companyRepository.findByStripeAccountId(accountId).orElse(null);
        if (company == null) {
            log.warn("No company found for Stripe account: {}", accountId);
            return;
        }

        Account account = Account.retrieve(accountId);

        company.setStripeChargesEnabled(account.getChargesEnabled());
        company.setStripePayoutsEnabled(account.getPayoutsEnabled());
        company.setStripeOnboardingComplete(
                account.getDetailsSubmitted() && account.getChargesEnabled() && account.getPayoutsEnabled());
        companyRepository.save(company);

        log.info("Updated Stripe account status for company {}: charges={}, payouts={}, complete={}",
                company.getId(), account.getChargesEnabled(), account.getPayoutsEnabled(),
                company.isStripeOnboardingComplete());
    }

    private String mapCountryCode(String country) {
        Map<String, String> countryMap = new HashMap<>();
        countryMap.put("United States", "US");
        countryMap.put("USA", "US");
        countryMap.put("United Kingdom", "GB");
        countryMap.put("UK", "GB");
        countryMap.put("Germany", "DE");
        countryMap.put("France", "FR");
        countryMap.put("Canada", "CA");
        countryMap.put("Australia", "AU");
        countryMap.put("Japan", "JP");
        countryMap.put("Singapore", "SG");
        countryMap.put("Hong Kong", "HK");
        countryMap.put("Netherlands", "NL");
        countryMap.put("Switzerland", "CH");
        countryMap.put("UAE", "AE");
        countryMap.put("United Arab Emirates", "AE");

        return countryMap.getOrDefault(country, country.length() == 2 ? country.toUpperCase() : "US");
    }
}
