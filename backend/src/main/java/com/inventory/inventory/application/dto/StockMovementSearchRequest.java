package com.inventory.inventory.application.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class StockMovementSearchRequest {
    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private String movementType;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String referenceType;
    private UUID referenceId;
}
