package com.inventory.purchasing.application.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ReceivePurchaseOrderRequest {
    private List<ReceiveLineRequest> lines;
    
    @Data
    public static class ReceiveLineRequest {
        private UUID lineId;
        private UUID locationId;
        private java.math.BigDecimal quantityReceived;
        private String notes;
    }
}
