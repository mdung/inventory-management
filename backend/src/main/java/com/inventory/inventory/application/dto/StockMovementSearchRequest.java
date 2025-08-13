package com.inventory.inventory.application.dto;

import com.inventory.inventory.domain.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementSearchRequest {

    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private MovementType movementType;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String referenceType;
    private UUID referenceId;
}
