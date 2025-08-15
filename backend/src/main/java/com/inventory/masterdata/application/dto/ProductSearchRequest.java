package com.inventory.masterdata.application.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class ProductSearchRequest {
    private String sku;
    private String name;
    private UUID categoryId;
    private UUID brandId;
    private String status;
}
