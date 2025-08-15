package com.inventory.masterdata.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class LocationResponse {
    private UUID id;
    private UUID warehouseId;
    private String warehouseName;
    private String code;
    private String name;
    private String description;
    private String locationType;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
