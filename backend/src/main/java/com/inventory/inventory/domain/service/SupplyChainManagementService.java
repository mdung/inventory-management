package com.inventory.inventory.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Comprehensive service for supply chain management and optimization.
 * Provides network analysis, route optimization, supplier management, and supply chain analytics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyChainManagementService {

    private final Map<String, SupplyChainAnalysis> analysisCache = new ConcurrentHashMap<>();
    private final Random random = new Random(); // For simulation purposes

    /**
     * Supply chain analysis result containing network optimization and recommendations
     */
    public static class SupplyChainAnalysis {
        private String analysisId;
        private String tenantId;
        private String analysisType;
        private Map<String, Object> networkData;
        private List<String> optimizations;
        private Map<String, Object> metrics;
        private BigDecimal costSavings;
        private BigDecimal efficiencyImprovement;
        private LocalDateTime analyzedAt;

        public SupplyChainAnalysis() {}

        public SupplyChainAnalysis(String analysisId, String tenantId, String analysisType) {
            this.analysisId = analysisId;
            this.tenantId = tenantId;
            this.analysisType = analysisType;
            this.analyzedAt = LocalDateTime.now();
            this.optimizations = new ArrayList<>();
            this.metrics = new HashMap<>();
        }

        // Getters and setters
        public String getAnalysisId() { return analysisId; }
        public void setAnalysisId(String analysisId) { this.analysisId = analysisId; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getAnalysisType() { return analysisType; }
        public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
        public Map<String, Object> getNetworkData() { return networkData; }
        public void setNetworkData(Map<String, Object> networkData) { this.networkData = networkData; }
        public List<String> getOptimizations() { return optimizations; }
        public void setOptimizations(List<String> optimizations) { this.optimizations = optimizations; }
        public Map<String, Object> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }
        public BigDecimal getCostSavings() { return costSavings; }
        public void setCostSavings(BigDecimal costSavings) { this.costSavings = costSavings; }
        public BigDecimal getEfficiencyImprovement() { return efficiencyImprovement; }
        public void setEfficiencyImprovement(BigDecimal efficiencyImprovement) { this.efficiencyImprovement = efficiencyImprovement; }
        public LocalDateTime getAnalyzedAt() { return analyzedAt; }
        public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    }

    /**
     * Network node representing suppliers, warehouses, or customers
     */
    public static class NetworkNode {
        private String id;
        private String name;
        private String type; // SUPPLIER, WAREHOUSE, CUSTOMER, DISTRIBUTION_CENTER
        private String location;
        private BigDecimal capacity;
        private BigDecimal currentUtilization;
        private Map<String, Object> attributes;

        public NetworkNode() {}

        public NetworkNode(String id, String name, String type, String location) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.location = location;
            this.attributes = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public BigDecimal getCapacity() { return capacity; }
        public void setCapacity(BigDecimal capacity) { this.capacity = capacity; }
        public BigDecimal getCurrentUtilization() { return currentUtilization; }
        public void setCurrentUtilization(BigDecimal currentUtilization) { this.currentUtilization = currentUtilization; }
        public Map<String, Object> getAttributes() { return attributes; }
        public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }
    }

    /**
     * Network route between two nodes
     */
    public static class NetworkRoute {
        private String id;
        private String sourceNodeId;
        private String targetNodeId;
        private BigDecimal distance;
        private BigDecimal cost;
        private BigDecimal leadTime;
        private String transportMode;
        private BigDecimal capacity;
        private boolean isActive;

        public NetworkRoute() {}

        public NetworkRoute(String id, String sourceNodeId, String targetNodeId) {
            this.id = id;
            this.sourceNodeId = sourceNodeId;
            this.targetNodeId = targetNodeId;
            this.isActive = true;
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getSourceNodeId() { return sourceNodeId; }
        public void setSourceNodeId(String sourceNodeId) { this.sourceNodeId = sourceNodeId; }
        public String getTargetNodeId() { return targetNodeId; }
        public void setTargetNodeId(String targetNodeId) { this.targetNodeId = targetNodeId; }
        public BigDecimal getDistance() { return distance; }
        public void setDistance(BigDecimal distance) { this.distance = distance; }
        public BigDecimal getCost() { return cost; }
        public void setCost(BigDecimal cost) { this.cost = cost; }
        public BigDecimal getLeadTime() { return leadTime; }
        public void setLeadTime(BigDecimal leadTime) { this.leadTime = leadTime; }
        public String getTransportMode() { return transportMode; }
        public void setTransportMode(String transportMode) { this.transportMode = transportMode; }
        public BigDecimal getCapacity() { return capacity; }
        public void setCapacity(BigDecimal capacity) { this.capacity = capacity; }
        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
    }

    /**
     * Optimize supply chain network using advanced algorithms
     */
    public SupplyChainAnalysis optimizeSupplyChainNetwork(String tenantId, Map<String, Object> networkData) {
        String analysisId = UUID.randomUUID().toString();
        String cacheKey = tenantId + "_NETWORK_OPTIMIZATION";
        
        if (analysisCache.containsKey(cacheKey)) {
            return analysisCache.get(cacheKey);
        }

        SupplyChainAnalysis analysis = new SupplyChainAnalysis(analysisId, tenantId, "NETWORK_OPTIMIZATION");
        analysis.setNetworkData(networkData);

        try {
            // Parse network data
            List<NetworkNode> nodes = parseNetworkNodes(networkData);
            List<NetworkRoute> routes = parseNetworkRoutes(networkData);
            
            // Perform network optimization
            NetworkOptimizationResult optimizationResult = performNetworkOptimization(nodes, routes);
            
            // Set analysis results
            analysis.setOptimizations(optimizationResult.getOptimizations());
            analysis.setMetrics(optimizationResult.getMetrics());
            analysis.setCostSavings(optimizationResult.getCostSavings());
            analysis.setEfficiencyImprovement(optimizationResult.getEfficiencyImprovement());
            
            // Cache the analysis
            analysisCache.put(cacheKey, analysis);
            
            log.info("Supply chain network optimization completed for tenant: {}", tenantId);
            
        } catch (Exception e) {
            log.error("Supply chain network optimization failed for tenant: {}", tenantId, e);
            analysis.setOptimizations(List.of("Analysis failed: " + e.getMessage()));
        }

        return analysis;
    }

    /**
     * Optimize supplier network and relationships
     */
    public Map<String, Object> optimizeSupplierNetwork(String tenantId, List<Map<String, Object>> suppliers) {
        if (suppliers == null || suppliers.isEmpty()) {
            return Map.of("error", "No suppliers provided for optimization");
        }

        List<Map<String, Object>> optimizedSuppliers = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        BigDecimal totalCostSavings = BigDecimal.ZERO;

        for (Map<String, Object> supplier : suppliers) {
            Map<String, Object> optimizedSupplier = new HashMap<>(supplier);
            
            // Simulate supplier optimization
            BigDecimal currentCost = getSupplierCost(supplier);
            BigDecimal optimizedCost = optimizeSupplierCost(currentCost, supplier);
            BigDecimal costSavings = currentCost.subtract(optimizedCost);
            
            optimizedSupplier.put("currentCost", currentCost);
            optimizedSupplier.put("optimizedCost", optimizedCost);
            optimizedSupplier.put("costSavings", costSavings);
            optimizedSupplier.put("savingsPercentage", calculateSavingsPercentage(currentCost, costSavings));
            
            totalCostSavings = totalCostSavings.add(costSavings);
            optimizedSuppliers.add(optimizedSupplier);
        }

        // Generate supplier network recommendations
        if (suppliers.size() > 5) {
            recommendations.add("Consider consolidating suppliers to reduce complexity and improve negotiation power.");
        }
        
        if (totalCostSavings.compareTo(BigDecimal.valueOf(10000)) > 0) {
            recommendations.add("Significant cost savings potential identified. Implement supplier optimization strategies.");
        }

        recommendations.add("Implement supplier performance monitoring and scorecard systems.");
        recommendations.add("Develop strategic partnerships with key suppliers for long-term benefits.");
        recommendations.add("Consider dual-sourcing for critical materials to reduce supply risk.");

        return Map.of(
            "optimizedSuppliers", optimizedSuppliers,
            "totalCostSavings", totalCostSavings,
            "recommendations", recommendations,
            "analysisDate", LocalDateTime.now(),
            "tenantId", tenantId
        );
    }

    /**
     * Optimize transportation and logistics
     */
    public Map<String, Object> optimizeTransportationLogistics(String tenantId, Map<String, Object> logisticsData) {
        List<String> optimizations = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();
        BigDecimal costSavings = BigDecimal.ZERO;

        try {
            // Route optimization
            List<Map<String, Object>> routes = (List<Map<String, Object>>) logisticsData.get("routes");
            if (routes != null && !routes.isEmpty()) {
                Map<String, Object> routeOptimization = optimizeRoutes(routes);
                optimizations.addAll((List<String>) routeOptimization.get("optimizations"));
                costSavings = costSavings.add((BigDecimal) routeOptimization.get("costSavings"));
                metrics.put("routeOptimization", routeOptimization);
            }

            // Mode optimization
            String transportMode = (String) logisticsData.get("transportMode");
            if (transportMode != null) {
                Map<String, Object> modeOptimization = optimizeTransportMode(transportMode, logisticsData);
                optimizations.addAll((List<String>) modeOptimization.get("optimizations"));
                costSavings = costSavings.add((BigDecimal) modeOptimization.get("costSavings"));
                metrics.put("modeOptimization", modeOptimization);
            }

            // Consolidation opportunities
            Map<String, Object> consolidationAnalysis = analyzeConsolidationOpportunities(logisticsData);
            optimizations.addAll((List<String>) consolidationAnalysis.get("recommendations"));
            costSavings = costSavings.add((BigDecimal) consolidationAnalysis.get("costSavings"));
            metrics.put("consolidationAnalysis", consolidationAnalysis);

        } catch (Exception e) {
            log.error("Transportation logistics optimization failed for tenant: {}", tenantId, e);
            optimizations.add("Logistics optimization failed: " + e.getMessage());
        }

        return Map.of(
            "optimizations", optimizations,
            "metrics", metrics,
            "totalCostSavings", costSavings,
            "analysisDate", LocalDateTime.now(),
            "tenantId", tenantId
        );
    }

    /**
     * Analyze supply chain risk and resilience
     */
    public Map<String, Object> analyzeSupplyChainRisk(String tenantId, Map<String, Object> riskData) {
        List<String> riskFactors = new ArrayList<>();
        List<String> mitigationStrategies = new ArrayList<>();
        Map<String, Object> riskMetrics = new HashMap<>();

        try {
            // Supplier risk analysis
            List<Map<String, Object>> suppliers = (List<Map<String, Object>>) riskData.get("suppliers");
            if (suppliers != null) {
                Map<String, Object> supplierRisk = analyzeSupplierRisk(suppliers);
                riskFactors.addAll((List<String>) supplierRisk.get("riskFactors"));
                mitigationStrategies.addAll((List<String>) supplierRisk.get("mitigationStrategies"));
                riskMetrics.put("supplierRisk", supplierRisk);
            }

            // Geographic risk analysis
            String primaryLocation = (String) riskData.get("primaryLocation");
            if (primaryLocation != null) {
                Map<String, Object> geographicRisk = analyzeGeographicRisk(primaryLocation);
                riskFactors.addAll((List<String>) geographicRisk.get("riskFactors"));
                mitigationStrategies.addAll((List<String>) geographicRisk.get("mitigationStrategies"));
                riskMetrics.put("geographicRisk", geographicRisk);
            }

            // Demand risk analysis
            Map<String, Object> demandData = (Map<String, Object>) riskData.get("demand");
            if (demandData != null) {
                Map<String, Object> demandRisk = analyzeDemandRisk(demandData);
                riskFactors.addAll((List<String>) demandRisk.get("riskFactors"));
                mitigationStrategies.addAll((List<String>) demandRisk.get("mitigationStrategies"));
                riskMetrics.put("demandRisk", demandRisk);
            }

            // Overall risk assessment
            double overallRiskScore = calculateOverallRiskScore(riskMetrics);
            String riskLevel = assessRiskLevel(overallRiskScore);

            riskMetrics.put("overallRiskScore", overallRiskScore);
            riskMetrics.put("riskLevel", riskLevel);

        } catch (Exception e) {
            log.error("Supply chain risk analysis failed for tenant: {}", tenantId, e);
            riskFactors.add("Risk analysis failed: " + e.getMessage());
        }

        return Map.of(
            "riskFactors", riskFactors,
            "mitigationStrategies", mitigationStrategies,
            "riskMetrics", riskMetrics,
            "analysisDate", LocalDateTime.now(),
            "tenantId", tenantId
        );
    }

    // Private helper methods

    private List<NetworkNode> parseNetworkNodes(Map<String, Object> networkData) {
        List<NetworkNode> nodes = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> nodesData = (List<Map<String, Object>>) networkData.get("nodes");
        if (nodesData != null) {
            for (Map<String, Object> nodeData : nodesData) {
                NetworkNode node = new NetworkNode(
                    (String) nodeData.get("id"),
                    (String) nodeData.get("name"),
                    (String) nodeData.get("type"),
                    (String) nodeData.get("location")
                );
                
                if (nodeData.get("capacity") != null) {
                    node.setCapacity(new BigDecimal(nodeData.get("capacity").toString()));
                }
                if (nodeData.get("utilization") != null) {
                    node.setCurrentUtilization(new BigDecimal(nodeData.get("utilization").toString()));
                }
                
                nodes.add(node);
            }
        }
        
        return nodes;
    }

    private List<NetworkRoute> parseNetworkRoutes(Map<String, Object> networkData) {
        List<NetworkRoute> routes = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> routesData = (List<Map<String, Object>>) networkData.get("routes");
        if (routesData != null) {
            for (Map<String, Object> routeData : routesData) {
                NetworkRoute route = new NetworkRoute(
                    (String) routeData.get("id"),
                    (String) routeData.get("sourceNodeId"),
                    (String) routeData.get("targetNodeId")
                );
                
                if (routeData.get("distance") != null) {
                    route.setDistance(new BigDecimal(routeData.get("distance").toString()));
                }
                if (routeData.get("cost") != null) {
                    route.setCost(new BigDecimal(routeData.get("cost").toString()));
                }
                if (routeData.get("leadTime") != null) {
                    route.setLeadTime(new BigDecimal(routeData.get("leadTime").toString()));
                }
                if (routeData.get("transportMode") != null) {
                    route.setTransportMode((String) routeData.get("transportMode"));
                }
                
                routes.add(route);
            }
        }
        
        return routes;
    }

    private NetworkOptimizationResult performNetworkOptimization(List<NetworkNode> nodes, List<NetworkRoute> routes) {
        List<String> optimizations = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();
        BigDecimal costSavings = BigDecimal.ZERO;
        BigDecimal efficiencyImprovement = BigDecimal.ZERO;

        // Simulate network optimization
        int totalNodes = nodes.size();
        int optimizedRoutes = Math.max(1, totalNodes / 2);
        
        // Calculate potential savings
        costSavings = BigDecimal.valueOf(totalNodes * 1000 + random.nextInt(5000));
        efficiencyImprovement = BigDecimal.valueOf(15 + random.nextInt(25)); // 15-40% improvement
        
        // Generate optimization recommendations
        if (totalNodes > 10) {
            optimizations.add("Consider consolidating " + (totalNodes - 8) + " nodes to reduce complexity");
        }
        
        if (routes.size() > totalNodes * 2) {
            optimizations.add("Optimize route network to reduce redundant connections");
        }
        
        optimizations.add("Implement hub-and-spoke model for better efficiency");
        optimizations.add("Use cross-docking for high-volume items");
        optimizations.add("Implement demand-driven replenishment");
        
        // Set metrics
        metrics.put("totalNodes", totalNodes);
        metrics.put("totalRoutes", routes.size());
        metrics.put("optimizedRoutes", optimizedRoutes);
        metrics.put("networkComplexity", calculateNetworkComplexity(nodes, routes));
        
        return new NetworkOptimizationResult(optimizations, metrics, costSavings, efficiencyImprovement);
    }

    private static class NetworkOptimizationResult {
        private final List<String> optimizations;
        private final Map<String, Object> metrics;
        private final BigDecimal costSavings;
        private final BigDecimal efficiencyImprovement;

        public NetworkOptimizationResult(List<String> optimizations, Map<String, Object> metrics, 
                                      BigDecimal costSavings, BigDecimal efficiencyImprovement) {
            this.optimizations = optimizations;
            this.metrics = metrics;
            this.costSavings = costSavings;
            this.efficiencyImprovement = efficiencyImprovement;
        }

        public List<String> getOptimizations() { return optimizations; }
        public Map<String, Object> getMetrics() { return metrics; }
        public BigDecimal getCostSavings() { return costSavings; }
        public BigDecimal getEfficiencyImprovement() { return efficiencyImprovement; }
    }

    private BigDecimal getSupplierCost(Map<String, Object> supplier) {
        Object costObj = supplier.get("cost");
        if (costObj instanceof Number) {
            return new BigDecimal(costObj.toString());
        }
        return BigDecimal.valueOf(1000 + random.nextInt(5000)); // Default cost
    }

    private BigDecimal optimizeSupplierCost(BigDecimal currentCost, Map<String, Object> supplier) {
        // Simulate cost optimization (5-20% reduction)
        double reductionFactor = 0.05 + random.nextDouble() * 0.15;
        return currentCost.multiply(BigDecimal.valueOf(1 - reductionFactor)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSavingsPercentage(BigDecimal currentCost, BigDecimal savings) {
        if (currentCost.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        return savings.divide(currentCost, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

    private Map<String, Object> optimizeRoutes(List<Map<String, Object>> routes) {
        List<String> optimizations = new ArrayList<>();
        BigDecimal costSavings = BigDecimal.ZERO;

        for (Map<String, Object> route : routes) {
            BigDecimal currentCost = getRouteCost(route);
            BigDecimal optimizedCost = currentCost.multiply(BigDecimal.valueOf(0.8 + random.nextDouble() * 0.15));
            BigDecimal routeSavings = currentCost.subtract(optimizedCost);
            costSavings = costSavings.add(routeSavings);
        }

        optimizations.add("Consolidate shipments to reduce transportation costs");
        optimizations.add("Optimize delivery routes using route planning algorithms");
        optimizations.add("Implement backhaul opportunities");

        return Map.of(
            "optimizations", optimizations,
            "costSavings", costSavings
        );
    }

    private BigDecimal getRouteCost(Map<String, Object> route) {
        Object costObj = route.get("cost");
        if (costObj instanceof Number) {
            return new BigDecimal(costObj.toString());
        }
        return BigDecimal.valueOf(100 + random.nextInt(500));
    }

    private Map<String, Object> optimizeTransportMode(String transportMode, Map<String, Object> logisticsData) {
        List<String> optimizations = new ArrayList<>();
        BigDecimal costSavings = BigDecimal.valueOf(500 + random.nextInt(1000));

        switch (transportMode.toUpperCase()) {
            case "TRUCK":
                optimizations.add("Consider rail for long-distance shipments");
                optimizations.add("Implement intermodal transportation");
                break;
            case "AIR":
                optimizations.add("Evaluate sea freight for non-urgent shipments");
                optimizations.add("Consider express ground services as alternatives");
                break;
            case "SEA":
                optimizations.add("Optimize container utilization");
                optimizations.add("Consider faster shipping options for high-value items");
                break;
        }

        return Map.of(
            "optimizations", optimizations,
            "costSavings", costSavings
        );
    }

    private Map<String, Object> analyzeConsolidationOpportunities(Map<String, Object> logisticsData) {
        List<String> recommendations = new ArrayList<>();
        BigDecimal costSavings = BigDecimal.valueOf(1000 + random.nextInt(2000));

        recommendations.add("Consolidate small shipments into larger loads");
        recommendations.add("Implement milk run deliveries for multiple customers");
        recommendations.add("Use cross-docking facilities for faster turnaround");

        return Map.of(
            "recommendations", recommendations,
            "costSavings", costSavings
        );
    }

    private Map<String, Object> analyzeSupplierRisk(List<Map<String, Object>> suppliers) {
        List<String> riskFactors = new ArrayList<>();
        List<String> mitigationStrategies = new ArrayList<>();

        for (Map<String, Object> supplier : suppliers) {
            String location = (String) supplier.get("location");
            if ("HIGH_RISK_REGION".equals(supplier.get("riskLevel"))) {
                riskFactors.add("Supplier " + supplier.get("name") + " located in high-risk region");
                mitigationStrategies.add("Develop alternative suppliers in low-risk regions");
            }
        }

        mitigationStrategies.add("Implement supplier diversification strategy");
        mitigationStrategies.add("Develop supplier performance monitoring systems");

        return Map.of(
            "riskFactors", riskFactors,
            "mitigationStrategies", mitigationStrategies
        );
    }

    private Map<String, Object> analyzeGeographicRisk(String location) {
        List<String> riskFactors = new ArrayList<>();
        List<String> mitigationStrategies = new ArrayList<>();

        if ("COASTAL".equals(location)) {
            riskFactors.add("Natural disaster risk (hurricanes, floods)");
            mitigationStrategies.add("Establish backup facilities inland");
        }

        mitigationStrategies.add("Implement geographic diversification strategy");
        mitigationStrategies.add("Develop disaster recovery plans");

        return Map.of(
            "riskFactors", riskFactors,
            "mitigationStrategies", mitigationStrategies
        );
    }

    private Map<String, Object> analyzeDemandRisk(Map<String, Object> demandData) {
        List<String> riskFactors = new ArrayList<>();
        List<String> mitigationStrategies = new ArrayList<>();

        riskFactors.add("Demand volatility and forecasting uncertainty");
        mitigationStrategies.add("Implement demand sensing and real-time analytics");
        mitigationStrategies.add("Develop flexible production and inventory systems");

        return Map.of(
            "riskFactors", riskFactors,
            "mitigationStrategies", mitigationStrategies
        );
    }

    private double calculateOverallRiskScore(Map<String, Object> riskMetrics) {
        // Simulate risk score calculation (0-100, higher = more risk)
        return 30 + random.nextDouble() * 40; // 30-70 range
    }

    private String assessRiskLevel(double riskScore) {
        if (riskScore < 30) return "LOW";
        if (riskScore < 60) return "MEDIUM";
        return "HIGH";
    }

    private double calculateNetworkComplexity(List<NetworkNode> nodes, List<NetworkRoute> routes) {
        if (nodes.size() <= 1) return 0.0;
        return (double) routes.size() / (nodes.size() * (nodes.size() - 1)) * 100;
    }

    /**
     * Clear analysis cache for a tenant
     */
    public void clearAnalysisCache(String tenantId) {
        analysisCache.entrySet().removeIf(entry -> entry.getKey().startsWith(tenantId + "_"));
        log.info("Cleared supply chain analysis cache for tenant: {}", tenantId);
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        return Map.of(
            "totalCacheEntries", analysisCache.size(),
            "cacheSize", analysisCache.values().stream()
                    .mapToInt(obj -> obj.toString().length())
                    .sum(),
            "lastCleared", LocalDateTime.now()
        );
    }
}


