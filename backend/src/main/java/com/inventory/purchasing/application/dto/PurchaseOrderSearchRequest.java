package com.inventory.purchasing.application.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PurchaseOrderSearchRequest {
    private String search;        // free text for poNumberLike
    private UUID supplierId;
    private String status;        // may be "", null, or enum text
    private LocalDate dateFrom;   // if currently LocalDate
    private LocalDate dateTo;
    private String poNumber;      // keep for backward compatibility
}
