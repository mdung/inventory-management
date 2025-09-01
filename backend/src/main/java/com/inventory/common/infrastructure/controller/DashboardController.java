package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.service.RealTimeDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * REST Controller for Dashboard management.
 * Provides endpoints for dashboard data, metrics, and configurations.
 */
@RestController
@RequestMapping("/api/v1/dashboard")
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
            @PathVariable String dashboardType) {
        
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
    public ResponseEntity<ApiResponse<String>> refreshDashboard(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId) {
        
        log.info("Refreshing dashboard for tenant: {}", tenantId);
        
        dashboardService.refreshDashboardData(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success("Dashboard refresh initiated", "Dashboard refresh initiated successfully"));
    }
}


