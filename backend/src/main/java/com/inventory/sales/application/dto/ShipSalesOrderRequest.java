package com.inventory.sales.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipSalesOrderRequest {

    @NotEmpty(message = "At least one line must be shipped")
    @Valid
    private List<ShipLineRequest> lines;
}
