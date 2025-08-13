package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for warehouse utilization report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseUtilizationReport {
    
    private Map<UUID, WarehouseUtilization> warehouseUtilizations;
    private long totalWarehouses;
    private LocalDateTime generatedAt;
}
