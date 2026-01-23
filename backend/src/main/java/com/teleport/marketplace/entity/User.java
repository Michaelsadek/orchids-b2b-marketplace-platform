package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Convert(converter = com.teleport.marketplace.security.SensitiveDataConverter.class)
    private String email;

    @Column(nullable = false, unique = true)
    private String emailHash;

    @Column
    @Convert(converter = com.teleport.marketplace.security.SensitiveDataConverter.class)
    private String passportNumber;

    @Column(nullable = false)
    private String password;

    private String name;
    private String avatar;
    private String phone;
    private boolean emailVerified = false;

    @OneToOne(mappedBy = "user")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.NOT_STARTED;

    private Integer riskScore = 0;

    private boolean isActive = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime lastLoginAt;

    private LocalDateTime deletedAt;

    // MFA Fields
    private Boolean mfaEnabled = false;
    private Boolean mfaRequired = false;
    private LocalDateTime lastMfaVerifiedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmailHash() {
        return emailHash;
    }

    public void setEmailHash(String emailHash) {
        this.emailHash = emailHash;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean v) {
        this.emailVerified = v;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus s) {
        this.verificationStatus = s;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer s) {
        this.riskScore = s;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean active) {
        this.isActive = active;
    }

    public boolean isActive() {
        return isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime t) {
        this.updatedAt = t;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime t) {
        this.lastLoginAt = t;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Boolean getMfaEnabled() {
        return mfaEnabled;
    }

    public void setMfaEnabled(Boolean mfaEnabled) {
        this.mfaEnabled = mfaEnabled;
    }

    public Boolean getMfaRequired() {
        return mfaRequired;
    }

    public void setMfaRequired(Boolean mfaRequired) {
        this.mfaRequired = mfaRequired;
    }

    public LocalDateTime getLastMfaVerifiedAt() {
        return lastMfaVerifiedAt;
    }

    public void setLastMfaVerifiedAt(LocalDateTime lastMfaVerifiedAt) {
        this.lastMfaVerifiedAt = lastMfaVerifiedAt;
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private User user = new User();

        public UserBuilder id(Long id) {
            user.id = id;
            return this;
        }

        public UserBuilder email(String e) {
            user.email = e;
            return this;
        }

        public UserBuilder emailHash(String h) {
            user.emailHash = h;
            return this;
        }

        public UserBuilder password(String p) {
            user.password = p;
            return this;
        }

        public UserBuilder name(String n) {
            user.name = n;
            return this;
        }

        public UserBuilder role(Role r) {
            user.role = r;
            return this;
        }

        public UserBuilder verificationStatus(VerificationStatus s) {
            user.verificationStatus = s;
            return this;
        }

        public UserBuilder riskScore(Integer s) {
            user.riskScore = s;
            return this;
        }

        public UserBuilder phone(String p) {
            user.phone = p;
            return this;
        }

        public UserBuilder avatar(String a) {
            user.avatar = a;
            return this;
        }

        public UserBuilder isActive(boolean i) {
            user.isActive = i;
            return this;
        }

        public UserBuilder emailVerified(boolean v) {
            user.emailVerified = v;
            return this;
        }

        public User build() {
            return user;
        }
    }
}
