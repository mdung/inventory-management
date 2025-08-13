package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for dashboard summary response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {
    
    private InventorySummaryReport inventorySummary;
    private LowStockReport lowStockSummary;
    private SalesPerformanceReport salesSummary;
    private PurchasingPerformanceReport purchasingSummary;
    private LocalDateTime generatedAt;
}
