package com.inventory.inventory.application.dto;

import com.inventory.inventory.domain.entity.StocktakeSession;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for stocktake session response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StocktakeSessionResponse {
    
    private UUID id;
    private UUID tenantId;
    private UUID warehouseId;
    private String warehouseName;
    private String sessionName;
    private StocktakeSession.SessionType sessionType;
    private StocktakeSession.Status status;
    private String assignedTo;
    
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private Integer estimatedItems;
    private Integer countedItems;
    private Integer variancesFound;
    
    private String notes;
    private Boolean isActive;
    private String createdBy;
    private String updatedBy;
}








































