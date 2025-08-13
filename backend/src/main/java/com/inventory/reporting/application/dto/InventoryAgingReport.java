package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for inventory aging report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryAgingReport {
    
    private Map<String, List<StockItem>> agingCategories;
    private Map<String, BigDecimal> categoryValues;
    private Map<String, Long> categoryCounts;
    private long totalItems;
    private LocalDateTime generatedAt;
}
