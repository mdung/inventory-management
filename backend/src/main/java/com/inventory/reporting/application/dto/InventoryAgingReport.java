package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockItem;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class InventoryAgingReport {
    private Map<String, List<StockItem>> agingCategories;
    private Map<String, BigDecimal> categoryValues;
    private Map<String, Long> categoryCounts;
    private Integer totalItems;
    private LocalDateTime generatedAt;
}
