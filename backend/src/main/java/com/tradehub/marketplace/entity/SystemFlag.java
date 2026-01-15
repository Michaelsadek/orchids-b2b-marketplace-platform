package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "system_flags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemFlag extends BaseEntity {

    @Column(name = "flag_key", nullable = false, unique = true)
    private String key;

    @Column(name = "flag_value", nullable = false)
    private String value;

    @Column(name = "description")
    private String description;

    @Column(name = "is_enabled")
    private boolean enabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "flag_type")
    private FlagType type;

    public enum FlagType {
        FEATURE_FLAG, ENVIRONMENT_TOGGLE, MAINTENANCE_MODE
    }
}
