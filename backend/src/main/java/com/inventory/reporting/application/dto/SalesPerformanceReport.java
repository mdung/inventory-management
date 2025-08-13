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
 * DTO for sales performance report.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesPerformanceReport {
    
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalSalesValue;
    private long totalOrders;
    private long completedOrders;
    private BigDecimal averageOrderValue;
    private List<Product> topProducts;
    private Map<LocalDate, BigDecimal> dailySales;
    private LocalDateTime generatedAt;
}
