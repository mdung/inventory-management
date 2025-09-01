package com.inventory.inventory.domain.service;

import com.inventory.inventory.domain.entity.StockItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Advanced service for inventory optimization using sophisticated algorithms.
 * Provides safety stock optimization, reorder point calculations, and inventory policy recommendations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdvancedInventoryOptimizationService {

    private final Map<String, OptimizationResult> optimizationCache = new ConcurrentHashMap<>();
    private final Random random = new Random(); // For simulation purposes

    /**
     * Optimization result containing recommendations and calculations
     */
    public static class OptimizationResult {
        private String stockItemId;
        private String productSku;
        private BigDecimal currentStock;
        private BigDecimal optimalSafetyStock;
        private BigDecimal reorderPoint;
        private BigDecimal economicOrderQuantity;
        private BigDecimal maxStockLevel;
        private String optimizationStrategy;
        private List<String> recommendations;
        private Map<String, Object> metrics;
        private LocalDateTime calculatedAt;

        public OptimizationResult() {}

        public OptimizationResult(String stockItemId, String productSku) {
            this.stockItemId = stockItemId;
            this.productSku = productSku;
            this.calculatedAt = LocalDateTime.now();
            this.recommendations = new ArrayList<>();
            this.metrics = new HashMap<>();
        }

        // Getters and setters
        public String getStockItemId() { return stockItemId; }
        public void setStockItemId(String stockItemId) { this.stockItemId = stockItemId; }
        public String getProductSku() { return productSku; }
        public void setProductSku(String productSku) { this.productSku = productSku; }
        public BigDecimal getCurrentStock() { return currentStock; }
        public void setCurrentStock(BigDecimal currentStock) { this.currentStock = currentStock; }
        public BigDecimal getOptimalSafetyStock() { return optimalSafetyStock; }
        public void setOptimalSafetyStock(BigDecimal optimalSafetyStock) { this.optimalSafetyStock = optimalSafetyStock; }
        public BigDecimal getReorderPoint() { return reorderPoint; }
        public void setReorderPoint(BigDecimal reorderPoint) { this.reorderPoint = reorderPoint; }
        public BigDecimal getEconomicOrderQuantity() { return economicOrderQuantity; }
        public void setEconomicOrderQuantity(BigDecimal economicOrderQuantity) { this.economicOrderQuantity = economicOrderQuantity; }
        public BigDecimal getMaxStockLevel() { return maxStockLevel; }
        public void setMaxStockLevel(BigDecimal maxStockLevel) { this.maxStockLevel = maxStockLevel; }
        public String getOptimizationStrategy() { return optimizationStrategy; }
        public void setOptimizationStrategy(String optimizationStrategy) { this.optimizationStrategy = optimizationStrategy; }
        public List<String> getRecommendations() { return recommendations; }
        public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
        public Map<String, Object> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
        public LocalDateTime getCalculatedAt() { return calculatedAt; }
        public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
    }

    /**
     * Calculate optimal safety stock using advanced statistical methods
     */
    public OptimizationResult calculateOptimalSafetyStock(StockItem stockItem, double serviceLevel, int leadTimeDays) {
        String cacheKey = stockItem.getId().toString() + "_SAFETY_STOCK";
        
        if (optimizationCache.containsKey(cacheKey)) {
            return optimizationCache.get(cacheKey);
        }

        OptimizationResult result = new OptimizationResult(stockItem.getId().toString(), 
                stockItem.getProduct() != null ? stockItem.getProduct().getSku() : "UNKNOWN");

        // Generate historical demand data for simulation
        List<BigDecimal> historicalDemand = generateHistoricalDemand(24); // 24 periods
        
        // Calculate demand statistics
        BigDecimal meanDemand = calculateMean(historicalDemand);
        BigDecimal stdDevDemand = calculateStandardDeviation(historicalDemand, meanDemand);
        
        // Z-score for desired service level
        double zScore = getZScore(serviceLevel);
        
        // Safety Stock = Z-score * Standard Deviation of Demand * √Lead Time
        BigDecimal leadTimeFactor = BigDecimal.valueOf(Math.sqrt(leadTimeDays));
        BigDecimal safetyStock = BigDecimal.valueOf(zScore)
                .multiply(stdDevDemand)
                .multiply(leadTimeFactor)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Reorder Point = (Average Daily Demand * Lead Time) + Safety Stock
        BigDecimal dailyDemand = meanDemand.divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP); // Assume 30 days per period
        BigDecimal reorderPoint = dailyDemand
                .multiply(BigDecimal.valueOf(leadTimeDays))
                .add(safetyStock)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Economic Order Quantity (EOQ)
        BigDecimal annualDemand = dailyDemand.multiply(BigDecimal.valueOf(365));
        BigDecimal orderCost = BigDecimal.valueOf(50); // Simulated order cost
        BigDecimal holdingCost = stockItem.getUnitCost() != null ? 
                stockItem.getUnitCost().multiply(BigDecimal.valueOf(0.25)) : BigDecimal.valueOf(25); // 25% holding cost
        
        BigDecimal eoq = calculateEOQ(annualDemand, orderCost, holdingCost);
        
        // Max Stock Level = Reorder Point + EOQ
        BigDecimal maxStockLevel = reorderPoint.add(eoq);
        
        // Set results
        result.setCurrentStock(stockItem.getQuantity());
        result.setOptimalSafetyStock(safetyStock);
        result.setReorderPoint(reorderPoint);
        result.setEconomicOrderQuantity(eoq);
        result.setMaxStockLevel(maxStockLevel);
        result.setOptimizationStrategy("Statistical Safety Stock");
        
        // Generate recommendations
        List<String> recommendations = new ArrayList<>();
        if (stockItem.getQuantity().compareTo(safetyStock) < 0) {
            recommendations.add("Current stock is below safety stock level. Consider immediate replenishment.");
        }
        if (stockItem.getQuantity().compareTo(reorderPoint) < 0) {
            recommendations.add("Stock level has reached reorder point. Place order for " + eoq + " units.");
        }
        if (stockItem.getQuantity().compareTo(maxStockLevel) > 0) {
            recommendations.add("Stock level exceeds maximum recommended level. Consider reducing future orders.");
        }
        
        recommendations.add("Maintain safety stock of " + safetyStock + " units for " + (serviceLevel * 100) + "% service level.");
        recommendations.add("Reorder when stock reaches " + reorderPoint + " units.");
        recommendations.add("Optimal order quantity is " + eoq + " units.");
        
        result.setRecommendations(recommendations);
        
        // Set metrics
        result.setMetrics(Map.of(
            "meanDemand", meanDemand,
            "standardDeviation", stdDevDemand,
            "zScore", zScore,
            "serviceLevel", serviceLevel,
            "leadTimeDays", leadTimeDays,
            "leadTimeFactor", leadTimeFactor,
            "annualDemand", annualDemand,
            "orderCost", orderCost,
            "holdingCost", holdingCost
        ));
        
        optimizationCache.put(cacheKey, result);
        return result;
    }

    /**
     * Calculate inventory optimization using ABC analysis
     */
    public Map<String, Object> performABCAnalysis(List<StockItem> stockItems) {
        if (stockItems == null || stockItems.isEmpty()) {
            return Map.of("error", "No stock items provided for ABC analysis");
        }

        // Calculate total inventory value
        BigDecimal totalValue = stockItems.stream()
                .map(item -> item.getTotalValue() != null ? item.getTotalValue() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Sort items by value (descending)
        List<StockItem> sortedItems = new ArrayList<>(stockItems);
        sortedItems.sort((a, b) -> {
            BigDecimal valueA = a.getTotalValue() != null ? a.getTotalValue() : BigDecimal.ZERO;
            BigDecimal valueB = b.getTotalValue() != null ? b.getTotalValue() : BigDecimal.ZERO;
            return valueB.compareTo(valueA);
        });

        // Perform ABC classification
        List<Map<String, Object>> aItems = new ArrayList<>();
        List<Map<String, Object>> bItems = new ArrayList<>();
        List<Map<String, Object>> cItems = new ArrayList<>();

        BigDecimal cumulativeValue = BigDecimal.ZERO;
        int totalItems = sortedItems.size();

        for (int i = 0; i < sortedItems.size(); i++) {
            StockItem item = sortedItems.get(i);
            BigDecimal itemValue = item.getTotalValue() != null ? item.getTotalValue() : BigDecimal.ZERO;
            cumulativeValue = cumulativeValue.add(itemValue);
            
            BigDecimal cumulativePercentage = cumulativeValue.divide(totalValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            Map<String, Object> itemData = Map.of(
                "stockItemId", item.getId().toString(),
                "productSku", item.getProduct() != null ? item.getProduct().getSku() : "UNKNOWN",
                "quantity", item.getQuantity(),
                "unitCost", item.getUnitCost(),
                "totalValue", itemValue,
                "cumulativePercentage", cumulativePercentage
            );

            if (cumulativePercentage.compareTo(BigDecimal.valueOf(80)) <= 0) {
                aItems.add(itemData);
            } else if (cumulativePercentage.compareTo(BigDecimal.valueOf(95)) <= 0) {
                bItems.add(itemData);
            } else {
                cItems.add(itemData);
            }
        }

        // Generate recommendations for each category
        List<String> recommendations = new ArrayList<>();
        recommendations.add("A Items (" + aItems.size() + "): High-value items requiring tight control. Implement daily monitoring and frequent reviews.");
        recommendations.add("B Items (" + bItems.size() + "): Medium-value items. Implement weekly monitoring and periodic reviews.");
        recommendations.add("C Items (" + cItems.size() + "): Low-value items. Implement monthly monitoring and simplified control procedures.");

        return Map.of(
            "totalItems", totalItems,
            "totalValue", totalValue,
            "aItems", aItems,
            "bItems", bItems,
            "cItems", cItems,
            "recommendations", recommendations,
            "analysisDate", LocalDateTime.now()
        );
    }

    /**
     * Calculate inventory turnover optimization
     */
    public Map<String, Object> optimizeInventoryTurnover(List<StockItem> stockItems) {
        if (stockItems == null || stockItems.isEmpty()) {
            return Map.of("error", "No stock items provided for turnover analysis");
        }

        List<Map<String, Object>> turnoverAnalysis = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        for (StockItem item : stockItems) {
            // Simulate annual demand and calculate turnover
            BigDecimal annualDemand = simulateAnnualDemand(item);
            BigDecimal averageInventory = item.getQuantity();
            
            BigDecimal turnoverRate = averageInventory.compareTo(BigDecimal.ZERO) > 0 ? 
                annualDemand.divide(averageInventory, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            
            String turnoverCategory;
            if (turnoverRate.compareTo(BigDecimal.valueOf(12)) >= 0) {
                turnoverCategory = "HIGH";
            } else if (turnoverRate.compareTo(BigDecimal.valueOf(6)) >= 0) {
                turnoverCategory = "MEDIUM";
            } else {
                turnoverCategory = "LOW";
            }

            Map<String, Object> itemAnalysis = Map.of(
                "stockItemId", item.getId().toString(),
                "productSku", item.getProduct() != null ? item.getProduct().getSku() : "UNKNOWN",
                "annualDemand", annualDemand,
                "averageInventory", averageInventory,
                "turnoverRate", turnoverRate,
                "turnoverCategory", turnoverCategory
            );

            turnoverAnalysis.add(itemAnalysis);
        }

        // Generate optimization recommendations
        long highTurnoverCount = turnoverAnalysis.stream()
                .filter(item -> "HIGH".equals(item.get("turnoverCategory")))
                .count();
        long lowTurnoverCount = turnoverAnalysis.stream()
                .filter(item -> "LOW".equals(item.get("turnoverCategory")))
                .count();

        if (highTurnoverCount > turnoverAnalysis.size() * 0.3) {
            recommendations.add("High turnover items detected. Consider increasing safety stock to prevent stockouts.");
        }
        if (lowTurnoverCount > turnoverAnalysis.size() * 0.4) {
            recommendations.add("Many low turnover items detected. Review inventory levels and consider reducing order quantities.");
        }

        recommendations.add("Implement ABC analysis to prioritize inventory management efforts.");
        recommendations.add("Set up automated reorder points for high-turnover items.");
        recommendations.add("Review and adjust safety stock levels based on turnover performance.");

        return Map.of(
            "turnoverAnalysis", turnoverAnalysis,
            "recommendations", recommendations,
            "highTurnoverCount", highTurnoverCount,
            "lowTurnoverCount", lowTurnoverCount,
            "analysisDate", LocalDateTime.now()
        );
    }

    /**
     * Calculate seasonal inventory optimization
     */
    public Map<String, Object> optimizeSeasonalInventory(StockItem stockItem, int forecastPeriods) {
        String cacheKey = stockItem.getId().toString() + "_SEASONAL";
        
        if (optimizationCache.containsKey(cacheKey)) {
            OptimizationResult cached = optimizationCache.get(cacheKey);
            return Map.of(
                "stockItemId", cached.getStockItemId(),
                "productSku", cached.getProductSku(),
                "recommendations", cached.getRecommendations(),
                "metrics", cached.getMetrics(),
                "analysisDate", cached.getCalculatedAt()
            );
        }

        // Generate seasonal demand pattern
        List<BigDecimal> seasonalDemand = generateSeasonalDemand(forecastPeriods);
        
        // Calculate seasonal factors
        List<BigDecimal> seasonalFactors = calculateSeasonalFactors(seasonalDemand, 12); // 12-month seasonality
        
        // Find peak and low seasons
        BigDecimal maxFactor = seasonalFactors.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        BigDecimal minFactor = seasonalFactors.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        
        // Calculate seasonal safety stock adjustments
        BigDecimal baseSafetyStock = stockItem.getQuantity().multiply(BigDecimal.valueOf(0.2)); // 20% of current stock
        BigDecimal peakSeasonSafetyStock = baseSafetyStock.multiply(maxFactor);
        BigDecimal lowSeasonSafetyStock = baseSafetyStock.multiply(minFactor);
        
        List<String> recommendations = new ArrayList<>();
        recommendations.add("Peak season safety stock: " + peakSeasonSafetyStock.setScale(2, RoundingMode.HALF_UP) + " units");
        recommendations.add("Low season safety stock: " + lowSeasonSafetyStock.setScale(2, RoundingMode.HALF_UP) + " units");
        recommendations.add("Seasonal variation factor: " + maxFactor.divide(minFactor, 2, RoundingMode.HALF_UP));
        
        if (maxFactor.divide(minFactor, 2, RoundingMode.HALF_UP).compareTo(BigDecimal.valueOf(2)) > 0) {
            recommendations.add("High seasonal variation detected. Consider seasonal inventory planning.");
        }
        
        // Cache the result
        OptimizationResult result = new OptimizationResult(stockItem.getId().toString(), 
                stockItem.getProduct() != null ? stockItem.getProduct().getSku() : "UNKNOWN");
        result.setRecommendations(recommendations);
        result.setMetrics(Map.of(
            "seasonalDemand", seasonalDemand,
            "seasonalFactors", seasonalFactors,
            "maxFactor", maxFactor,
            "minFactor", minFactor,
            "baseSafetyStock", baseSafetyStock,
            "peakSeasonSafetyStock", peakSeasonSafetyStock,
            "lowSeasonSafetyStock", lowSeasonSafetyStock
        ));
        
        optimizationCache.put(cacheKey, result);
        
        return Map.of(
            "stockItemId", result.getStockItemId(),
            "productSku", result.getProductSku(),
            "recommendations", result.getRecommendations(),
            "metrics", result.getMetrics(),
            "analysisDate", result.getCalculatedAt()
        );
    }

    // Private helper methods

    private List<BigDecimal> generateHistoricalDemand(int periods) {
        List<BigDecimal> demand = new ArrayList<>();
        for (int i = 0; i < periods; i++) {
            demand.add(BigDecimal.valueOf(50 + random.nextDouble() * 100).setScale(2, RoundingMode.HALF_UP));
        }
        return demand;
    }

    private BigDecimal calculateMean(List<BigDecimal> values) {
        if (values.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateStandardDeviation(List<BigDecimal> values, BigDecimal mean) {
        if (values.size() < 2) return BigDecimal.ZERO;
        
        BigDecimal sumOfSquares = values.stream()
                .map(val -> val.subtract(mean).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal variance = sumOfSquares.divide(BigDecimal.valueOf(values.size()), 4, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue())).setScale(4, RoundingMode.HALF_UP);
    }

    private double getZScore(double serviceLevel) {
        // Simplified Z-score mapping for common service levels
        Map<Double, Double> zScores = Map.of(
            0.90, 1.28,
            0.95, 1.65,
            0.99, 2.33
        );
        return zScores.getOrDefault(serviceLevel, 1.65); // Default to 95%
    }

    private BigDecimal calculateEOQ(BigDecimal annualDemand, BigDecimal orderCost, BigDecimal holdingCost) {
        if (holdingCost.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.valueOf(100); // Default EOQ
        }
        
        BigDecimal numerator = annualDemand.multiply(orderCost).multiply(BigDecimal.valueOf(2));
        BigDecimal denominator = holdingCost;
        
        return BigDecimal.valueOf(Math.sqrt(numerator.divide(denominator, 8, RoundingMode.HALF_UP).doubleValue()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal simulateAnnualDemand(StockItem stockItem) {
        // Simulate annual demand based on current stock and random factor
        BigDecimal baseDemand = stockItem.getQuantity().multiply(BigDecimal.valueOf(4)); // Assume 4x current stock
        BigDecimal variation = BigDecimal.valueOf(0.5 + random.nextDouble() * 1.0); // 0.5x to 1.5x
        return baseDemand.multiply(variation).setScale(2, RoundingMode.HALF_UP);
    }

    private List<BigDecimal> generateSeasonalDemand(int periods) {
        List<BigDecimal> demand = new ArrayList<>();
        for (int i = 0; i < periods; i++) {
            // Simulate seasonal pattern with peak in middle periods
            double seasonalFactor = 1.0 + 0.5 * Math.sin(2 * Math.PI * i / periods);
            demand.add(BigDecimal.valueOf(100 * seasonalFactor).setScale(2, RoundingMode.HALF_UP));
        }
        return demand;
    }

    private List<BigDecimal> calculateSeasonalFactors(List<BigDecimal> demand, int seasonLength) {
        List<BigDecimal> factors = new ArrayList<>();
        for (int i = 0; i < seasonLength; i++) {
            BigDecimal sum = BigDecimal.ZERO;
            int count = 0;
            for (int j = i; j < demand.size(); j += seasonLength) {
                sum = sum.add(demand.get(j));
                count++;
            }
            if (count > 0) {
                factors.add(sum.divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP));
            } else {
                factors.add(BigDecimal.ONE);
            }
        }
        return factors;
    }

    /**
     * Clear optimization cache for a stock item
     */
    public void clearOptimizationCache(String stockItemId) {
        optimizationCache.entrySet().removeIf(entry -> entry.getKey().startsWith(stockItemId + "_"));
        log.info("Cleared optimization cache for stock item: {}", stockItemId);
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        return Map.of(
            "totalCacheEntries", optimizationCache.size(),
            "cacheSize", optimizationCache.values().stream()
                    .mapToInt(obj -> obj.toString().length())
                    .sum(),
            "lastCleared", LocalDateTime.now()
        );
    }
}


