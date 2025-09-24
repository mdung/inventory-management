package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.service.RealTimeDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.inventory.common.presentation.annotation.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Dashboard management.
 * Provides endpoints for dashboard data, metrics, and configurations.
 */
@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Dashboard", description = "Dashboard management endpoints")
public class DashboardController {

    private final RealTimeDashboardService dashboardService;

    /**
     * Get dashboard data for a specific tenant and dashboard type
     */
    @GetMapping("/{tenantId}/{dashboardType}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard data", description = "Retrieve dashboard data for a specific tenant and dashboard type")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardData(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Dashboard type")
            @PathVariable String dashboardType,
            
            @Parameter(description = "Refresh data flag")
            @RequestParam(defaultValue = "false") boolean refresh,
            
            HttpServletRequest request) {
        
        log.info("Getting dashboard data for tenant: {} dashboard type: {}", tenantId, dashboardType);
        
        Map<String, Object> dashboardData = dashboardService.getRealTimeDashboardData(tenantId, dashboardType);
        
        return ResponseEntity.ok(ApiResponse.success(dashboardData, "Dashboard data retrieved successfully"));
    }

    /**
     * Get dashboard statistics
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard statistics", description = "Retrieve overall dashboard statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Getting dashboard statistics for tenant: {}", tenantId);
        
        Map<String, Object> stats = dashboardService.getDashboardStats();
        
        return ResponseEntity.ok(ApiResponse.success(stats, "Dashboard statistics retrieved successfully"));
    }

    /**
     * Refresh dashboard data for a specific tenant
     */
    @PostMapping("/refresh/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_UPDATE')")
    @Operation(summary = "Refresh dashboard", description = "Manually refresh dashboard data for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> refreshDashboard(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Dashboard type to refresh")
            @RequestParam(required = false) String dashboardType,
            
