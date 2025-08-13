package com.inventory.inventory.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CycleCountSessionResponse {

    private UUID id;
    private UUID warehouseId;
    private UUID locationId;
    private String countType;
    private String reason;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime completedDate;
    private Integer totalItems;
    private Integer countedItems;
    private LocalDateTime createdAt;
}
