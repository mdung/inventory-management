package com.inventory.purchasing.application.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PurchaseOrderSearchRequest {
    private UUID supplierId;
    private String status;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private String orderNumber;
}
