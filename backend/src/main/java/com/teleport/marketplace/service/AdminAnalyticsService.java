package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.AdminMetric;
import com.teleport.marketplace.repository.AdminMetricRepository;
import com.teleport.marketplace.repository.CompanyRepository;
import com.teleport.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings({"null"})
@Service
@RequiredArgsConstructor
public class AdminAnalyticsService {

    private final AdminMetricRepository metricRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    // Assume we have TransactionRepository or use EscrowPaymentRepository

    public Map<String, Object> getInvestorDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        dashboard.put("activeUsers", userRepository.count()); // Simple count for now
        dashboard.put("activeCompanies", companyRepository.count());

        // Fetch latest computed metrics from database
        dashboard.put("monthlyGMV", getLatestMetricValue("MONTHLY_GMV"));
        dashboard.put("averageEscrowValue", getLatestMetricValue("AVG_ESCROW_VALUE"));
        dashboard.put("conversionRate", getLatestMetricValue("RFQ_TO_DEAL_RATIO"));

        return dashboard;
    }

    private BigDecimal getLatestMetricValue(String name) {
        return metricRepository.findByNameOrderByTimestampDesc(name)
                .stream()
                .findFirst()
                .map(AdminMetric::getValue)
                .orElse(BigDecimal.ZERO);
    }

    public void recordMetric(String name, BigDecimal value) {
        AdminMetric metric = AdminMetric.builder()
                .name(name)
                .value(value)
                .timestamp(LocalDateTime.now())
                .build();
        metricRepository.save(metric);
    }
}
