package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.math.BigDecimal;

import com.inventory.masterdata.domain.repository.ProductRepository;
// import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.sales.domain.repository.SalesOrderRepository;
import com.inventory.purchasing.domain.repository.PurchaseOrderRepository;

/**
 * Service for providing real-time dashboard data and live updates.
 * Manages dashboard metrics, real-time data streaming, and live updates.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RealTimeDashboardService {

    private final ServerSentEventsService sseService;
    private final RealTimeNotificationService notificationService;
    private final ProductRepository productRepository;
    // private final WarehouseRepository warehouseRepository;
    private final StockItemRepository stockItemRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);
    private final Random random = new Random();
    
    // Dashboard data cache
    private final Map<String, Map<String, Object>> dashboardDataCache = new ConcurrentHashMap<>();
    
    // Real-time metrics
    private final Map<String, DashboardMetrics> tenantMetrics = new ConcurrentHashMap<>();

    /**
     * Initialize the service when the application starts.
     */
    @PostConstruct
    public void init() {
        log.info("Initializing RealTimeDashboardService...");
        initializeRealTimeUpdates();
    }

    /**
     * Dashboard metrics data structure.
     */
    public static class DashboardMetrics {
        private String tenantId;
        private LocalDateTime lastUpdated;
        private Map<String, Object> inventoryMetrics;
        private Map<String, Object> orderMetrics;
        private Map<String, Object> financialMetrics;
        private Map<String, Object> performanceMetrics;
        private List<Map<String, Object>> recentActivities;
        private List<Map<String, Object>> alerts;

        public DashboardMetrics(String tenantId) {
            this.tenantId = tenantId;
            this.lastUpdated = LocalDateTime.now();
            this.inventoryMetrics = new ConcurrentHashMap<>();
            this.orderMetrics = new ConcurrentHashMap<>();
            this.financialMetrics = new ConcurrentHashMap<>();
            this.performanceMetrics = new ConcurrentHashMap<>();
            this.recentActivities = new ArrayList<>();
            this.alerts = new ArrayList<>();
        }

        // Getters and setters
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        
        public LocalDateTime getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
        
        public Map<String, Object> getInventoryMetrics() { return inventoryMetrics; }
        public void setInventoryMetrics(Map<String, Object> inventoryMetrics) { this.inventoryMetrics = inventoryMetrics; }
        
        public Map<String, Object> getOrderMetrics() { return orderMetrics; }
        public void setOrderMetrics(Map<String, Object> orderMetrics) { this.orderMetrics = orderMetrics; }
        
        public Map<String, Object> getFinancialMetrics() { return financialMetrics; }
        public void setFinancialMetrics(Map<String, Object> financialMetrics) { this.financialMetrics = financialMetrics; }
        
        public Map<String, Object> getPerformanceMetrics() { return performanceMetrics; }
        public void setPerformanceMetrics(Map<String, Object> performanceMetrics) { this.performanceMetrics = performanceMetrics; }
        
        public List<Map<String, Object>> getRecentActivities() { return recentActivities; }
        public void setRecentActivities(List<Map<String, Object>> recentActivities) { this.recentActivities = recentActivities; }
        
        public List<Map<String, Object>> getAlerts() { return alerts; }
        public void setAlerts(List<Map<String, Object>> alerts) { this.alerts = alerts; }
    }

    /**
     * Initialize real-time dashboard updates.
     */
    public void initializeRealTimeUpdates() {
        // Start real-time metrics updates
        startInventoryMetricsUpdates();
        startOrderMetricsUpdates();
        startFinancialMetricsUpdates();
        startPerformanceMetricsUpdates();
        startActivityStreamUpdates();
        startAlertMonitoring();
        
        log.info("Real-time dashboard updates initialized");
    }

    /**
     * Get real-time dashboard data for a tenant.
     */
    public Map<String, Object> getRealTimeDashboardData(String tenantId, String dashboardType) {
        DashboardMetrics metrics = tenantMetrics.computeIfAbsent(tenantId, k -> new DashboardMetrics(tenantId));
        
        Map<String, Object> dashboardData = Map.of(
                "tenantId", tenantId,
                "dashboardType", dashboardType,
                "lastUpdated", metrics.getLastUpdated(),
                "inventoryMetrics", metrics.getInventoryMetrics(),
                "orderMetrics", metrics.getOrderMetrics(),
                "financialMetrics", metrics.getFinancialMetrics(),
                "performanceMetrics", metrics.getPerformanceMetrics(),
                "recentActivities", metrics.getRecentActivities(),
                "alerts", metrics.getAlerts(),
                "timestamp", System.currentTimeMillis()
        );
        
        // Cache the dashboard data
        dashboardDataCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                .put(dashboardType, dashboardData);
        
        return dashboardData;
    }

    /**
     * Start real-time inventory metrics updates.
     */
    private void startInventoryMetricsUpdates() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time inventory data
                    Map<String, Object> inventoryData = Map.of(
                            "totalProducts", 1000 + random.nextInt(500),
                            "lowStockItems", random.nextInt(50),
                            "outOfStockItems", random.nextInt(20),
                            "totalValue", 50000 + random.nextInt(25000),
                            "warehouseUtilization", 60 + random.nextInt(30),
                            "lastInventoryCount", LocalDateTime.now().minusDays(random.nextInt(7)),
                            "pendingReceipts", random.nextInt(100),
                            "pendingShipments", random.nextInt(80)
                    );
                    
                    metrics.setInventoryMetrics(inventoryData);
                    metrics.setLastUpdated(LocalDateTime.now());
                    
                    // Send real-time update via SSE
                    sseService.sendDashboardUpdate(tenantId, "inventory", "inventory-metrics-update", inventoryData);
                    
                    // Send notification for low stock alerts
                    if ((Integer) inventoryData.get("lowStockItems") > 30) {
                        sendLowStockAlert(tenantId, (Integer) inventoryData.get("lowStockItems"));
                    }
                });
            } catch (Exception e) {
                log.error("Error updating inventory metrics", e);
            }
        }, 0, 30, TimeUnit.SECONDS);
    }

    /**
     * Start real-time order metrics updates.
     */
    private void startOrderMetricsUpdates() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time order data
                    Map<String, Object> orderData = Map.of(
                            "totalOrders", 500 + random.nextInt(200),
                            "pendingOrders", random.nextInt(50),
                            "processingOrders", random.nextInt(30),
                            "shippedOrders", random.nextInt(100),
                            "deliveredOrders", random.nextInt(200),
                            "cancelledOrders", random.nextInt(10),
                            "averageOrderValue", 150 + random.nextInt(100),
                            "orderFulfillmentRate", 85 + random.nextInt(15),
                            "lastOrderReceived", LocalDateTime.now().minusMinutes(random.nextInt(60))
                    );
                    
                    metrics.setOrderMetrics(orderData);
                    metrics.setLastUpdated(LocalDateTime.now());
                    
                    // Send real-time update via SSE
                    sseService.sendDashboardUpdate(tenantId, "orders", "order-metrics-update", orderData);
                    
                    // Send notification for high order volume
                    if ((Integer) orderData.get("pendingOrders") > 40) {
                        sendHighOrderVolumeAlert(tenantId, (Integer) orderData.get("pendingOrders"));
                    }
                });
            } catch (Exception e) {
                log.error("Error updating order metrics", e);
            }
        }, 0, 45, TimeUnit.SECONDS);
    }

    /**
     * Start real-time financial metrics updates.
     */
    private void startFinancialMetricsUpdates() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time financial data
                    Map<String, Object> financialData = Map.of(
                            "totalRevenue", 100000 + random.nextInt(50000),
                            "monthlyRevenue", 25000 + random.nextInt(15000),
                            "totalCosts", 60000 + random.nextInt(30000),
                            "monthlyCosts", 15000 + random.nextInt(10000),
                            "profitMargin", 25 + random.nextInt(15),
                            "cashFlow", 10000 + random.nextInt(20000),
                            "accountsReceivable", 15000 + random.nextInt(10000),
                            "accountsPayable", 8000 + random.nextInt(5000),
                            "lastFinancialUpdate", LocalDateTime.now()
                    );
                    
                    metrics.setFinancialMetrics(financialData);
                    metrics.setLastUpdated(LocalDateTime.now());
                    
                    // Send real-time update via SSE
                    sseService.sendDashboardUpdate(tenantId, "financial", "financial-metrics-update", financialData);
                });
            } catch (Exception e) {
                log.error("Error updating financial metrics", e);
            }
        }, 0, 60, TimeUnit.SECONDS);
    }

    /**
     * Start real-time performance metrics updates.
     */
    private void startPerformanceMetricsUpdates() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time performance data
                    Map<String, Object> performanceData = Map.of(
                            "systemUptime", 99.5 + random.nextDouble() * 0.5,
                            "responseTime", 150 + random.nextInt(100),
                            "throughput", 1000 + random.nextInt(500),
                            "errorRate", random.nextDouble() * 2.0,
                            "activeUsers", 50 + random.nextInt(30),
                            "databaseConnections", 20 + random.nextInt(10),
                            "cacheHitRate", 85 + random.nextInt(15),
                            "lastPerformanceCheck", LocalDateTime.now()
                    );
                    
                    metrics.setPerformanceMetrics(performanceData);
                    metrics.setLastUpdated(LocalDateTime.now());
                    
                    // Send real-time update via SSE
                    sseService.sendDashboardUpdate(tenantId, "performance", "performance-metrics-update", performanceData);
                    
                    // Send notification for performance issues
                    if ((Double) performanceData.get("errorRate") > 1.5) {
                        sendPerformanceAlert(tenantId, (Double) performanceData.get("errorRate"));
                    }
                });
            } catch (Exception e) {
                log.error("Error updating performance metrics", e);
            }
        }, 0, 20, TimeUnit.SECONDS);
    }

    /**
     * Start real-time activity stream updates.
     */
    private void startActivityStreamUpdates() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time activity data
                    List<Map<String, Object>> activities = new ArrayList<>();
                    
                    for (int i = 0; i < 3; i++) {
                        activities.add(Map.of(
                                "id", "activity-" + System.currentTimeMillis() + "-" + i,
                                "type", getRandomActivityType(),
                                "description", getRandomActivityDescription(),
                                "userId", "user-" + random.nextInt(100),
                                "username", "User" + random.nextInt(100),
                                "timestamp", LocalDateTime.now().minusMinutes(random.nextInt(60)),
                                "entityType", getRandomEntityType(),
                                "entityId", "entity-" + random.nextInt(1000)
                        ));
                    }
                    
                    metrics.setRecentActivities(activities);
                    metrics.setLastUpdated(LocalDateTime.now());
                    
                    // Send real-time update via SSE
                    sseService.sendDashboardUpdate(tenantId, "activities", "activity-stream-update", activities);
                });
            } catch (Exception e) {
                log.error("Error updating activity stream", e);
            }
        }, 0, 15, TimeUnit.SECONDS);
    }

    /**
     * Start real-time alert monitoring.
     */
    private void startAlertMonitoring() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                tenantMetrics.forEach((tenantId, metrics) -> {
                    // Simulate real-time alert generation
                    List<Map<String, Object>> alerts = new ArrayList<>();
                    
                    // Generate random alerts based on conditions
                    if (random.nextDouble() < 0.3) { // 30% chance of new alert
                        alerts.add(Map.of(
                                "id", "alert-" + System.currentTimeMillis(),
                                "type", getRandomAlertType(),
                                "severity", getRandomSeverity(),
                                "message", getRandomAlertMessage(),
                                "timestamp", LocalDateTime.now(),
                                "acknowledged", false,
                                "entityType", getRandomEntityType(),
                                "entityId", "entity-" + random.nextInt(1000)
                        ));
                    }
                    
                    if (!alerts.isEmpty()) {
                        metrics.setAlerts(alerts);
                        metrics.setLastUpdated(LocalDateTime.now());
                        
                        // Send real-time update via SSE
                        sseService.sendDashboardUpdate(tenantId, "alerts", "alert-update", alerts);
                        
                        // Send notification for critical alerts
                        alerts.stream()
                                .filter(alert -> "CRITICAL".equals(alert.get("severity")))
                                .forEach(alert -> sendCriticalAlertNotification(tenantId, alert));
                    }
                });
            } catch (Exception e) {
                log.error("Error monitoring alerts", e);
            }
        }, 0, 25, TimeUnit.SECONDS);
    }

    /**
     * Send low stock alert.
     */
    private void sendLowStockAlert(String tenantId, int lowStockCount) {
        Map<String, Object> alert = Map.of(
                "type", "LOW_STOCK_ALERT",
                "message", "Low stock alert: " + lowStockCount + " items below threshold",
                "severity", "WARNING",
                "timestamp", System.currentTimeMillis()
        );
        
        sseService.sendStockAlert(tenantId, null, alert);
        notificationService.sendTenantNotification(tenantId, "stock-alert", alert);
    }

    /**
     * Send high order volume alert.
     */
    private void sendHighOrderVolumeAlert(String tenantId, int pendingOrders) {
        Map<String, Object> alert = Map.of(
                "type", "HIGH_ORDER_VOLUME",
                "message", "High order volume: " + pendingOrders + " pending orders",
                "severity", "INFO",
                "timestamp", System.currentTimeMillis()
        );
        
        sseService.sendOrderUpdate(tenantId, alert);
        notificationService.sendTenantNotification(tenantId, "order-alert", alert);
    }

    /**
     * Send performance alert.
     */
    private void sendPerformanceAlert(String tenantId, double errorRate) {
        Map<String, Object> alert = Map.of(
                "type", "PERFORMANCE_ALERT",
                "message", "Performance issue detected: Error rate " + String.format("%.2f", errorRate) + "%",
                "severity", "WARNING",
                "timestamp", System.currentTimeMillis()
        );
        
        sseService.sendToTenant(tenantId, "performance-alert", alert);
        notificationService.sendTenantNotification(tenantId, "performance-alert", alert);
    }

    /**
     * Send critical alert notification.
     */
    private void sendCriticalAlertNotification(String tenantId, Map<String, Object> alert) {
        notificationService.sendTenantNotification(tenantId, "critical-alert", Map.of(
                "type", "CRITICAL_ALERT",
                "alert", alert,
                "timestamp", System.currentTimeMillis()
        ));
    }

    // Helper methods for random data generation
    private String getRandomActivityType() {
        String[] types = {"CREATE", "UPDATE", "DELETE", "VIEW", "EXPORT", "IMPORT"};
        return types[random.nextInt(types.length)];
    }

    private String getRandomActivityDescription() {
        String[] descriptions = {
                "Created new product", "Updated inventory levels", "Processed order",
                "Generated report", "Exported data", "Imported products"
        };
        return descriptions[random.nextInt(descriptions.length)];
    }

    private String getRandomEntityType() {
        String[] types = {"PRODUCT", "INVENTORY", "ORDER", "CUSTOMER", "SUPPLIER"};
        return types[random.nextInt(types.length)];
    }

    private String getRandomAlertType() {
        String[] types = {"LOW_STOCK", "HIGH_DEMAND", "SYSTEM_ERROR", "PERFORMANCE_ISSUE", "SECURITY_ALERT"};
        return types[random.nextInt(types.length)];
    }

    private String getRandomSeverity() {
        String[] severities = {"INFO", "WARNING", "ERROR", "CRITICAL"};
        return severities[random.nextInt(severities.length)];
    }

    private String getRandomAlertMessage() {
        String[] messages = {
                "Low stock detected for multiple items",
                "System performance degradation detected",
                "High demand for popular products",
                "Database connection timeout",
                "Cache memory usage high"
        };
        return messages[random.nextInt(messages.length)];
    }

    /**
     * Get dashboard connection statistics.
     */
    public Map<String, Object> getDashboardStats() {
        try {
            // Get real data from database - aggregate across all tenants
            long totalProducts = productRepository.count();
            long totalWarehouses = 1; // Simplified for now
            
            // For tenant-specific metrics, we need to aggregate across all tenants
            // This is a simplified approach - in production you'd want proper tenant aggregation
            BigDecimal totalStockValue = BigDecimal.ZERO;
            long totalLowStockItems = 0;
            long totalPendingOrders = 0;
            
            // Get all unique tenant IDs from products
            List<String> tenantIds = productRepository.findAll().stream()
                    .map(product -> product.getTenantId())
                    .distinct()
                    .toList();
            
            for (String tenantId : tenantIds) {
                try {
                    totalStockValue = totalStockValue.add(stockItemRepository.calculateTotalInventoryValue(tenantId));
                    totalLowStockItems += stockItemRepository.countLowStockProducts(tenantId);
                    totalPendingOrders += salesOrderRepository.findByStatusAndTenantId(com.inventory.sales.domain.entity.SalesOrder.SalesOrderStatus.DRAFT, tenantId).size();
                } catch (Exception e) {
                    log.warn("Error getting metrics for tenant: {}", tenantId, e);
                }
            }
            
            // For now, assume 1 active user per tenant (this would come from user service)
            int activeUsers = tenantIds.size();
            
            return Map.of(
                    "activeDashboards", dashboardDataCache.size(),
                    "totalMetrics", tenantMetrics.size(),
                    "lastUpdate", LocalDateTime.now(),
                    "timestamp", System.currentTimeMillis(),
                    // Add actual dashboard metrics from database
                    "totalProducts", totalProducts,
                    "activeWarehouses", totalWarehouses,
                    "stockValue", totalStockValue.longValue(),
                    "lowStockItems", totalLowStockItems,
                    "activeUsers", activeUsers,
                    "pendingOrders", totalPendingOrders
            );
        } catch (Exception e) {
            log.error("Error getting dashboard stats from database", e);
            // Fallback to basic stats
            return Map.of(
                    "activeDashboards", dashboardDataCache.size(),
                    "totalMetrics", tenantMetrics.size(),
                    "lastUpdate", LocalDateTime.now(),
                    "timestamp", System.currentTimeMillis(),
                    "totalProducts", 0,
                    "activeWarehouses", 0,
                    "stockValue", 0,
                    "lowStockItems", 0,
                    "activeUsers", 0,
                    "pendingOrders", 0
            );
        }
    }

    /**
     * Force refresh dashboard data for a tenant.
     */
    public void refreshDashboardData(String tenantId) {
        DashboardMetrics metrics = tenantMetrics.get(tenantId);
        if (metrics != null) {
            metrics.setLastUpdated(LocalDateTime.now());
            
            // Send refresh notification
            sseService.sendToTenant(tenantId, "dashboard-refresh", Map.of(
                    "type", "DASHBOARD_REFRESH",
                    "tenantId", tenantId,
                    "timestamp", System.currentTimeMillis()
            ));
            
            log.info("Forced dashboard refresh for tenant: {}", tenantId);
        }
    }
}


