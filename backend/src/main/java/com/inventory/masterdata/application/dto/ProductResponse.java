package com.inventory.masterdata.application.dto;

import com.inventory.inventory.domain.enums.CostingMethod;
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
public class ProductResponse {

    private UUID id;
    private String sku;
    private String name;
    private String description;
    private UUID brandId;
    private String brandName;
    private UUID categoryId;
    private String categoryName;
    private String unitOfMeasure;
    private CostingMethod costingMethod;
    private BigDecimal standardCost;
    private BigDecimal listPrice;
    private BigDecimal minOrderQuantity;
    private BigDecimal maxOrderQuantity;
    private BigDecimal reorderPoint;
    private BigDecimal economicOrderQuantity;
    private Integer leadTimeDays;
    private Boolean isSerialized;
    private Boolean isLotTracked;
    private Boolean isExpiryTracked;
    private Integer shelfLifeDays;
    private BigDecimal weight;
    private String dimensions;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
