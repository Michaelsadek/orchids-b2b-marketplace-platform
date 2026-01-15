package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "individual_profiles")
public class IndividualProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String idNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String tradeIntentDeclaration;

    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus = KycStatus.PENDING;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User u) {
        this.user = u;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String n) {
        this.firstName = n;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String n) {
        this.lastName = n;
    }

    public KycStatus getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(KycStatus s) {
        this.kycStatus = s;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String a) {
        this.address = a;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String n) {
        this.idNumber = n;
    }

    public String getTradeIntentDeclaration() {
        return tradeIntentDeclaration;
    }

    public void setTradeIntentDeclaration(String d) {
        this.tradeIntentDeclaration = d;
    }

    public static IndividualProfileBuilder builder() {
        return new IndividualProfileBuilder();
    }

    public static class IndividualProfileBuilder {
        private IndividualProfile p = new IndividualProfile();

        public IndividualProfileBuilder firstName(String n) {
            p.firstName = n;
            return this;
        }

        public IndividualProfileBuilder lastName(String n) {
            p.lastName = n;
            return this;
        }

        public IndividualProfile build() {
            return p;
        }
    }

    public enum KycStatus {
        PENDING, APPROVED, REJECTED
    }
}
