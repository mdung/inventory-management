package com.inventory.masterdata.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchRequest {

    private String sku;
    private String name;
    private UUID categoryId;
    private UUID brandId;
    private String status;
    private Boolean isSerialized;
    private Boolean isLotTracked;
    private Boolean isExpiryTracked;
}
