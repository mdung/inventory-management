package com.inventory.sales.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderResponse {

    private UUID id;
    private String orderNumber;
    private UUID customerId;
    private String customerName;
    private UUID warehouseId;
    private String warehouseName;
    private LocalDate orderDate;
    private LocalDate expectedShipDate;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal totalQuantity;
    private String notes;
    private List<SalesOrderLineResponse> lines;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
