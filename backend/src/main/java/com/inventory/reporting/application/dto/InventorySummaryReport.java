package com.inventory.reporting.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class InventorySummaryReport {
    private Long totalProducts;
    private Long activeProducts;
    private Long lowStockProducts;
    private BigDecimal totalInventoryValue;
    private Map<String, Long> statusDistribution;
    private Map<String, BigDecimal> warehouseValues;
    private LocalDateTime generatedAt;
}
