package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "search_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchLog extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(nullable = false)
    private String query;
    
    @ElementCollection
    @CollectionTable(name = "search_log_filters", joinColumns = @JoinColumn(name = "search_log_id"))
    @MapKeyColumn(name = "filter_key")
    @Column(name = "filter_value")
    @Builder.Default
    private Map<String, String> filters = new HashMap<>();
    
    @Column(name = "results_count")
    private Integer resultsCount;
}
