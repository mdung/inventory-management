package com.inventory.inventory.application.dto;

import com.inventory.inventory.domain.enums.ReservationType;
import com.inventory.inventory.domain.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockReservationResponse {

    private UUID id;
    private UUID productId;
    private UUID warehouseId;
    private UUID locationId;
    private BigDecimal quantity;
    private ReservationType reservationType;
    private UUID referenceId;
    private String referenceType;
    private LocalDateTime expiryDate;
    private ReservationStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
