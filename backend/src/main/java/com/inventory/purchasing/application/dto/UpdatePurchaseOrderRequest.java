package com.inventory.purchasing.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePurchaseOrderRequest {

    private LocalDate expectedDeliveryDate;
    private String notes;
    @Valid
    private List<CreatePurchaseOrderLineRequest> lines;
}
