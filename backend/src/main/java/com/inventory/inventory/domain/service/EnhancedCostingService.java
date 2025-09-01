package com.inventory.inventory.domain.service;

import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.enums.CostingMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enhanced service for advanced inventory costing calculations and analysis.
 * Provides sophisticated costing algorithms, cost variance analysis, and cost optimization.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EnhancedCostingService {

    private final Map<String, CostAnalysis> costAnalysisCache = new ConcurrentHashMap<>();
    private final Random random = new Random(); // For simulation purposes

    /**
     * Cost analysis data structure for caching and analysis
     */
    public static class CostAnalysis {
        private String stockItemId;
        private BigDecimal currentCost;
        private BigDecimal historicalCost;
        private BigDecimal variance;
        private BigDecimal variancePercentage;
        private CostingMethod costingMethod;
        private LocalDateTime lastCalculated;
        private List<CostLayer> costLayers;
        private Map<String, Object> metrics;

        public CostAnalysis() {}

        public CostAnalysis(String stockItemId, BigDecimal currentCost, CostingMethod costingMethod) {
            this.stockItemId = stockItemId;
            this.currentCost = currentCost;
            this.costingMethod = costingMethod;
            this.lastCalculated = LocalDateTime.now();
            this.costLayers = new ArrayList<>();
            this.metrics = new HashMap<>();
        }

        // Getters and setters
        public String getStockItemId() { return stockItemId; }
        public void setStockItemId(String stockItemId) { this.stockItemId = stockItemId; }
        public BigDecimal getCurrentCost() { return currentCost; }
        public void setCurrentCost(BigDecimal currentCost) { this.currentCost = currentCost; }
        public BigDecimal getHistoricalCost() { return historicalCost; }
        public void setHistoricalCost(BigDecimal historicalCost) { this.historicalCost = historicalCost; }
        public BigDecimal getVariance() { return variance; }
        public void setVariance(BigDecimal variance) { this.variance = variance; }
        public BigDecimal getVariancePercentage() { return variancePercentage; }
        public void setVariancePercentage(BigDecimal variancePercentage) { this.variancePercentage = variancePercentage; }
        public CostingMethod getCostingMethod() { return costingMethod; }
        public void setCostingMethod(CostingMethod costingMethod) { this.costingMethod = costingMethod; }
        public LocalDateTime getLastCalculated() { return lastCalculated; }
        public void setLastCalculated(LocalDateTime lastCalculated) { this.lastCalculated = lastCalculated; }
        public List<CostLayer> getCostLayers() { return costLayers; }
        public void setCostLayers(List<CostLayer> costLayers) { this.costLayers = costLayers; }
        public Map<String, Object> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
    }

    /**
     * Cost layer representing individual cost components
     */
    public static class CostLayer {
        private String id;
        private BigDecimal quantity;
        private BigDecimal unitCost;
        private LocalDateTime acquiredDate;
        private String source;
        private String lotNumber;
        private String serialNumber;

        public CostLayer() {}

        public CostLayer(String id, BigDecimal quantity, BigDecimal unitCost, LocalDateTime acquiredDate, String source) {
            this.id = id;
            this.quantity = quantity;
            this.unitCost = unitCost;
            this.acquiredDate = acquiredDate;
            this.source = source;
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public BigDecimal getQuantity() { return quantity; }
        public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
        public BigDecimal getUnitCost() { return unitCost; }
        public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
        public LocalDateTime getAcquiredDate() { return acquiredDate; }
        public void setAcquiredDate(LocalDateTime acquiredDate) { this.acquiredDate = acquiredDate; }
        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }
        public String getLotNumber() { return lotNumber; }
        public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }
        public String getSerialNumber() { return serialNumber; }
        public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    }

    /**
     * Calculate advanced FIFO cost with detailed cost layer tracking
     */
    public BigDecimal calculateAdvancedFIFOCost(StockItem stockItem, BigDecimal requestedQuantity) {
        if (stockItem.getQuantity() == null || stockItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Generate simulated cost layers for demonstration
        List<CostLayer> costLayers = generateCostLayers(stockItem);
        
        BigDecimal remainingQuantity = requestedQuantity;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<CostLayer> consumedLayers = new ArrayList<>();

        for (CostLayer layer : costLayers) {
            if (remainingQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal quantityToConsume = remainingQuantity.min(layer.getQuantity());
            BigDecimal layerCost = quantityToConsume.multiply(layer.getUnitCost());
            
            totalCost = totalCost.add(layerCost);
            remainingQuantity = remainingQuantity.subtract(quantityToConsume);
            
            // Create consumed layer record
            CostLayer consumedLayer = new CostLayer();
            consumedLayer.setId(layer.getId());
            consumedLayer.setQuantity(quantityToConsume);
            consumedLayer.setUnitCost(layer.getUnitCost());
            consumedLayer.setAcquiredDate(layer.getAcquiredDate());
            consumedLayer.setSource(layer.getSource());
            consumedLayer.setLotNumber(layer.getLotNumber());
            consumedLayer.setSerialNumber(layer.getSerialNumber());
            consumedLayers.add(consumedLayer);
        }

        // Cache the analysis
        String cacheKey = stockItem.getId().toString() + "_FIFO";
        CostAnalysis analysis = new CostAnalysis(stockItem.getId().toString(), totalCost.divide(requestedQuantity, 4, RoundingMode.HALF_UP), CostingMethod.FIFO);
        analysis.setCostLayers(consumedLayers);
        analysis.setMetrics(Map.of(
            "totalCost", totalCost,
            "requestedQuantity", requestedQuantity,
            "consumedLayers", consumedLayers.size(),
            "calculationMethod", "Advanced FIFO"
        ));
        
        costAnalysisCache.put(cacheKey, analysis);

        return totalCost.divide(requestedQuantity, 4, RoundingMode.HALF_UP);
    }

    /**
     * Calculate advanced LIFO cost with cost layer management
     */
    public BigDecimal calculateAdvancedLIFOCost(StockItem stockItem, BigDecimal requestedQuantity) {
        if (stockItem.getQuantity() == null || stockItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Generate simulated cost layers for demonstration
        List<CostLayer> costLayers = generateCostLayers(stockItem);
        
        // Sort by acquisition date (newest first for LIFO)
        costLayers.sort((a, b) -> b.getAcquiredDate().compareTo(a.getAcquiredDate()));
        
        BigDecimal remainingQuantity = requestedQuantity;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<CostLayer> consumedLayers = new ArrayList<>();

        for (CostLayer layer : costLayers) {
            if (remainingQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal quantityToConsume = remainingQuantity.min(layer.getQuantity());
            BigDecimal layerCost = quantityToConsume.multiply(layer.getUnitCost());
            
            totalCost = totalCost.add(layerCost);
            remainingQuantity = remainingQuantity.subtract(quantityToConsume);
            
            // Create consumed layer record
            CostLayer consumedLayer = new CostLayer();
            consumedLayer.setId(layer.getId());
            consumedLayer.setQuantity(quantityToConsume);
            consumedLayer.setUnitCost(layer.getUnitCost());
            consumedLayer.setAcquiredDate(layer.getAcquiredDate());
            consumedLayer.setSource(layer.getSource());
            consumedLayer.setLotNumber(layer.getLotNumber());
            consumedLayer.setSerialNumber(layer.getSerialNumber());
            consumedLayers.add(consumedLayer);
        }

        // Cache the analysis
        String cacheKey = stockItem.getId().toString() + "_LIFO";
        CostAnalysis analysis = new CostAnalysis(stockItem.getId().toString(), totalCost.divide(requestedQuantity, 4, RoundingMode.HALF_UP), CostingMethod.LIFO);
        analysis.setCostLayers(consumedLayers);
        analysis.setMetrics(Map.of(
            "totalCost", totalCost,
            "requestedQuantity", requestedQuantity,
            "consumedLayers", consumedLayers.size(),
            "calculationMethod", "Advanced LIFO"
        ));
        
        costAnalysisCache.put(cacheKey, analysis);

        return totalCost.divide(requestedQuantity, 4, RoundingMode.HALF_UP);
    }

    /**
     * Calculate weighted average cost with exponential smoothing
     */
    public BigDecimal calculateWeightedAverageWithSmoothing(StockItem stockItem, double smoothingFactor) {
        if (stockItem.getQuantity() == null || stockItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Generate historical cost data for smoothing
        List<BigDecimal> historicalCosts = generateHistoricalCosts(stockItem);
        
        if (historicalCosts.isEmpty()) {
            return stockItem.getUnitCost() != null ? stockItem.getUnitCost() : BigDecimal.ZERO;
        }

        // Apply exponential smoothing
        BigDecimal smoothedCost = historicalCosts.get(0);
        for (int i = 1; i < historicalCosts.size(); i++) {
            smoothedCost = smoothedCost.multiply(BigDecimal.valueOf(1 - smoothingFactor))
                    .add(historicalCosts.get(i).multiply(BigDecimal.valueOf(smoothingFactor)));
        }

        // Cache the analysis
        String cacheKey = stockItem.getId().toString() + "_SMOOTHED";
        CostAnalysis analysis = new CostAnalysis(stockItem.getId().toString(), smoothedCost, CostingMethod.MOVING_AVERAGE);
        analysis.setMetrics(Map.of(
            "smoothingFactor", smoothingFactor,
            "historicalCosts", historicalCosts.size(),
            "calculationMethod", "Weighted Average with Exponential Smoothing"
        ));
        
        costAnalysisCache.put(cacheKey, analysis);

        return smoothedCost.setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Calculate cost variance analysis
     */
    public Map<String, Object> calculateCostVariance(StockItem stockItem) {
        if (stockItem.getUnitCost() == null || stockItem.getProduct() == null || stockItem.getProduct().getStandardCost() == null) {
            return Map.of("error", "Insufficient cost data for variance calculation");
        }

        BigDecimal actualCost = stockItem.getUnitCost();
        BigDecimal standardCost = stockItem.getProduct().getStandardCost();
        BigDecimal variance = actualCost.subtract(standardCost);
        BigDecimal variancePercentage = standardCost.compareTo(BigDecimal.ZERO) > 0 ? 
            variance.divide(standardCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO;

        String varianceType = variance.compareTo(BigDecimal.ZERO) > 0 ? "UNFAVORABLE" : "FAVORABLE";
        
        Map<String, Object> varianceAnalysis = Map.of(
            "actualCost", actualCost,
            "standardCost", standardCost,
            "variance", variance,
            "variancePercentage", variancePercentage,
            "varianceType", varianceType,
            "analysisDate", LocalDateTime.now(),
            "stockItemId", stockItem.getId(),
            "productSku", stockItem.getProduct().getSku()
        );

        // Cache the variance analysis
        String cacheKey = stockItem.getId().toString() + "_VARIANCE";
        CostAnalysis analysis = new CostAnalysis(stockItem.getId().toString(), actualCost, CostingMethod.STANDARD);
        analysis.setVariance(variance);
        analysis.setVariancePercentage(variancePercentage);
        analysis.setMetrics(varianceAnalysis);
        costAnalysisCache.put(cacheKey, analysis);

        return varianceAnalysis;
    }

    /**
     * Calculate cost optimization recommendations
     */
    public Map<String, Object> generateCostOptimizationRecommendations(StockItem stockItem) {
        List<String> recommendations = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();

        // Analyze current cost structure
        if (stockItem.getUnitCost() != null && stockItem.getProduct() != null && stockItem.getProduct().getStandardCost() != null) {
            BigDecimal costRatio = stockItem.getUnitCost().divide(stockItem.getProduct().getStandardCost(), 4, RoundingMode.HALF_UP);
            
            if (costRatio.compareTo(BigDecimal.valueOf(1.2)) > 0) {
                recommendations.add("Current cost is significantly higher than standard cost. Review supplier pricing and negotiate better rates.");
                recommendations.add("Consider alternative suppliers or bulk purchasing to reduce unit costs.");
            } else if (costRatio.compareTo(BigDecimal.valueOf(0.8)) < 0) {
                recommendations.add("Current cost is below standard cost. Verify cost accuracy and update standard costs if necessary.");
            }

            metrics.put("costRatio", costRatio);
            metrics.put("costDifference", stockItem.getUnitCost().subtract(stockItem.getProduct().getStandardCost()));
        }

        // Inventory turnover analysis
        if (stockItem.getQuantity() != null && stockItem.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
            // Simulate turnover rate
            double turnoverRate = 0.5 + random.nextDouble() * 2.0; // 0.5 to 2.5
            metrics.put("estimatedTurnoverRate", turnoverRate);
            
            if (turnoverRate < 1.0) {
                recommendations.add("Low inventory turnover detected. Consider reducing order quantities and implementing just-in-time inventory.");
            } else if (turnoverRate > 2.0) {
                recommendations.add("High inventory turnover detected. Consider increasing safety stock to prevent stockouts.");
            }
        }

        // Cost trend analysis
        List<BigDecimal> costTrend = generateCostTrend(stockItem);
        if (costTrend.size() >= 3) {
            BigDecimal trendSlope = calculateTrendSlope(costTrend);
            metrics.put("costTrendSlope", trendSlope);
            
            if (trendSlope.compareTo(BigDecimal.valueOf(0.05)) > 0) {
                recommendations.add("Costs are trending upward. Investigate supplier price increases and market conditions.");
            } else if (trendSlope.compareTo(BigDecimal.valueOf(-0.05)) < 0) {
                recommendations.add("Costs are trending downward. This is favorable for profitability.");
            }
        }

        return Map.of(
            "recommendations", recommendations,
            "metrics", metrics,
            "analysisDate", LocalDateTime.now(),
            "stockItemId", stockItem.getId()
        );
    }

    /**
     * Get cost analysis for a stock item
     */
    public CostAnalysis getCostAnalysis(String stockItemId, String analysisType) {
        String cacheKey = stockItemId + "_" + analysisType;
        return costAnalysisCache.get(cacheKey);
    }

    /**
     * Clear cost analysis cache for a stock item
     */
    public void clearCostAnalysisCache(String stockItemId) {
        costAnalysisCache.entrySet().removeIf(entry -> entry.getKey().startsWith(stockItemId + "_"));
        log.info("Cleared cost analysis cache for stock item: {}", stockItemId);
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        return Map.of(
            "totalCacheEntries", costAnalysisCache.size(),
            "cacheSize", costAnalysisCache.values().stream()
                    .mapToInt(obj -> obj.toString().length())
                    .sum(),
            "lastCleared", LocalDateTime.now()
        );
    }

    // Private helper methods

    private List<CostLayer> generateCostLayers(StockItem stockItem) {
        List<CostLayer> layers = new ArrayList<>();
        
        // Simulate cost layers for demonstration
        for (int i = 0; i < 3; i++) {
            CostLayer layer = new CostLayer();
            layer.setId(UUID.randomUUID().toString());
            layer.setQuantity(BigDecimal.valueOf(10 + random.nextInt(20)));
            layer.setUnitCost(BigDecimal.valueOf(50 + random.nextInt(50)).setScale(2, RoundingMode.HALF_UP));
            layer.setAcquiredDate(LocalDateTime.now().minusDays(30 + i * 15));
            layer.setSource("Purchase Order");
            layer.setLotNumber("LOT-" + (1000 + i));
            layers.add(layer);
        }
        
        return layers;
    }

    private List<BigDecimal> generateHistoricalCosts(StockItem stockItem) {
        List<BigDecimal> costs = new ArrayList<>();
        
        // Simulate historical cost data
        for (int i = 0; i < 12; i++) {
            BigDecimal baseCost = stockItem.getUnitCost() != null ? stockItem.getUnitCost() : BigDecimal.valueOf(100);
            BigDecimal variation = BigDecimal.valueOf(-0.1 + random.nextDouble() * 0.2); // ±10% variation
            BigDecimal historicalCost = baseCost.multiply(BigDecimal.ONE.add(variation)).setScale(2, RoundingMode.HALF_UP);
            costs.add(historicalCost);
        }
        
        return costs;
    }

    private List<BigDecimal> generateCostTrend(StockItem stockItem) {
        List<BigDecimal> trend = new ArrayList<>();
        
        // Simulate cost trend data
        for (int i = 0; i < 6; i++) {
            BigDecimal baseCost = stockItem.getUnitCost() != null ? stockItem.getUnitCost() : BigDecimal.valueOf(100);
            BigDecimal trendFactor = BigDecimal.valueOf(1.0 + (i * 0.02)); // 2% increase per period
            BigDecimal trendCost = baseCost.multiply(trendFactor).setScale(2, RoundingMode.HALF_UP);
            trend.add(trendCost);
        }
        
        return trend;
    }

    private BigDecimal calculateTrendSlope(List<BigDecimal> values) {
        if (values.size() < 2) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal firstValue = values.get(0);
        BigDecimal lastValue = values.get(values.size() - 1);
        BigDecimal periods = BigDecimal.valueOf(values.size() - 1);
        
        return lastValue.subtract(firstValue).divide(periods, 4, RoundingMode.HALF_UP);
    }
}
