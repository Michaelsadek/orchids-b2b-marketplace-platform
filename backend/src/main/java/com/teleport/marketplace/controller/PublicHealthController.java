package com.teleport.marketplace.controller;

import com.teleport.marketplace.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Public health controller for basic liveness checks.
 * 
 * This controller is intentionally dependency-free to ensure it works
 * even when the database, cache, or other services are unavailable.
 * 
 * Use cases:
 * - Load balancer health checks
 * - Kubernetes liveness probes
 * - Basic connectivity verification
 */
@RestController
@RequestMapping("/api/public")
public class PublicHealthController {

    @Value("${spring.application.name:tradehub-marketplace}")
    private String applicationName;

    @Value("${server.port:8081}")
    private String serverPort;

    /**
     * Basic health check endpoint.
     * 
     * This endpoint has NO external dependencies:
     * - No database calls
     * - No cache checks
     * - No service calls
     * 
     * It simply confirms the JVM and Spring context are running.
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> healthData = new LinkedHashMap<>();

        healthData.put("status", "UP");
        healthData.put("timestamp", Instant.now().toString());
        healthData.put("application", applicationName);
        healthData.put("port", serverPort);
        healthData.put("uptime", getUptime());
        healthData.put("javaVersion", System.getProperty("java.version"));

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", healthData));
    }

    /**
     * Minimal ping endpoint for the simplest possible response.
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    /**
     * Version endpoint for deployment verification.
     */
    @GetMapping("/version")
    public ResponseEntity<ApiResponse<Map<String, String>>> version() {
        Map<String, String> versionInfo = new LinkedHashMap<>();

        versionInfo.put("application", applicationName);
        versionInfo.put("javaVersion", System.getProperty("java.version"));
        versionInfo.put("osName", System.getProperty("os.name"));
        versionInfo.put("osVersion", System.getProperty("os.version"));

        return ResponseEntity.ok(ApiResponse.success("Version info", versionInfo));
    }

    private String getUptime() {
        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        long seconds = uptimeMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%dd %dh %dm", days, hours % 24, minutes % 60);
        } else if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds % 60);
        } else {
            return String.format("%ds", seconds);
        }
    }
}
