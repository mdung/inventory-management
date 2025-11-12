package com.inventory.inventory.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import com.inventory.inventory.domain.entity.StocktakeSession;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for initiating stocktake requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitiateStocktakeRequest {
    
    @NotBlank
    private String sessionName;
    
    @NotNull
    private UUID warehouseId;
    
    private UUID locationId;
    
    @NotNull
    private StocktakeSession.SessionType sessionType;
    
    private String assignedTo;
    
    private LocalDateTime plannedStartDate;
    
    private LocalDateTime plannedEndDate;
    
    private List<UUID> productIds;
    
    private List<String> productCategories;
    
    private String notes;
    
    private Boolean includeAllProducts = true;
    
    private Boolean includeZeroStock = false;
}








































