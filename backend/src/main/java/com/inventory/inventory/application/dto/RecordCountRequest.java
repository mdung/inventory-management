package com.inventory.inventory.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordCountRequest {

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotNull(message = "Counted quantity is required")
    @PositiveOrZero(message = "Counted quantity cannot be negative")
    private BigDecimal countedQuantity;

    private String notes;
}
