package com.inventory.reporting.application.service;

import java.math.RoundingMode;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.purchasing.domain.entity.PurchaseOrder;
import com.inventory.purchasing.domain.repository.PurchaseOrderRepository;
import com.inventory.sales.domain.entity.SalesOrder;
import com.inventory.sales.domain.repository.SalesOrderRepository;
import com.inventory.reporting.application.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for generating comprehensive reports and analytics.
 * Provides insights into inventory, sales, purchasing, and operational metrics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ReportingService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SalesOrderRepository salesOrderRepository;

    /**
     * Generate inventory summary report for a tenant.
     */
    public InventorySummaryReport generateInventorySummary(String tenantId) {
        log.info("Generating inventory summary report for tenant: {}", tenantId);
        
        long totalProducts = productRepository.countByTenantId(tenantId);
        long activeProducts = productRepository.countByIsActiveAndTenantId(true, tenantId);
        long lowStockProducts = stockItemRepository.countLowStockProducts(tenantId);
        BigDecimal totalInventoryValue = stockItemRepository.calculateTotalInventoryValue(tenantId);
        
        // Get stock status distribution
        List<StockItem> allStockItems = stockItemRepository.findByTenantId(tenantId);
        Map<String, Long> statusDistribution = allStockItems.stream()
                .collect(Collectors.groupingBy(
                        item -> Optional.ofNullable(item.getStatus()).orElse("ACTIVE"),
                        Collectors.counting()
                ));
        
        // Get warehouse distribution
        List<Warehouse> warehouses = warehouseRepository.findByTenantId(tenantId);
        Map<String, BigDecimal> warehouseValues = warehouses.stream()
                .collect(Collectors.toMap(
                        Warehouse::getCode,
                        warehouse -> allStockItems.stream()
                                .filter(item -> item.getWarehouse().getId().equals(warehouse.getId()))
                                .map(item -> {
                                    Product product = productRepository.findById(item.getProduct().getId()).orElse(null);
                                    return product != null ? 
                                            item.getQuantity().multiply(product.getStandardCost()) : 
                                            BigDecimal.ZERO;
                                })
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                ));
        
        return InventorySummaryReport.builder()
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .lowStockProducts(lowStockProducts)
                .totalInventoryValue(totalInventoryValue)
                .statusDistribution(statusDistribution)
                .warehouseValues(warehouseValues)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate stock movement report for a specific period.
     */
    public StockMovementReport generateStockMovementReport(
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            String tenantId,
            Pageable pageable) {
        
        log.info("Generating stock movement report for tenant: {} from {} to {}", 
                tenantId, startDate, endDate);
        
        Page<StockMovement> movements = stockMovementRepository.findBySearchCriteria(
                null, null, null, null, startDate, endDate, tenantId, pageable);
        
        // Calculate movement statistics
        Map<String, Long> movementTypeCounts = movements.getContent().stream()
                .collect(Collectors.groupingBy(
                        movement -> movement.getMovementType().name(),
                        Collectors.counting()
                ));
        
        Map<String, BigDecimal> movementTypeQuantities = movements.getContent().stream()
                .collect(Collectors.groupingBy(
                        movement -> movement.getMovementType().name(),
                        Collectors.reducing(BigDecimal.ZERO, StockMovement::getQuantity, BigDecimal::add)
                ));
        
        // Get top products by movement volume
        Map<UUID, BigDecimal> productMovementVolumes = movements.getContent().stream()
                .collect(Collectors.groupingBy(
                        movement -> movement.getProduct().getId(),
                        Collectors.reducing(BigDecimal.ZERO, StockMovement::getQuantity, BigDecimal::add)
                ));
        
        List<UUID> topProductIds = productMovementVolumes.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Product> topProducts = productRepository.findAllById(topProductIds);
        
        return StockMovementReport.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalMovements(movements.getTotalElements())
                .movementTypeCounts(movementTypeCounts)
                .movementTypeQuantities(movementTypeQuantities)
                .topProductsByVolume(topProducts)
                .movements(movements.getContent())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate low stock report for a tenant.
     */
    public LowStockReport generateLowStockReport(String tenantId) {
        log.info("Generating low stock report for tenant: {}", tenantId);
        
        List<StockItem> lowStockItems = stockItemRepository.findLowStockItems(tenantId);
        List<StockItem> outOfStockItems = stockItemRepository.findOutOfStockItems(tenantId);
        
        // Group by product for better analysis
        Map<UUID, List<StockItem>> lowStockByProduct = lowStockItems.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getId()));
        
        Map<UUID, List<StockItem>> outOfStockByProduct = outOfStockItems.stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getId()));
        
        // Get product details
        Set<UUID> allProductIds = new HashSet<>();
        allProductIds.addAll(lowStockByProduct.keySet());
        allProductIds.addAll(outOfStockByProduct.keySet());
        
        List<Product> products = productRepository.findAllById(allProductIds);
        Map<UUID, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, product -> product));
        
        return LowStockReport.builder()
                .lowStockItems(lowStockItems)
                .outOfStockItems(outOfStockItems)
                .lowStockByProduct(lowStockByProduct)
                .outOfStockByProduct(outOfStockByProduct)
                .products(productMap)
                .totalLowStockProducts(lowStockItems.size())
                .totalOutOfStockProducts(outOfStockItems.size())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate sales performance report for a specific period.
     */
    public SalesPerformanceReport generateSalesPerformanceReport(
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            String tenantId) {
        
        log.info("Generating sales performance report for tenant: {} from {} to {}", 
                tenantId, startDate, endDate);
        
        // Get sales orders in the period
        List<SalesOrder> salesOrders = salesOrderRepository.findBySearchCriteria(
                null, null, startDate, endDate, null, tenantId, Pageable.unpaged()).getContent();
        
        // Calculate sales metrics
        BigDecimal totalSalesValue = salesOrders.stream()
                .map(SalesOrder::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long totalOrders = salesOrders.size();
        long completedOrders = salesOrders.stream()
                .filter(order -> "COMPLETED".equals(order.getStatus()))
                .count();
        
        // Calculate average order value
        BigDecimal averageOrderValue = totalOrders > 0 ? 
                totalSalesValue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        
        // Get top selling products
        Map<UUID, BigDecimal> productSales = new HashMap<>();
        salesOrders.forEach(order -> {
            order.getLines().forEach(line -> {
                UUID productId = line.getProduct().getId();
                BigDecimal lineValue = line.getOrderedQuantity().multiply(line.getUnitPrice());
                productSales.merge(productId, lineValue, BigDecimal::add);
            });
        });
        
        List<UUID> topProductIds = productSales.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Product> topProducts = productRepository.findAllById(topProductIds);
        
        // Calculate daily sales trend
        Map<LocalDate, BigDecimal> dailySales = salesOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getOrderDate().toLocalDate(),
                        Collectors.reducing(BigDecimal.ZERO, SalesOrder::getTotalAmount, BigDecimal::add)
                ));
        
        return SalesPerformanceReport.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalSalesValue(totalSalesValue)
                .totalOrders(totalOrders)
                .completedOrders(completedOrders)
                .averageOrderValue(averageOrderValue)
                .topProducts(topProducts)
                .dailySales(dailySales)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate purchasing performance report for a specific period.
     */
    public PurchasingPerformanceReport generatePurchasingPerformanceReport(
            LocalDateTime startDate, 
            LocalDateTime endDate, 
            String tenantId) {
        
        log.info("Generating purchasing performance report for tenant: {} from {} to {}", 
                tenantId, startDate, endDate);
        
        // Get purchase orders in the period
        List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findByCriteriaNoStatus(
                null, startDate, endDate, null, tenantId, Pageable.unpaged()).getContent();
        
        // Calculate purchasing metrics
        BigDecimal totalPurchaseValue = purchaseOrders.stream()
                .map(PurchaseOrder::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long totalOrders = purchaseOrders.size();
        long receivedOrders = purchaseOrders.stream()
                .filter(order -> PurchaseOrder.PurchaseOrderStatus.FULLY_RECEIVED.equals(order.getStatus()))
                .count();
        
        // Calculate average order value
        BigDecimal averageOrderValue = totalOrders > 0 ? 
                totalPurchaseValue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        
        // Get top purchased products
        Map<UUID, BigDecimal> productPurchases = new HashMap<>();
        purchaseOrders.forEach(order -> {
            order.getLines().forEach(line -> {
                UUID productId = line.getProduct().getId();
                BigDecimal lineValue = line.getOrderedQuantity().multiply(line.getUnitPrice());
                productPurchases.merge(productId, lineValue, BigDecimal::add);
            });
        });
        
        List<UUID> topProductIds = productPurchases.entrySet().stream()
                .sorted(Map.Entry.<UUID, BigDecimal>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Product> topProducts = productRepository.findAllById(topProductIds);
        
        // Calculate daily purchase trend
        Map<LocalDate, BigDecimal> dailyPurchases = purchaseOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getOrderDate().toLocalDate(),
                        Collectors.reducing(BigDecimal.ZERO, PurchaseOrder::getTotalAmount, BigDecimal::add)
                ));
        
        return PurchasingPerformanceReport.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalPurchaseValue(totalPurchaseValue)
                .totalOrders(totalOrders)
                .receivedOrders(receivedOrders)
                .averageOrderValue(averageOrderValue)
                .topProducts(topProducts)
                .dailyPurchases(dailyPurchases)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate inventory aging report for a tenant.
     */
    public InventoryAgingReport generateInventoryAgingReport(String tenantId) {
        log.info("Generating inventory aging report for tenant: {}", tenantId);
        
        List<StockItem> allStockItems = stockItemRepository.findByTenantId(tenantId);
        
        // Group by age categories
        Map<String, List<StockItem>> agingCategories = new HashMap<>();
        agingCategories.put("0-30 days", new ArrayList<>());
        agingCategories.put("31-60 days", new ArrayList<>());
        agingCategories.put("61-90 days", new ArrayList<>());
        agingCategories.put("91-180 days", new ArrayList<>());
        agingCategories.put("180+ days", new ArrayList<>());
        
        LocalDateTime now = LocalDateTime.now();
        
        allStockItems.forEach(item -> {
            if (item.getLastMovementDate() != null) {
                long daysSinceLastMovement = ChronoUnit.DAYS.between(item.getLastMovementDate(), now.toLocalDate());
                
                if (daysSinceLastMovement <= 30) {
                    agingCategories.get("0-30 days").add(item);
                } else if (daysSinceLastMovement <= 60) {
                    agingCategories.get("31-60 days").add(item);
                } else if (daysSinceLastMovement <= 90) {
                    agingCategories.get("61-90 days").add(item);
                } else if (daysSinceLastMovement <= 180) {
                    agingCategories.get("91-180 days").add(item);
                } else {
                    agingCategories.get("180+ days").add(item);
                }
            } else {
                agingCategories.get("180+ days").add(item);
            }
        });
        
        // Calculate values for each category
        Map<String, BigDecimal> categoryValues = new HashMap<>();
        Map<String, Long> categoryCounts = new HashMap<>();
        
        agingCategories.forEach((category, items) -> {
            BigDecimal categoryValue = items.stream()
                    .map(item -> {
                        Product product = productRepository.findById(item.getProduct().getId()).orElse(null);
                        return product != null ? 
                                item.getQuantity().multiply(product.getStandardCost()) : 
                                BigDecimal.ZERO;
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            categoryValues.put(category, categoryValue);
            categoryCounts.put(category, (long) items.size());
        });
        
        return InventoryAgingReport.builder()
                .agingCategories(agingCategories)
                .categoryValues(categoryValues)
                .categoryCounts(categoryCounts)
                .totalItems(allStockItems.size())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate warehouse utilization report for a tenant.
     */
    public WarehouseUtilizationReport generateWarehouseUtilizationReport(String tenantId) {
        log.info("Generating warehouse utilization report for tenant: {}", tenantId);
        
        List<Warehouse> warehouses = warehouseRepository.findByTenantId(tenantId);
        List<StockItem> allStockItems = stockItemRepository.findByTenantId(tenantId);
        
        Map<UUID, WarehouseUtilizationReport.WarehouseUtilization> warehouseUtilizations = new HashMap<>();
        
        warehouses.forEach(warehouse -> {
            List<StockItem> warehouseItems = allStockItems.stream()
                    .filter(item -> item.getWarehouse().getId().equals(warehouse.getId()))
                    .collect(Collectors.toList());
            
            // Calculate utilization metrics
            long totalLocations = warehouse.getLocations().size();
            long occupiedLocations = warehouseItems.stream()
                    .mapToLong(item -> item.getQuantity().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0)
                    .sum();
            
            BigDecimal totalValue = warehouseItems.stream()
                    .map(item -> {
                        Product product = productRepository.findById(item.getProduct().getId()).orElse(null);
                        return product != null ? 
                                item.getQuantity().multiply(product.getStandardCost()) : 
                                BigDecimal.ZERO;
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            double utilizationPercentage = totalLocations > 0 ? 
                    (double) occupiedLocations / totalLocations * 100 : 0.0;
            
            warehouseUtilizations.put(warehouse.getId(), WarehouseUtilizationReport.WarehouseUtilization.builder()
                    .warehouse(warehouse)
                    .totalLocations(totalLocations)
                    .occupiedLocations(occupiedLocations)
                    .utilizationPercentage(utilizationPercentage)
                    .totalValue(totalValue)
                    .itemCount(warehouseItems.size())
                    .build());
        });
        
        return WarehouseUtilizationReport.builder()
                .warehouseUtilizations(warehouseUtilizations)
                .totalWarehouses(warehouses.size())
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate inventory trends report for a specific period.
     */
    public InventoryTrendsResponse generateInventoryTrends(InventoryTrendsRequest request, String tenantId) {
        log.info("Generating inventory trends report for tenant: {} from {} to {}", 
                tenantId, request.getStartDate(), request.getEndDate());
        
        // Get stock movements in the period
        List<StockMovement> movements = stockMovementRepository.findBySearchCriteria(
                null, null, null, null, request.getStartDate(), request.getEndDate(), tenantId, Pageable.unpaged()).getContent();
        
        // Get stock items for current state
        List<StockItem> stockItems = stockItemRepository.findByTenantId(tenantId);
        
        // Calculate trends by period
        String period = request.getPeriod() != null ? request.getPeriod() : "DAILY";
        List<InventoryTrendsResponse.TrendDataPoint> inventoryValueTrend = calculateInventoryValueTrend(movements, stockItems, request.getStartDate(), request.getEndDate(), period);
        List<InventoryTrendsResponse.TrendDataPoint> stockLevelTrend = calculateStockLevelTrend(movements, stockItems, request.getStartDate(), request.getEndDate(), period);
        List<InventoryTrendsResponse.TrendDataPoint> movementTrend = calculateMovementTrend(movements, request.getStartDate(), request.getEndDate(), period);
        List<InventoryTrendsResponse.TrendDataPoint> lowStockTrend = calculateLowStockTrend(movements, stockItems, request.getStartDate(), request.getEndDate(), period);
        
        // Calculate breakdowns
        Map<String, BigDecimal> categoryBreakdown = calculateCategoryBreakdown(stockItems);
        Map<String, BigDecimal> warehouseBreakdown = calculateWarehouseBreakdown(stockItems);
        
        // Calculate summary
        InventoryTrendsResponse.TrendSummary summary = calculateTrendSummary(inventoryValueTrend, movements, stockItems);
        
        return InventoryTrendsResponse.builder()
                .inventoryValueTrend(inventoryValueTrend)
                .stockLevelTrend(stockLevelTrend)
                .movementTrend(movementTrend)
                .lowStockTrend(lowStockTrend)
                .categoryBreakdown(categoryBreakdown)
                .warehouseBreakdown(warehouseBreakdown)
                .summary(summary)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Generate custom report based on specified criteria.
     */
    public CustomReport generateCustomReport(CustomReportRequest request, String tenantId) {
        log.info("Generating custom report for tenant: {} with criteria: {}", tenantId, request);
        
        // This is a placeholder for custom report generation
        // In a real implementation, this would dynamically build queries based on the request
        
        return CustomReport.builder()
                .reportType(request.getReportType())
                .criteria(request.getCriteria())
                .data(new HashMap<>()) // Placeholder data
                .generatedAt(LocalDateTime.now())
                .build();
    }

    // Helper methods for inventory trends calculations

    private List<InventoryTrendsResponse.TrendDataPoint> calculateInventoryValueTrend(
            List<StockMovement> movements, List<StockItem> stockItems, 
            LocalDateTime startDate, LocalDateTime endDate, String period) {
        
        Map<LocalDateTime, BigDecimal> valueByPeriod = new HashMap<>();
        
        // Group movements by period
        for (StockMovement movement : movements) {
            LocalDateTime periodKey = getPeriodKey(movement.getCreatedAt(), period);
            if (periodKey.isAfter(startDate.minusDays(1)) && periodKey.isBefore(endDate.plusDays(1))) {
                // Calculate value impact of this movement
                Product product = productRepository.findById(movement.getProduct().getId()).orElse(null);
                if (product != null) {
                    BigDecimal movementValue = movement.getQuantity().multiply(product.getStandardCost());
                    valueByPeriod.merge(periodKey, movementValue, BigDecimal::add);
                }
            }
        }
        
        return valueByPeriod.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> InventoryTrendsResponse.TrendDataPoint.builder()
                        .timestamp(entry.getKey())
                        .value(entry.getValue())
                        .label(entry.getKey().toString())
                        .build())
                .collect(Collectors.toList());
    }

    private List<InventoryTrendsResponse.TrendDataPoint> calculateStockLevelTrend(
            List<StockMovement> movements, List<StockItem> stockItems, 
            LocalDateTime startDate, LocalDateTime endDate, String period) {
        
        Map<LocalDateTime, BigDecimal> stockByPeriod = new HashMap<>();
        
        // Calculate stock levels by period
        for (StockItem stockItem : stockItems) {
            LocalDateTime periodKey = getPeriodKey(stockItem.getUpdatedAt(), period);
            if (periodKey.isAfter(startDate.minusDays(1)) && periodKey.isBefore(endDate.plusDays(1))) {
                stockByPeriod.merge(periodKey, stockItem.getQuantity(), BigDecimal::add);
            }
        }
        
        return stockByPeriod.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> InventoryTrendsResponse.TrendDataPoint.builder()
                        .timestamp(entry.getKey())
                        .value(entry.getValue())
                        .label(entry.getKey().toString())
                        .build())
                .collect(Collectors.toList());
    }

    private List<InventoryTrendsResponse.TrendDataPoint> calculateMovementTrend(
            List<StockMovement> movements, LocalDateTime startDate, LocalDateTime endDate, String period) {
        
        Map<LocalDateTime, Long> movementCountByPeriod = movements.stream()
                .filter(movement -> movement.getCreatedAt().isAfter(startDate) && movement.getCreatedAt().isBefore(endDate))
                .collect(Collectors.groupingBy(
                        movement -> getPeriodKey(movement.getCreatedAt(), period),
                        Collectors.counting()
                ));
        
        return movementCountByPeriod.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> InventoryTrendsResponse.TrendDataPoint.builder()
                        .timestamp(entry.getKey())
                        .value(BigDecimal.valueOf(entry.getValue()))
                        .label(entry.getKey().toString())
                        .build())
                .collect(Collectors.toList());
    }

    private List<InventoryTrendsResponse.TrendDataPoint> calculateLowStockTrend(
            List<StockMovement> movements, List<StockItem> stockItems, 
            LocalDateTime startDate, LocalDateTime endDate, String period) {
        
        Map<LocalDateTime, Long> lowStockByPeriod = new HashMap<>();
        
        // Count low stock items by period
        for (StockItem stockItem : stockItems) {
            Product product = productRepository.findById(stockItem.getProduct().getId()).orElse(null);
            if (product != null && product.getReorderPoint() != null && 
                stockItem.getQuantity().compareTo(product.getReorderPoint()) <= 0) {
                LocalDateTime periodKey = getPeriodKey(stockItem.getUpdatedAt(), period);
                if (periodKey.isAfter(startDate.minusDays(1)) && periodKey.isBefore(endDate.plusDays(1))) {
                    lowStockByPeriod.merge(periodKey, 1L, Long::sum);
                }
            }
        }
        
        return lowStockByPeriod.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> InventoryTrendsResponse.TrendDataPoint.builder()
                        .timestamp(entry.getKey())
                        .value(BigDecimal.valueOf(entry.getValue()))
                        .label(entry.getKey().toString())
                        .build())
                .collect(Collectors.toList());
    }

    private Map<String, BigDecimal> calculateCategoryBreakdown(List<StockItem> stockItems) {
        return stockItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getCategory() != null ? 
                                item.getProduct().getCategory().getName() : "Uncategorized",
                        Collectors.reducing(BigDecimal.ZERO, 
                                item -> item.getQuantity().multiply(
                                        item.getProduct().getStandardCost() != null ? 
                                                item.getProduct().getStandardCost() : BigDecimal.ZERO),
                                BigDecimal::add)
                ));
    }

    private Map<String, BigDecimal> calculateWarehouseBreakdown(List<StockItem> stockItems) {
        return stockItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getWarehouse().getName(),
                        Collectors.reducing(BigDecimal.ZERO, 
                                item -> item.getQuantity().multiply(
                                        item.getProduct().getStandardCost() != null ? 
                                                item.getProduct().getStandardCost() : BigDecimal.ZERO),
                                BigDecimal::add)
                ));
    }

    private InventoryTrendsResponse.TrendSummary calculateTrendSummary(
            List<InventoryTrendsResponse.TrendDataPoint> inventoryValueTrend, 
            List<StockMovement> movements, List<StockItem> stockItems) {
        
        if (inventoryValueTrend.isEmpty()) {
            return InventoryTrendsResponse.TrendSummary.builder()
                    .totalInventoryValue(BigDecimal.ZERO)
                    .averageInventoryValue(BigDecimal.ZERO)
                    .peakInventoryValue(BigDecimal.ZERO)
                    .lowestInventoryValue(BigDecimal.ZERO)
                    .totalMovements(0L)
                    .totalLowStockEvents(0L)
                    .inventoryTurnoverRate(BigDecimal.ZERO)
                    .stockVelocity(BigDecimal.ZERO)
                    .trendDirection("STABLE")
                    .trendPercentage(BigDecimal.ZERO)
                    .build();
        }
        
        BigDecimal totalValue = inventoryValueTrend.stream()
                .map(InventoryTrendsResponse.TrendDataPoint::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal averageValue = totalValue.divide(BigDecimal.valueOf(inventoryValueTrend.size()), 2, RoundingMode.HALF_UP);
        
        BigDecimal peakValue = inventoryValueTrend.stream()
                .map(InventoryTrendsResponse.TrendDataPoint::getValue)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal lowestValue = inventoryValueTrend.stream()
                .map(InventoryTrendsResponse.TrendDataPoint::getValue)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        long totalMovements = movements.size();
        long lowStockEvents = stockItems.stream()
                .mapToLong(item -> {
                    Product product = productRepository.findById(item.getProduct().getId()).orElse(null);
                    return (product != null && product.getReorderPoint() != null && 
                            item.getQuantity().compareTo(product.getReorderPoint()) <= 0) ? 1 : 0;
                })
                .sum();
        
        // Calculate trend direction
        String trendDirection = "STABLE";
        BigDecimal trendPercentage = BigDecimal.ZERO;
        if (inventoryValueTrend.size() >= 2) {
            BigDecimal firstValue = inventoryValueTrend.get(0).getValue();
            BigDecimal lastValue = inventoryValueTrend.get(inventoryValueTrend.size() - 1).getValue();
            
            if (firstValue.compareTo(BigDecimal.ZERO) > 0) {
                trendPercentage = lastValue.subtract(firstValue)
                        .divide(firstValue, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                
                if (trendPercentage.compareTo(BigDecimal.valueOf(5)) > 0) {
                    trendDirection = "INCREASING";
                } else if (trendPercentage.compareTo(BigDecimal.valueOf(-5)) < 0) {
                    trendDirection = "DECREASING";
                }
            }
        }
        
        return InventoryTrendsResponse.TrendSummary.builder()
                .totalInventoryValue(totalValue)
                .averageInventoryValue(averageValue)
                .peakInventoryValue(peakValue)
                .lowestInventoryValue(lowestValue)
                .totalMovements(totalMovements)
                .totalLowStockEvents(lowStockEvents)
                .inventoryTurnoverRate(BigDecimal.ZERO) // Would need more complex calculation
                .stockVelocity(BigDecimal.ZERO) // Would need more complex calculation
                .trendDirection(trendDirection)
                .trendPercentage(trendPercentage)
                .build();
    }

    private LocalDateTime getPeriodKey(LocalDateTime dateTime, String period) {
        switch (period.toUpperCase()) {
            case "WEEKLY":
                // Get the Monday of the week
                int dayOfWeek = dateTime.getDayOfWeek().getValue();
                int daysToSubtract = dayOfWeek - 1; // Monday is 1, so subtract (dayOfWeek - 1) days
                return dateTime.minusDays(daysToSubtract).withHour(0).withMinute(0).withSecond(0).withNano(0);
            case "MONTHLY":
                return dateTime.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            case "DAILY":
            default:
                return dateTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
        }
    }
}
