package com.tradehub.marketplace.config;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    
    @Value("${stripe.api.key}")
    private String stripeApiKey;
    
    @Value("${stripe.webhook.secret}")
    private String webhookSecret;
    
    @Value("${stripe.platform.fee.percent:2.50}")
    private String platformFeePercent;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }
    
    public String getWebhookSecret() {
        return webhookSecret;
    }
    
    public String getPlatformFeePercent() {
        return platformFeePercent;
    }
}
