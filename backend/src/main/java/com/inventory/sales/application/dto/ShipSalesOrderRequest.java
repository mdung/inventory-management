package com.inventory.sales.application.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ShipSalesOrderRequest {
    private List<ShipLineRequest> lines;
    
    @Data
    public static class ShipLineRequest {
        private UUID lineId;
        private UUID locationId;
        private java.math.BigDecimal quantityShipped;
        private String notes;
    }
}
