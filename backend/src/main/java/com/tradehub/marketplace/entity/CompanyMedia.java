package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "company_media")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyMedia extends BaseEntity {
    
    public enum MediaType {
        IMAGE, VIDEO, CERTIFICATE
    }
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType type;
    
    @Column(nullable = false)
    private String url;
    
    private String title;
    
    @Column(name = "is_public")
    private boolean isPublic = true;
}
