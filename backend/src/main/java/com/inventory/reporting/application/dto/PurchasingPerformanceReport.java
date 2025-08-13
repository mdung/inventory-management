package com.inventory.reporting.application.dto;

import com.inventory.masterdata.domain.entity.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for purchasing performance report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchasingPerformanceReport {
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalPurchaseValue;
    private long totalOrders;
    private long receivedOrders;
    private BigDecimal averageOrderValue;
    private List<Product> topProducts;
    private Map<LocalDate, BigDecimal> dailyPurchases;
    private LocalDateTime generatedAt;
}
