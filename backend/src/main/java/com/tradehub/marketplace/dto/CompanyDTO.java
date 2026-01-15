package com.tradehub.marketplace.dto;

import com.tradehub.marketplace.entity.Company;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CompanyDTO {
    private Long id;
    private String legalName;
    private String country;
    private Company.BusinessType businessType;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private String tradeLicenseUrl;
    private Company.VerificationStatus verificationStatus;
    private String description;
    private String logo;
    private BigDecimal rating;
    private Integer reviewCount;
    private boolean verified;
    private String taxId;
    private String website;
    private List<String> certificatesUrls;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLegalName() {
        return legalName;
    }

    public void setLegalName(String n) {
        this.legalName = n;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String c) {
        this.country = c;
    }

    public Company.BusinessType getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Company.BusinessType t) {
        this.businessType = t;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String e) {
        this.contactEmail = e;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String p) {
        this.contactPhone = p;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String a) {
        this.address = a;
    }

    public String getTradeLicenseUrl() {
        return tradeLicenseUrl;
    }

    public void setTradeLicenseUrl(String u) {
        this.tradeLicenseUrl = u;
    }

    public Company.VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(Company.VerificationStatus s) {
        this.verificationStatus = s;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String d) {
        this.description = d;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String l) {
        this.logo = l;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal r) {
        this.rating = r;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer c) {
        this.reviewCount = c;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean v) {
        this.verified = v;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String t) {
        this.taxId = t;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String w) {
        this.website = w;
    }

    public List<String> getCertificatesUrls() {
        return certificatesUrls;
    }

    public void setCertificatesUrls(List<String> u) {
        this.certificatesUrls = u;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public static CompanyDTOBuilder builder() {
        return new CompanyDTOBuilder();
    }

    public static class CompanyDTOBuilder {
        private CompanyDTO d = new CompanyDTO();

        public CompanyDTOBuilder id(Long id) {
            d.id = id;
            return this;
        }

        public CompanyDTOBuilder legalName(String n) {
            d.legalName = n;
            return this;
        }

        public CompanyDTOBuilder country(String c) {
            d.country = c;
            return this;
        }

        public CompanyDTOBuilder businessType(Company.BusinessType t) {
            d.businessType = t;
            return this;
        }

        public CompanyDTOBuilder contactEmail(String e) {
            d.contactEmail = e;
            return this;
        }

        public CompanyDTOBuilder contactPhone(String p) {
            d.contactPhone = p;
            return this;
        }

        public CompanyDTOBuilder address(String a) {
            d.address = a;
            return this;
        }

        public CompanyDTOBuilder tradeLicenseUrl(String u) {
            d.tradeLicenseUrl = u;
            return this;
        }

        public CompanyDTOBuilder verificationStatus(Company.VerificationStatus s) {
            d.verificationStatus = s;
            return this;
        }

        public CompanyDTOBuilder description(String desc) {
            d.description = desc;
            return this;
        }

        public CompanyDTOBuilder logo(String l) {
            d.logo = l;
            return this;
        }

        public CompanyDTOBuilder rating(BigDecimal r) {
            d.rating = r;
            return this;
        }

        public CompanyDTOBuilder reviewCount(Integer c) {
            d.reviewCount = c;
            return this;
        }

        public CompanyDTOBuilder verified(boolean v) {
            d.verified = v;
            return this;
        }

        public CompanyDTOBuilder taxId(String t) {
            d.taxId = t;
            return this;
        }

        public CompanyDTOBuilder website(String w) {
            d.website = w;
            return this;
        }

        public CompanyDTOBuilder certificatesUrls(List<String> u) {
            d.certificatesUrls = u;
            return this;
        }

        public CompanyDTOBuilder createdAt(LocalDateTime t) {
            d.createdAt = t;
            return this;
        }

        public CompanyDTO build() {
            return d;
        }
    }

    public static class CreateRequest {
        @NotBlank(message = "Legal name is required")
        private String legalName;
        @NotBlank(message = "Country is required")
        private String country;
        @NotNull(message = "Business type is required")
        private Company.BusinessType businessType;
        @NotBlank(message = "Contact email is required")
        @Email(message = "Invalid email format")
        private String contactEmail;
        private String contactPhone;
        private String address;
        private String description;
        private String taxId;
        private String website;

        public String getLegalName() {
            return legalName;
        }

        public void setLegalName(String n) {
            this.legalName = n;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String c) {
            this.country = c;
        }

        public Company.BusinessType getBusinessType() {
            return businessType;
        }

        public void setBusinessType(Company.BusinessType t) {
            this.businessType = t;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String e) {
            this.contactEmail = e;
        }

        public String getContactPhone() {
            return contactPhone;
        }

        public void setContactPhone(String p) {
            this.contactPhone = p;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String a) {
            this.address = a;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String d) {
            this.description = d;
        }

        public String getTaxId() {
            return taxId;
        }

        public void setTaxId(String t) {
            this.taxId = t;
        }

        public String getWebsite() {
            return website;
        }

        public void setWebsite(String w) {
            this.website = w;
        }
    }

    public static class UpdateRequest {
        private String legalName;
        private String country;
        private String contactEmail;
        private String contactPhone;
        private String address;
        private String description;
        private String taxId;
        private String website;
        private String businessTypeName;

        public String getLegalName() {
            return legalName;
        }

        public void setLegalName(String n) {
            this.legalName = n;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String c) {
            this.country = c;
        }

        public String getContactEmail() {
            return contactEmail;
        }

        public void setContactEmail(String e) {
            this.contactEmail = e;
        }

        public String getContactPhone() {
            return contactPhone;
        }

        public void setContactPhone(String p) {
            this.contactPhone = p;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String a) {
            this.address = a;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String d) {
            this.description = d;
        }

        public String getTaxId() {
            return taxId;
        }

        public void setTaxId(String t) {
            this.taxId = t;
        }

        public String getWebsite() {
            return website;
        }

        public void setWebsite(String w) {
            this.website = w;
        }

        public String getBusinessTypeName() {
            return businessTypeName;
        }

        public void setBusinessTypeName(String n) {
            this.businessTypeName = n;
        }
    }
}
