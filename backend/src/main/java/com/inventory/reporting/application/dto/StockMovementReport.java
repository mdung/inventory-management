package com.inventory.reporting.application.dto;

import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.masterdata.domain.entity.Product;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class StockMovementReport {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long totalMovements;
    private Map<String, Long> movementTypeCounts;
    private Map<String, BigDecimal> movementTypeQuantities;
    private List<Product> topProductsByVolume;
    private List<StockMovement> movements;
    private LocalDateTime generatedAt;
}
