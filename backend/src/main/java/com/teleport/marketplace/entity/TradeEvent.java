package com.teleport.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trade_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeEvent extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "category")
    private String category; // EXPO, CONFERENCE, NETWORKING, SEMINAR

    @Column(name = "industry")
    private String industry; // AUTOMOTIVE, TEXTILES, ELECTRONICS, GENERAL

    // Location
    @Column(name = "venue_name")
    private String venueName;

    @Column(name = "city")
    private String city;

    @Column(name = "country")
    private String country;

    @Column(name = "is_virtual")
    @Builder.Default
    private Boolean isVirtual = false;

    @Column(name = "virtual_link")
    private String virtualLink;

    // Timing
    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "timezone")
    private String timezone;

    // Organizer
    @Column(name = "organizer_name")
    private String organizerName;

    @Column(name = "website_url")
    private String websiteUrl;

    // Media
    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "banner_url")
    private String bannerUrl;

    // Stats
    @Column(name = "attendee_count")
    @Builder.Default
    private Integer attendeeCount = 0;

    @Column(name = "exhibitor_count")
    @Builder.Default
    private Integer exhibitorCount = 0;

    @Column(name = "is_featured")
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "is_partner_event")
    @Builder.Default
    private Boolean isPartnerEvent = false;

    @ManyToMany
    @JoinTable(name = "event_participants", joinColumns = @JoinColumn(name = "event_id"), inverseJoinColumns = @JoinColumn(name = "company_id"))
    @Builder.Default
    private List<Company> participatingCompanies = new ArrayList<>();
}
