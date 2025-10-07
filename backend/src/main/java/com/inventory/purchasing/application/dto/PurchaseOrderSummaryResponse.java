package com.inventory.purchasing.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PurchaseOrderSummaryResponse {
    private long totalPurchaseOrders;
    private long pendingApprovalCount;
    private long orderedCount;
    private long receivedCount;
    private BigDecimal totalValue;
    private BigDecimal averageOrderValue;
}











