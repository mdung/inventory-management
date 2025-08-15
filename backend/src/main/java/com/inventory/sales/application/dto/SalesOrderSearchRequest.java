package com.inventory.sales.application.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class SalesOrderSearchRequest {
    private UUID customerId;
    private String status;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private String orderNumber;
}
