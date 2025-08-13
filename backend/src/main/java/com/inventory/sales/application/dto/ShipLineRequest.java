package com.inventory.sales.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShipLineRequest {

    @NotNull(message = "Line ID is required")
    private UUID lineId;

    @NotNull(message = "Location ID is required")
    private UUID locationId;

    @NotNull(message = "Quantity shipped is required")
    @Positive(message = "Quantity shipped must be positive")
    private BigDecimal quantityShipped;

    private String notes;
}
