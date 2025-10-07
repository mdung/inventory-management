package com.inventory.reporting.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.reporting.application.service.ReportingService;
import com.inventory.reporting.application.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;

/**
 * REST Controller for Reporting functionality.
 * Provides endpoints for generating various reports and analytics.
 */
@RestController
@RequestMapping("/v1/reports")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reporting", description = "Reporting and analytics endpoints")
public class ReportingController {

    private final ReportingService reportingService;

    /**
     * Generate inventory summary report.
     */
    @GetMapping("/inventory/summary")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate inventory summary report", description = "Generates a comprehensive summary of inventory status")
    public ResponseEntity<ApiResponse<InventorySummaryReport>> generateInventorySummary(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating inventory summary report for tenant: {}", tenantId);
        
        InventorySummaryReport report = reportingService.generateInventorySummary(tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Inventory summary report generated successfully"));
    }

    /**
     * Generate stock movement report for a specific period.
     */
    @GetMapping("/inventory/movements")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate stock movement report", description = "Generates a report of stock movements within a date range")
    public ResponseEntity<ApiResponse<StockMovementReport>> generateStockMovementReport(
            @Parameter(description = "Start date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating stock movement report for tenant: {} from {} to {}", tenantId, startDate, endDate);
        
        StockMovementReport report = reportingService.generateStockMovementReport(startDate, endDate, tenantId, pageable);
        return ResponseEntity.ok(ApiResponse.success(report, "Stock movement report generated successfully"));
    }

    /**
     * Generate low stock report.
     */
    @GetMapping("/inventory/low-stock")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate low stock report", description = "Generates a report of products with low or zero stock")
    public ResponseEntity<ApiResponse<LowStockReport>> generateLowStockReport(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating low stock report for tenant: {}", tenantId);
        
        LowStockReport report = reportingService.generateLowStockReport(tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Low stock report generated successfully"));
    }

    /**
     * Generate sales performance report for a specific period.
     */
    @GetMapping("/sales/performance")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate sales performance report", description = "Generates a report of sales performance within a date range")
    public ResponseEntity<ApiResponse<SalesPerformanceReport>> generateSalesPerformanceReport(
            @Parameter(description = "Start date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating sales performance report for tenant: {} from {} to {}", tenantId, startDate, endDate);
        
        SalesPerformanceReport report = reportingService.generateSalesPerformanceReport(startDate, endDate, tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Sales performance report generated successfully"));
    }

    /**
     * Generate purchasing performance report for a specific period.
     */
    @GetMapping("/purchasing/performance")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate purchasing performance report", description = "Generates a report of purchasing performance within a date range")
    public ResponseEntity<ApiResponse<PurchasingPerformanceReport>> generatePurchasingPerformanceReport(
            @Parameter(description = "Start date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for the report period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating purchasing performance report for tenant: {} from {} to {}", tenantId, startDate, endDate);
        
        PurchasingPerformanceReport report = reportingService.generatePurchasingPerformanceReport(startDate, endDate, tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Purchasing performance report generated successfully"));
    }

    /**
     * Generate inventory aging report.
     */
    @GetMapping("/inventory/aging")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate inventory aging report", description = "Generates a report of inventory aging by movement date")
    public ResponseEntity<ApiResponse<InventoryAgingReport>> generateInventoryAgingReport(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating inventory aging report for tenant: {}", tenantId);
        
        InventoryAgingReport report = reportingService.generateInventoryAgingReport(tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Inventory aging report generated successfully"));
    }

    /**
     * Generate warehouse utilization report.
     */
    @GetMapping("/warehouse/utilization")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate warehouse utilization report", description = "Generates a report of warehouse space utilization")
    public ResponseEntity<ApiResponse<WarehouseUtilizationReport>> generateWarehouseUtilizationReport(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating warehouse utilization report for tenant: {}", tenantId);
        
        WarehouseUtilizationReport report = reportingService.generateWarehouseUtilizationReport(tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Warehouse utilization report generated successfully"));
    }

    /**
     * Generate custom report based on specified criteria.
     */
    @PostMapping("/custom")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate custom report", description = "Generates a custom report based on specified criteria")
    public ResponseEntity<ApiResponse<CustomReport>> generateCustomReport(
            @Valid @RequestBody CustomReportRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        log.info("Generating custom report for tenant: {} with type: {}", tenantId, request.getReportType());
        
        CustomReport report = reportingService.generateCustomReport(request, tenantId);
        return ResponseEntity.ok(ApiResponse.success(report, "Custom report generated successfully"));
    }

    /**
     * Generate inventory trends report for a specific period.
     */
    @GetMapping("/inventory/trends")
    @PreAuthorize("hasAnyAuthority('REPORTING_READ','REPORT_READ')")
    @Operation(summary = "Generate inventory trends report", description = "Generates trends analysis for inventory over a specified period")
    public ResponseEntity<ApiResponse<InventoryTrendsResponse>> generateInventoryTrends(
            @Parameter(description = "Start date for the trends period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for the trends period")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Period grouping (DAILY, WEEKLY, MONTHLY)")
            @RequestParam(defaultValue = "DAILY") String period,
            
            @Parameter(description = "Optional warehouse ID to filter by")
            @RequestParam(required = false) String warehouseId,
            
            @Parameter(description = "Optional category ID to filter by")
            @RequestParam(required = false) String categoryId,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating inventory trends report for tenant: {} from {} to {} with period: {}", 
                tenantId, startDate, endDate, period);
        
        InventoryTrendsRequest trendsRequest = InventoryTrendsRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .period(period)
                .warehouseId(warehouseId)
                .categoryId(categoryId)
                .build();
        
        InventoryTrendsResponse trends = reportingService.generateInventoryTrends(trendsRequest, tenantId);
        return ResponseEntity.ok(ApiResponse.success(trends, "Inventory trends report generated successfully"));
    }

    /**
     * Generate dashboard summary with key metrics.
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    @Operation(summary = "Generate dashboard summary", description = "Generates a summary of key metrics for dashboard display")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> generateDashboardSummary(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Generating dashboard summary for tenant: {}", tenantId);
        
        // Generate multiple reports for dashboard
        InventorySummaryReport inventorySummary = reportingService.generateInventorySummary(tenantId);
        LowStockReport lowStockReport = reportingService.generateLowStockReport(tenantId);
        
        // Get current date for period-based reports
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        
        SalesPerformanceReport salesReport = reportingService.generateSalesPerformanceReport(startOfMonth, now, tenantId);
        PurchasingPerformanceReport purchasingReport = reportingService.generatePurchasingPerformanceReport(startOfMonth, now, tenantId);
        
        DashboardSummaryResponse dashboard = DashboardSummaryResponse.builder()
                .inventorySummary(inventorySummary)
                .lowStockSummary(lowStockReport)
                .salesSummary(salesReport)
                .purchasingSummary(purchasingReport)
                .generatedAt(now)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(dashboard, "Dashboard summary generated successfully"));
    }
}
