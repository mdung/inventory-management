package com.inventory.reporting.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for inventory trends response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTrendsResponse {
    
    private List<TrendDataPoint> inventoryValueTrend;
    private List<TrendDataPoint> stockLevelTrend;
    private List<TrendDataPoint> movementTrend;
    private List<TrendDataPoint> lowStockTrend;
    
    private Map<String, BigDecimal> categoryBreakdown;
    private Map<String, BigDecimal> warehouseBreakdown;
    
    private TrendSummary summary;
    private LocalDateTime generatedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendDataPoint {
        private LocalDateTime timestamp;
        private BigDecimal value;
        private String label; // For display purposes
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendSummary {
        private BigDecimal totalInventoryValue;
        private BigDecimal averageInventoryValue;
        private BigDecimal peakInventoryValue;
        private BigDecimal lowestInventoryValue;
        
        private Long totalMovements;
        private Long totalLowStockEvents;
        
        private BigDecimal inventoryTurnoverRate;
        private BigDecimal stockVelocity;
        
        private String trendDirection; // INCREASING, DECREASING, STABLE
        private BigDecimal trendPercentage;
    }
}
