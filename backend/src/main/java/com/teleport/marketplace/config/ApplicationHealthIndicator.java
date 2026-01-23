package com.teleport.marketplace.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;

@SuppressWarnings({"unused"})
@Component
public class ApplicationHealthIndicator implements HealthIndicator {

    private static final double CPU_THRESHOLD = 0.8;
    private static final double MEMORY_THRESHOLD = 0.85;

    @Override
    public Health health() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryBean.getHeapMemoryUsage().getMax();
        double memoryUsage = (double) heapUsed / heapMax;
        
        int threadCount = threadBean.getThreadCount();
        int peakThreadCount = threadBean.getPeakThreadCount();
        
        Health.Builder builder = Health.up();
        
        if (memoryUsage > MEMORY_THRESHOLD) {
            builder = Health.down()
                .withDetail("reason", "High memory usage detected");
        }
        
        return builder
            .withDetail("heapUsed", heapUsed / (1024 * 1024) + " MB")
            .withDetail("heapMax", heapMax / (1024 * 1024) + " MB")
            .withDetail("memoryUsagePercent", String.format("%.2f%%", memoryUsage * 100))
            .withDetail("activeThreads", threadCount)
            .withDetail("peakThreads", peakThreadCount)
            .build();
    }
}