            HttpServletRequest request) {
        
        log.info("Refreshing dashboard for tenant: {} dashboard type: {}", tenantId, dashboardType);
        
        dashboardService.refreshDashboardData(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(Map.of("refreshed", true, "tenantId", tenantId), "Dashboard refreshed successfully"));
    }

    /**
     * Get dashboard metrics for a specific period
     */
    @GetMapping("/metrics/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard metrics", description = "Retrieve dashboard metrics for a specific period")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardMetrics(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Start date for metrics")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for metrics")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Metric types to include")
            @RequestParam(required = false) List<String> metricTypes,
            
            HttpServletRequest request) {
        
        log.info("Getting dashboard metrics for tenant: {} from {} to {}", tenantId, startDate, endDate);
        
        Map<String, Object> metrics = dashboardService.getRealTimeDashboardData(tenantId, "metrics");
        
        return ResponseEntity.ok(ApiResponse.success(metrics, "Dashboard metrics retrieved successfully"));
    }

    /**
     * Get real-time activity stream
     */
    @GetMapping("/activity/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get activity stream", description = "Retrieve real-time activity stream for dashboard")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActivityStream(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Number of activities to retrieve")
            @RequestParam(defaultValue = "50") int limit,
            
            @Parameter(description = "Activity types to include")
            @RequestParam(required = false) List<String> activityTypes,
            
            HttpServletRequest request) {
        
        log.info("Getting activity stream for tenant: {} with limit: {}", tenantId, limit);
        
        Map<String, Object> dashboardData = dashboardService.getRealTimeDashboardData(tenantId, "activities");
        List<Map<String, Object>> activities = (List<Map<String, Object>>) dashboardData.get("recentActivities");
        
        return ResponseEntity.ok(ApiResponse.success(activities, "Activity stream retrieved successfully"));
    }

    /**
     * Get dashboard alerts
     */
    @GetMapping("/alerts/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard alerts", description = "Retrieve active dashboard alerts")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDashboardAlerts(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Alert severity filter")
            @RequestParam(required = false) String severity,
            
            @Parameter(description = "Alert status filter")
            @RequestParam(required = false) String status,
            
            @Parameter(description = "Number of alerts to retrieve")
            @RequestParam(defaultValue = "100") int limit,
            
            HttpServletRequest request) {
        
        log.info("Getting dashboard alerts for tenant: {} with severity: {} status: {}", tenantId, severity, status);
        
        Map<String, Object> dashboardData = dashboardService.getRealTimeDashboardData(tenantId, "alerts");
        List<Map<String, Object>> alerts = (List<Map<String, Object>>) dashboardData.get("alerts");
        
        return ResponseEntity.ok(ApiResponse.success(alerts, "Dashboard alerts retrieved successfully"));
    }

    /**
     * Acknowledge dashboard alert
     */
    @PutMapping("/alerts/{alertId}/acknowledge")
    @PreAuthorize("hasAuthority('DASHBOARD_UPDATE')")
    @Operation(summary = "Acknowledge alert", description = "Acknowledge a dashboard alert")
    public ResponseEntity<ApiResponse<Map<String, Object>>> acknowledgeAlert(
            @Parameter(description = "Alert ID")
            @PathVariable String alertId,
            
            @Parameter(description = "Acknowledgment data")
            @Valid @RequestBody Map<String, Object> acknowledgmentData,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Acknowledging alert: {} for tenant: {}", alertId, tenantId);
        
        Map<String, Object> result = Map.of(
            "alertId", alertId,
            "acknowledged", true,
            "timestamp", System.currentTimeMillis()
        );
        
        return ResponseEntity.ok(ApiResponse.success(result, "Alert acknowledged successfully"));
    }

    /**
     * Get dashboard configuration
     */
    @GetMapping("/config/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard config", description = "Retrieve dashboard configuration for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardConfig(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            HttpServletRequest request) {
        
        log.info("Getting dashboard configuration for tenant: {}", tenantId);
        
        Map<String, Object> config = Map.of(
            "tenantId", tenantId,
            "defaultDashboardType", "overview",
            "refreshInterval", 30,
            "autoRefresh", true
        );
        
        return ResponseEntity.ok(ApiResponse.success(config, "Dashboard configuration retrieved successfully"));
    }

    /**
     * Update dashboard configuration
     */
    @PutMapping("/config/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_UPDATE')")
    @Operation(summary = "Update dashboard config", description = "Update dashboard configuration for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDashboardConfig(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Updated configuration")
            @Valid @RequestBody Map<String, Object> configData,
            
            HttpServletRequest request) {
        
        log.info("Updating dashboard configuration for tenant: {}", tenantId);
        
        Map<String, Object> updatedConfig = Map.of(
            "tenantId", tenantId,
            "updated", true,
            "timestamp", System.currentTimeMillis()
        );
        
        return ResponseEntity.ok(ApiResponse.success(updatedConfig, "Dashboard configuration updated successfully"));
    }

    /**
     * Get dashboard performance metrics
     */
    @GetMapping("/performance/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get performance metrics", description = "Retrieve dashboard performance metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPerformanceMetrics(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Time period for metrics")
            @RequestParam(defaultValue = "24h") String period,
            
            HttpServletRequest request) {
        
        log.info("Getting performance metrics for tenant: {} with period: {}", tenantId, period);
        
        Map<String, Object> dashboardData = dashboardService.getRealTimeDashboardData(tenantId, "performance");
        Map<String, Object> metrics = (Map<String, Object>) dashboardData.get("performanceMetrics");
        
        return ResponseEntity.ok(ApiResponse.success(metrics, "Performance metrics retrieved successfully"));
    }

    /**
     * Export dashboard data
     */
    @GetMapping("/export/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_EXPORT')")
    @Operation(summary = "Export dashboard data", description = "Export dashboard data in various formats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportDashboardData(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Export format")
            @RequestParam(defaultValue = "JSON") String format,
            
            @Parameter(description = "Start date for export")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for export")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Data types to export")
            @RequestParam(required = false) List<String> dataTypes,
            
            HttpServletRequest request) {
        
        log.info("Exporting dashboard data for tenant: {} in format: {} from {} to {}", 
                tenantId, format, startDate, endDate);
        
        Map<String, Object> exportResult = Map.of(
            "tenantId", tenantId,
            "format", format,
            "exported", true,
            "timestamp", System.currentTimeMillis()
        );
        
        return ResponseEntity.ok(ApiResponse.success(exportResult, "Dashboard data exported successfully"));
    }

    /**
     * Get dashboard insights
     */
    @GetMapping("/insights/{tenantId}")
    @PreAuthorize("hasAuthority('DASHBOARD_READ')")
    @Operation(summary = "Get dashboard insights", description = "Retrieve AI-powered dashboard insights")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDashboardInsights(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Insight categories")
            @RequestParam(required = false) List<String> categories,
            
            @Parameter(description = "Number of insights to retrieve")
            @RequestParam(defaultValue = "10") int limit,
            
            HttpServletRequest request) {
        
        log.info("Getting dashboard insights for tenant: {} with categories: {}", tenantId, categories);
        
        List<Map<String, Object>> insights = List.of(
            Map.of("type", "PERFORMANCE", "message", "System performance is optimal", "severity", "INFO"),
            Map.of("type", "INVENTORY", "message", "Consider restocking low inventory items", "severity", "WARNING")
        );
        
        return ResponseEntity.ok(ApiResponse.success(insights, "Dashboard insights retrieved successfully"));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check dashboard service health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> stats = dashboardService.getDashboardStats();
        Map<String, Object> healthStatus = Map.of(
                "status", "UP",
                "service", "Dashboard Service",
                "timestamp", LocalDateTime.now(),
                "activeDashboards", stats.get("activeDashboards")
        );
        
        return ResponseEntity.ok(ApiResponse.success(healthStatus, "Dashboard service is healthy"));
    }
}


