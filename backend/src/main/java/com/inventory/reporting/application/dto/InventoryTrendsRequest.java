package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * DTO for inventory trends request.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTrendsRequest {
    
    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;
    
    @NotNull(message = "End date is required")
    private LocalDateTime endDate;
    
    private String period; // DAILY, WEEKLY, MONTHLY
    private String warehouseId; // Optional: filter by specific warehouse
    private String categoryId; // Optional: filter by specific category
}
