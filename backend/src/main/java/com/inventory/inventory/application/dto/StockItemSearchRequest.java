package com.inventory.inventory.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockItemSearchRequest {

    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private String status;
    private Boolean lowStock;
}
