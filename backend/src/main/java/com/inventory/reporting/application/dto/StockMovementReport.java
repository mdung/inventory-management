package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.masterdata.domain.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for stock movement report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementReport {
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private long totalMovements;
    private Map<String, Long> movementTypeCounts;
    private Map<String, BigDecimal> movementTypeQuantities;
    private List<Product> topProductsByVolume;
    private List<StockMovement> movements;
    private LocalDateTime generatedAt;
}
