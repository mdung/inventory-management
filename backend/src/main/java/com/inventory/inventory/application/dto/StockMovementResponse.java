package com.inventory.inventory.application.dto;

import com.inventory.inventory.domain.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementResponse {

    private UUID id;
    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private MovementType movementType;
    private BigDecimal quantity;
    private BigDecimal quantityBefore;
    private BigDecimal quantityAfter;
    private String reference;
    private String referenceType;
    private UUID referenceId;
    private String notes;
    private LocalDateTime movementDate;
    private LocalDateTime createdAt;
}
