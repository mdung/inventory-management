package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.masterdata.domain.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for low stock report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LowStockReport {
    
    private List<StockItem> lowStockItems;
    private List<StockItem> outOfStockItems;
    private Map<UUID, List<StockItem>> lowStockByProduct;
    private Map<UUID, List<StockItem>> outOfStockByProduct;
    private Map<UUID, Product> products;
    private long totalLowStockProducts;
    private long totalOutOfStockProducts;
    private LocalDateTime generatedAt;
}
