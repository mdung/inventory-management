package com.inventory.inventory.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for count variance response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountVarianceResponse {
    
    private UUID id;
    private UUID tenantId;
    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private String productName;
    private String productSku;
    private String lotNumber;
    private String serialNumber;
    
    private BigDecimal expectedQuantity;
    private BigDecimal actualQuantity;
    private BigDecimal variance;
    private BigDecimal variancePercentage;
    private String varianceType; // OVER, UNDER, EXACT
    
    private String countedBy;
    private LocalDateTime countedAt;
    private String notes;
    private String status;
    
    // Additional metadata
    private String warehouseName;
    private String locationName;
    private String uom;
    private BigDecimal unitCost;
    private BigDecimal varianceValue;
    
    // Variance analysis
    private String varianceReason;
    private String correctiveAction;
    private Boolean requiresInvestigation;
}








































