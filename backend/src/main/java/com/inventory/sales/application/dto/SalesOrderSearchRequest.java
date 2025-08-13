package com.inventory.sales.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesOrderSearchRequest {

    private UUID customerId;
    private String status;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private String orderNumber;
}
