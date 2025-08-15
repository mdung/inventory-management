package com.inventory.reporting.application.dto;

import com.inventory.masterdata.domain.entity.Product;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class PurchasingPerformanceReport {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalPurchaseValue;
    private Long totalOrders;
    private Long receivedOrders;
    private BigDecimal averageOrderValue;
    private List<Product> topProducts;
    private Map<LocalDate, BigDecimal> dailyPurchases;
    private LocalDateTime generatedAt;
}
