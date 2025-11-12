package com.inventory.inventory.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * DTO for cycle count search requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CycleCountSearchRequest {
    
    @NotNull
    private UUID tenantId;
    
    private UUID warehouseId;
    private UUID locationId;
    private String sessionType;
    private String status;
    private String assignedTo;
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    
    private List<UUID> productIds;
    private List<String> productCategories;
    
    private Boolean includeCompleted = false;
    private Boolean includeCancelled = false;
    
    private Integer page = 0;
    private Integer size = 20;
    private String sortBy = "createdAt";
    private String sortDirection = "DESC";
}








































