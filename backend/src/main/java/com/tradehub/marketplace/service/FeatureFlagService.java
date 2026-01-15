package com.tradehub.marketplace.service;

import com.tradehub.marketplace.entity.SystemFlag;
import com.tradehub.marketplace.repository.SystemFlagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final SystemFlagRepository flagRepository;

    @Cacheable(value = "systemFlags", key = "#key")
    public boolean isEnabled(String key) {
        return flagRepository.findByKey(key)
                .map(SystemFlag::isEnabled)
                .orElse(false);
    }

    public String getFlagValue(String key) {
        return flagRepository.findByKey(key)
                .map(SystemFlag::getValue)
                .orElse(null);
    }

    @CacheEvict(value = "systemFlags", key = "#key")
    public void setFlag(String key, boolean enabled) {
        flagRepository.findByKey(key).ifPresent(flag -> {
            flag.setEnabled(enabled);
            flagRepository.save(flag);
        });
    }

    public boolean isMaintenanceMode() {
        return "true".equalsIgnoreCase(getFlagValue("maintenance_mode"));
    }
}
