package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.masterdata.domain.entity.Product;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class LowStockReport {
    private List<StockItem> lowStockItems;
    private List<StockItem> outOfStockItems;
    private Map<UUID, List<StockItem>> lowStockByProduct;
    private Map<UUID, List<StockItem>> outOfStockByProduct;
    private Map<UUID, Product> products;
    private Integer totalLowStockProducts;
    private Integer totalOutOfStockProducts;
    private LocalDateTime generatedAt;
}
