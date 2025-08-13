package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for inventory summary report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventorySummaryReport {
    
    private long totalProducts;
    private long activeProducts;
    private long lowStockProducts;
    private BigDecimal totalInventoryValue;
    private Map<String, Long> statusDistribution;
    private Map<String, BigDecimal> warehouseValues;
    private LocalDateTime generatedAt;
}
