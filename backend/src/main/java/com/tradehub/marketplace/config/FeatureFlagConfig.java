package com.tradehub.marketplace.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Feature Flag Configuration
 * 
 * Provides centralized feature toggle management for GA launch
 * Enables/disables features without code deployment
 * 
 * Compliance: Operational readiness requirement for GA
 */
@Configuration
@ConfigurationProperties(prefix = "feature.flag")
public class FeatureFlagConfig {

    private boolean rfqCreationEnabled = true;
    private boolean biddingEnabled = true;
    private boolean paymentsEnabled = true;
    private boolean messagingEnabled = true;
    private boolean escrowEnabled = true;
    private boolean kycVerificationEnabled = true;
    private boolean sanctionsScreeningEnabled = true;
    private boolean globalKillSwitch = false;

    // Feature-specific flags
    private Map<String, Boolean> features = new HashMap<>();

    public FeatureFlagConfig() {
        // Initialize default feature flags
        features.put("rfq_creation", true);
        features.put("bidding", true);
        features.put("payments", true);
        features.put("messaging", true);
        features.put("escrow", true);
        features.put("kyc_verification", true);
        features.put("sanctions_screening", true);
        features.put("dispute_resolution", true);
        features.put("document_upload", true);
        features.put("trust_scoring", true);
    }

    /**
     * Check if a feature is enabled
     * 
     * @param featureName Feature name
     * @return true if enabled and global kill switch is off
     */
    public boolean isFeatureEnabled(String featureName) {
        // Global kill switch overrides all features
        if (globalKillSwitch) {
            return false;
        }

        return features.getOrDefault(featureName, false);
    }

    /**
     * Enable a feature
     */
    public void enableFeature(String featureName) {
        features.put(featureName, true);
    }

    /**
     * Disable a feature
     */
    public void disableFeature(String featureName) {
        features.put(featureName, false);
    }

    /**
     * Activate global kill switch - disables ALL features
     * Use in emergency situations only
     */
    public void activateKillSwitch() {
        this.globalKillSwitch = true;
    }

    /**
     * Deactivate global kill switch
     */
    public void deactivateKillSwitch() {
        this.globalKillSwitch = false;
    }

    /**
     * Check if global kill switch is active
     */
    public boolean isKillSwitchActive() {
        return globalKillSwitch;
    }

    // Getters and setters for individual flags

    public boolean isRfqCreationEnabled() {
        return !globalKillSwitch && rfqCreationEnabled;
    }

    public void setRfqCreationEnabled(boolean rfqCreationEnabled) {
        this.rfqCreationEnabled = rfqCreationEnabled;
        features.put("rfq_creation", rfqCreationEnabled);
    }

    public boolean isBiddingEnabled() {
        return !globalKillSwitch && biddingEnabled;
    }

    public void setBiddingEnabled(boolean biddingEnabled) {
        this.biddingEnabled = biddingEnabled;
        features.put("bidding", biddingEnabled);
    }

    public boolean isPaymentsEnabled() {
        return !globalKillSwitch && paymentsEnabled;
    }

    public void setPaymentsEnabled(boolean paymentsEnabled) {
        this.paymentsEnabled = paymentsEnabled;
        features.put("payments", paymentsEnabled);
    }

    public boolean isMessagingEnabled() {
        return !globalKillSwitch && messagingEnabled;
    }

    public void setMessagingEnabled(boolean messagingEnabled) {
        this.messagingEnabled = messagingEnabled;
        features.put("messaging", messagingEnabled);
    }

    public boolean isEscrowEnabled() {
        return !globalKillSwitch && escrowEnabled;
    }

    public void setEscrowEnabled(boolean escrowEnabled) {
        this.escrowEnabled = escrowEnabled;
        features.put("escrow", escrowEnabled);
    }

    public boolean isKycVerificationEnabled() {
        return !globalKillSwitch && kycVerificationEnabled;
    }

    public void setKycVerificationEnabled(boolean kycVerificationEnabled) {
        this.kycVerificationEnabled = kycVerificationEnabled;
        features.put("kyc_verification", kycVerificationEnabled);
    }

    public boolean isSanctionsScreeningEnabled() {
        return !globalKillSwitch && sanctionsScreeningEnabled;
    }

    public void setSanctionsScreeningEnabled(boolean sanctionsScreeningEnabled) {
        this.sanctionsScreeningEnabled = sanctionsScreeningEnabled;
        features.put("sanctions_screening", sanctionsScreeningEnabled);
    }

    public boolean isGlobalKillSwitch() {
        return globalKillSwitch;
    }

    public void setGlobalKillSwitch(boolean globalKillSwitch) {
        this.globalKillSwitch = globalKillSwitch;
    }

    public Map<String, Boolean> getFeatures() {
        return features;
    }

    public void setFeatures(Map<String, Boolean> features) {
        this.features = features;
    }

    /**
     * Get all feature flags status
     */
    public Map<String, Boolean> getAllFeatureFlags() {
        Map<String, Boolean> allFlags = new HashMap<>(features);
        allFlags.put("global_kill_switch", globalKillSwitch);
        return allFlags;
    }
}
