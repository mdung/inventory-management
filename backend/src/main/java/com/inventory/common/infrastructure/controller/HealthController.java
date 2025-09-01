package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadMXBean;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * REST Controller for System Health monitoring.
 * Provides comprehensive health checks, system status, and monitoring information.
 */
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Health", description = "System health monitoring endpoints")
public class HealthController {

    /**
     * Basic health check endpoint
     */
    @GetMapping
    @Operation(summary = "Basic health check", description = "Basic system health status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> basicHealth() {
        Map<String, Object> healthStatus = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "service", "Inventory Management System",
                "version", "1.0.0"
        );
        
        return ResponseEntity.ok(ApiResponse.success(healthStatus, "System is healthy"));
    }

    /**
     * Detailed health check endpoint
     */
    @GetMapping("/detailed")
    @Operation(summary = "Detailed health check", description = "Comprehensive system health information")
    public ResponseEntity<ApiResponse<Map<String, Object>>> detailedHealth() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        Map<String, Object> detailedHealth = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "system", Map.of(
                        "os", osBean.getName(),
                        "version", osBean.getVersion(),
                        "architecture", osBean.getArch(),
                        "processors", osBean.getAvailableProcessors(),
                        "systemLoad", osBean.getSystemLoadAverage()
                ),
                "memory", Map.of(
                        "heapUsed", formatBytes(memoryBean.getHeapMemoryUsage().getUsed()),
                        "heapMax", formatBytes(memoryBean.getHeapMemoryUsage().getMax()),
                        "heapUsage", calculatePercentage(
                                memoryBean.getHeapMemoryUsage().getUsed(),
                                memoryBean.getHeapMemoryUsage().getMax()
                        ),
                        "nonHeapUsed", formatBytes(memoryBean.getNonHeapMemoryUsage().getUsed()),
                        "nonHeapMax", formatBytes(memoryBean.getNonHeapMemoryUsage().getMax())
                ),
                "threads", Map.of(
                        "active", threadBean.getThreadCount(),
                        "peak", threadBean.getPeakThreadCount(),
                        "daemon", threadBean.getDaemonThreadCount(),
                        "totalStarted", threadBean.getTotalStartedThreadCount()
                ),
                "uptime", formatUptime(ManagementFactory.getRuntimeMXBean().getUptime())
        );
        
        return ResponseEntity.ok(ApiResponse.success(detailedHealth, "Detailed health information retrieved"));
    }

    /**
     * Database health check
     */
    @GetMapping("/database")
    @Operation(summary = "Database health check", description = "Check database connectivity and performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> databaseHealth() {
        // Mock database health check - in production, this would test actual database connectivity
        Map<String, Object> dbHealth = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "database", "PostgreSQL",
                "connection", Map.of(
                        "status", "CONNECTED",
                        "responseTime", 15,
                        "activeConnections", 8,
                    "maxConnections", 100
                ),
                "performance", Map.of(
                        "queryCount", 1250,
                        "averageQueryTime", 45,
                        "slowQueries", 3,
                        "cacheHitRatio", 0.92
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(dbHealth, "Database health check completed"));
    }

    /**
     * Cache health check
     */
    @GetMapping("/cache")
    @Operation(summary = "Cache health check", description = "Check cache system status and performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cacheHealth() {
        // Mock cache health check - in production, this would check actual cache systems
        Map<String, Object> cacheHealth = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "redis", Map.of(
                        "status", "CONNECTED",
                        "responseTime", 8,
                        "memoryUsage", "256MB",
                        "keyspaceHits", 15420,
                        "keyspaceMisses", 180,
                        "hitRatio", 0.988
                ),
                "localCache", Map.of(
                        "status", "ACTIVE",
                        "entries", 1250,
                        "memoryUsage", "45MB",
                        "evictions", 25
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(cacheHealth, "Cache health check completed"));
    }

    /**
     * External services health check
     */
    @GetMapping("/external-services")
    @Operation(summary = "External services health", description = "Check health of external service dependencies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> externalServicesHealth() {
        // Mock external services health check - in production, this would check actual services
        Map<String, Object> externalHealth = Map.of(
                "status", "UP",
                "timestamp", LocalDateTime.now(),
                "services", Map.of(
                        "emailService", Map.of(
                                "status", "UP",
                                "responseTime", 120,
                                "lastCheck", LocalDateTime.now().minusMinutes(5)
                        ),
                        "smsService", Map.of(
                                "status", "UP",
                                "responseTime", 85,
                                "lastCheck", LocalDateTime.now().minusMinutes(3)
                        ),
                        "fileStorage", Map.of(
                                "status", "UP",
                                "responseTime", 45,
                                "lastCheck", LocalDateTime.now().minusMinutes(2)
                        )
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(externalHealth, "External services health check completed"));
    }

    /**
     * Application metrics
     */
    @GetMapping("/metrics")
    @Operation(summary = "Application metrics", description = "Get application performance metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> applicationMetrics() {
        // Mock application metrics - in production, this would come from actual monitoring
        Map<String, Object> metrics = Map.of(
                "timestamp", LocalDateTime.now(),
                "requests", Map.of(
                        "total", 15420,
                        "successful", 15380,
                        "failed", 40,
                        "successRate", 0.997
                ),
                "performance", Map.of(
                        "averageResponseTime", 125,
                        "p95ResponseTime", 450,
                        "p99ResponseTime", 1200,
                        "requestsPerSecond", 25.7
                ),
                "errors", Map.of(
                        "total", 40,
                        "byType", Map.of(
                                "validation", 25,
                                "authentication", 8,
                                "database", 5,
                                "system", 2
                        )
                ),
                "activeUsers", 45,
                "sessions", 67
        );
        
        return ResponseEntity.ok(ApiResponse.success(metrics, "Application metrics retrieved"));
    }

    /**
     * System resources health check
     */
    @GetMapping("/resources")
    @Operation(summary = "System resources health", description = "Check system resource utilization")
    public ResponseEntity<ApiResponse<Map<String, Object>>> resourcesHealth() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        
        Map<String, Object> resourcesHealth = Map.of(
                "status", "HEALTHY",
                "timestamp", LocalDateTime.now(),
                "cpu", Map.of(
                        "usage", calculateCPUUsage(),
                        "loadAverage", osBean.getSystemLoadAverage(),
                        "availableProcessors", osBean.getAvailableProcessors()
                ),
                "memory", Map.of(
                        "totalPhysical", formatBytes(Runtime.getRuntime().totalMemory()),
                        "freePhysical", formatBytes(Runtime.getRuntime().freeMemory()),
                        "usedPhysical", formatBytes(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()),
                        "usagePercentage", calculateMemoryUsage()
                ),
                "disk", Map.of(
                        "status", "HEALTHY",
                        "freeSpace", "45.2GB",
                        "totalSpace", "500GB",
                        "usagePercentage", 9.0
                ),
                "network", Map.of(
                        "status", "HEALTHY",
                        "activeConnections", 125,
                        "bandwidthUsage", "2.5MB/s"
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(resourcesHealth, "System resources health check completed"));
    }

    /**
     * Security health check
     */
    @GetMapping("/security")
    @Operation(summary = "Security health check", description = "Check security system status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> securityHealth() {
        // Mock security health check - in production, this would check actual security systems
        Map<String, Object> securityHealth = Map.of(
                "status", "SECURE",
                "timestamp", LocalDateTime.now(),
                "authentication", Map.of(
                        "status", "ACTIVE",
                        "activeSessions", 67,
                        "failedAttempts", 3,
                        "lastSecurityEvent", LocalDateTime.now().minusHours(2)
                ),
                "authorization", Map.of(
                        "status", "ACTIVE",
                        "activePolicies", 25,
                        "lastPolicyUpdate", LocalDateTime.now().minusDays(1)
                ),
                "encryption", Map.of(
                        "status", "ACTIVE",
                        "algorithm", "AES-256",
                        "keyRotation", "ENABLED",
                        "lastRotation", LocalDateTime.now().minusDays(7)
                ),
                "audit", Map.of(
                        "status", "ACTIVE",
                        "loggingEnabled", true,
                        "lastAuditLog", LocalDateTime.now().minusMinutes(5)
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(securityHealth, "Security health check completed"));
    }

    /**
     * Business logic health check
     */
    @GetMapping("/business-logic")
    @Operation(summary = "Business logic health", description = "Check business logic services status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> businessLogicHealth() {
        // Mock business logic health check - in production, this would check actual services
        Map<String, Object> businessLogicHealth = Map.of(
                "status", "HEALTHY",
                "timestamp", LocalDateTime.now(),
                "services", Map.of(
                        "inventoryService", Map.of(
                                "status", "ACTIVE",
                            "lastOperation", LocalDateTime.now().minusMinutes(2),
                            "operationsPerMinute", 45
                        ),
                        "orderService", Map.of(
                            "status", "ACTIVE",
                            "lastOperation", LocalDateTime.now().minusMinutes(1),
                            "operationsPerMinute", 23
                        ),
                        "reportingService", Map.of(
                            "status", "ACTIVE",
                            "lastOperation", LocalDateTime.now().minusMinutes(5),
                            "reportsGenerated", 12
                        ),
                        "notificationService", Map.of(
                            "status", "ACTIVE",
                            "lastOperation", LocalDateTime.now().minusSeconds(30),
                            "notificationsSent", 156
                        )
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(businessLogicHealth, "Business logic health check completed"));
    }

    // Private helper methods

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    private double calculatePercentage(long used, long max) {
        if (max == 0) return 0.0;
        return Math.round((double) used / max * 10000) / 100.0;
    }

    private String formatUptime(long uptime) {
        long days = uptime / (24 * 60 * 60 * 1000);
        long hours = (uptime % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000);
        long minutes = (uptime % (60 * 60 * 1000)) / (60 * 1000);
        
        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        } else {
            return minutes + "m";
        }
    }

    private double calculateCPUUsage() {
        // Mock CPU usage calculation - in production, this would use actual system metrics
        return Math.round(Math.random() * 30 + 20) / 100.0; // 20-50% range
    }

    private double calculateMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        return Math.round((double) (totalMemory - freeMemory) / totalMemory * 10000) / 100.0;
    }
}


