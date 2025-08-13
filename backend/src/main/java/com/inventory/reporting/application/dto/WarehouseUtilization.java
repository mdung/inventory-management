package com.inventory.reporting.application.dto;

import com.inventory.masterdata.domain.entity.Warehouse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for warehouse utilization data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseUtilization {
    
    private Warehouse warehouse;
    private long totalLocations;
    private long occupiedLocations;
    private double utilizationPercentage;
    private BigDecimal totalValue;
    private long itemCount;
}
