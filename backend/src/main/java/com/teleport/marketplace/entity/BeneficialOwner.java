package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "beneficial_owners")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BeneficialOwner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String nationality;

    // Encrypted passport/ID number
    @Convert(converter = com.teleport.marketplace.security.SensitiveDataConverter.class)
    @Column(nullable = false)
    private String passportNumber;

    @Column(nullable = false)
    private BigDecimal ownershipPercentage;

    @Column(nullable = false)
    private Boolean isPep; // Politically Exposed Person

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
