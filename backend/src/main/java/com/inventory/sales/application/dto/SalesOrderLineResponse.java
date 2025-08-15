package com.inventory.sales.application.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class SalesOrderLineResponse {
    private UUID id;
    private UUID productId;
    private String productName;
    private String productSku;
    private BigDecimal quantity;
    private BigDecimal quantityShipped;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String notes;
}
