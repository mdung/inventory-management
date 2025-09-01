package com.inventory.inventory.application.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for cycle count schedule response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CycleCountScheduleResponse {
    
    private UUID id;
    private UUID tenantId;
    private UUID warehouseId;
    private String warehouseName;
    private String scheduleName;
    private String frequency; // from service record
    private Integer frequencyValue;
    private Integer dayOfWeek;
    private Integer dayOfMonth;
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime nextRunDate;
    private LocalDateTime lastRunDate;
    
    private String status;
    private String assignedTo;
    private Integer estimatedItems;
    private String notes;
    private Boolean isActive;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}

