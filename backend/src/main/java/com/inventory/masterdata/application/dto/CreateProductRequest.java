package com.inventory.masterdata.application.dto;

import com.inventory.masterdata.domain.entity.Product.CostingMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    private UUID brandId;

    private UUID categoryId;

    @NotBlank(message = "Unit of measure is required")
    private String unitOfMeasure;

    @NotNull(message = "Costing method is required")
    private CostingMethod costingMethod;

    @PositiveOrZero(message = "Standard cost cannot be negative")
    private BigDecimal standardCost;

    @PositiveOrZero(message = "List price cannot be negative")
    private BigDecimal listPrice;

    @PositiveOrZero(message = "Minimum order quantity cannot be negative")
    private BigDecimal minOrderQuantity;

    @PositiveOrZero(message = "Maximum order quantity cannot be negative")
    private BigDecimal maxOrderQuantity;

    @PositiveOrZero(message = "Reorder point cannot be negative")
    private BigDecimal reorderPoint;

    @PositiveOrZero(message = "Economic order quantity cannot be negative")
    private BigDecimal economicOrderQuantity;

    @PositiveOrZero(message = "Lead time days cannot be negative")
    private Integer leadTimeDays;

    private Boolean isSerialized = false;

    private Boolean isLotTracked = false;

    private Boolean isExpiryTracked = false;

    @PositiveOrZero(message = "Shelf life days cannot be negative")
    private Integer shelfLifeDays;

    private BigDecimal weight;

    private String dimensions;

    private String status = "ACTIVE";
}
