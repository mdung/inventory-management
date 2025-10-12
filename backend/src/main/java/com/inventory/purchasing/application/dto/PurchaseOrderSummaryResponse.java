package com.inventory.purchasing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderSummaryResponse {
    private long totalPurchaseOrders;
    private long pendingApprovalCount;
    private long orderedCount;
    private long receivedCount;
    private BigDecimal totalValue;
    private BigDecimal averageOrderValue;
}












