package com.inventory.reporting.application.dto;

import com.inventory.masterdata.domain.entity.Warehouse;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
public class WarehouseUtilizationReport {
    private Map<UUID, WarehouseUtilization> warehouseUtilizations;
    private Integer totalWarehouses;
    private LocalDateTime generatedAt;
    
    @Data
    @Builder
    public static class WarehouseUtilization {
        private Warehouse warehouse;
        private Long totalLocations;
        private Long occupiedLocations;
        private Double utilizationPercentage;
        private BigDecimal totalValue;
        private Integer itemCount;
    }
}
