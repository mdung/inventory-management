package com.inventory.inventory.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventorySummaryResponse {

    private long totalProducts;
    private long activeProducts;
    private long lowStockProducts;
    private BigDecimal totalInventoryValue;
}
