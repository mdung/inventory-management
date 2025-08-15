package com.inventory.inventory.application.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class StockItemSearchRequest {
    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private String status;
    private Boolean lowStock;
}
