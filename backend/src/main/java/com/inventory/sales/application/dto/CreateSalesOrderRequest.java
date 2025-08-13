package com.inventory.sales.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSalesOrderRequest {

    @NotBlank(message = "Order number is required")
    private String orderNumber;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Warehouse ID is required")
    private UUID warehouseId;

    private LocalDate orderDate;

    private LocalDate expectedShipDate;

    private String notes;

    @NotEmpty(message = "At least one line item is required")
    @Valid
    private List<CreateSalesOrderLineRequest> lines;
}
