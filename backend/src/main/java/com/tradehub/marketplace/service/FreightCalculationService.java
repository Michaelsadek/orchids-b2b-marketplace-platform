package com.tradehub.marketplace.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
@Slf4j
public class FreightCalculationService {

    private static final Logger log = LoggerFactory.getLogger(FreightCalculationService.class);

    private final Random random = new Random();

    @CircuitBreaker(name = "backendA", fallbackMethod = "fallbackCalculateFreight")
    @Bulkhead(name = "backendA")
    public BigDecimal calculateFreight(String from, String to, double weight) {
        log.info("Calculating freight from {} to {} for weight {}", from, to, weight);
        
        // Simulate external API call that might fail or be slow
        if (random.nextInt(10) > 7) {
            throw new RuntimeException("External Freight API is unavailable");
        }
        
        try {
            Thread.sleep(random.nextInt(1000)); // Simulate network latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return BigDecimal.valueOf(weight * 2.5);
    }

    public BigDecimal fallbackCalculateFreight(String from, String to, double weight, Exception e) {
        log.warn("Using fallback freight calculation due to: {}", e.getMessage());
        // Return a conservative estimate if the external service is down
        return BigDecimal.valueOf(weight * 3.0);
    }
}
