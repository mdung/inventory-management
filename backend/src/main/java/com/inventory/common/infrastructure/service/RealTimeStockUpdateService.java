package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RealTimeStockUpdateService {
    
    private final RealTimeNotificationService notificationService;
    private final ServerSentEventsService sseService;
    
    private final Map<String, StockItem> stockItems = new ConcurrentHashMap<>();
    private final Map<String, List<StockAlert>> stockAlerts = new ConcurrentHashMap<>();
    private final Map<String, List<StockMovement>> stockMovements = new ConcurrentHashMap<>();
    private final Map<String, StockThreshold> stockThresholds = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    
    /**
     * Stock item with real-time tracking
     */
    public static class StockItem {
        private String id;
        private String tenantId;
        private String productId;
        private String warehouseId;
        private int currentQuantity;
        private int reservedQuantity;
        private int availableQuantity;
        private BigDecimal unitCost;
        private BigDecimal totalValue;
        private LocalDateTime lastUpdated;
        private String lastUpdatedBy;
        private StockStatus status;
        private List<String> alerts;
        
        public StockItem() {
            this.alerts = new ArrayList<>();
            this.lastUpdated = LocalDateTime.now();
        }
        
        public StockItem(String id, String tenantId, String productId, String warehouseId, int quantity, BigDecimal unitCost) {
            this();
            this.id = id;
            this.tenantId = tenantId;
            this.productId = productId;
            this.warehouseId = warehouseId;
            this.currentQuantity = quantity;
            this.unitCost = unitCost;
            this.totalValue = unitCost.multiply(BigDecimal.valueOf(quantity));
            this.availableQuantity = quantity - this.reservedQuantity;
            this.status = calculateStatus();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getWarehouseId() { return warehouseId; }
        public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
        public int getCurrentQuantity() { return currentQuantity; }
        public void setCurrentQuantity(int currentQuantity) { 
            this.currentQuantity = currentQuantity; 
            this.availableQuantity = currentQuantity - this.reservedQuantity;
            this.totalValue = this.unitCost.multiply(BigDecimal.valueOf(currentQuantity));
            this.status = calculateStatus();
        }
        public int getReservedQuantity() { return reservedQuantity; }
        public void setReservedQuantity(int reservedQuantity) { 
            this.reservedQuantity = reservedQuantity; 
            this.availableQuantity = this.currentQuantity - reservedQuantity;
        }
        public int getAvailableQuantity() { return availableQuantity; }
        public BigDecimal getUnitCost() { return unitCost; }
        public void setUnitCost(BigDecimal unitCost) { 
            this.unitCost = unitCost; 
            this.totalValue = unitCost.multiply(BigDecimal.valueOf(this.currentQuantity));
        }
        public BigDecimal getTotalValue() { return totalValue; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
        public String getLastUpdatedBy() { return lastUpdatedBy; }
        public void setLastUpdatedBy(String lastUpdatedBy) { this.lastUpdatedBy = lastUpdatedBy; }
        public StockStatus getStatus() { return status; }
        public List<String> getAlerts() { return alerts; }
        public void setAlerts(List<String> alerts) { this.alerts = alerts; }
        
        private StockStatus calculateStatus() {
            if (currentQuantity <= 0) return StockStatus.OUT_OF_STOCK;
            if (availableQuantity <= 0) return StockStatus.RESERVED;
            if (currentQuantity < 10) return StockStatus.LOW_STOCK;
            if (currentQuantity > 1000) return StockStatus.HIGH_STOCK;
            return StockStatus.NORMAL;
        }
    }
    
    /**
     * Stock alert for monitoring and notifications
     */
    public static class StockAlert {
        private String id;
        private String tenantId;
        private String stockItemId;
        private String productId;
        private String warehouseId;
        private AlertType type;
        private AlertSeverity severity;
        private String message;
        private LocalDateTime createdAt;
        private LocalDateTime acknowledgedAt;
        private String acknowledgedBy;
        private boolean isActive;
        
        public StockAlert() {}
        
        public StockAlert(String id, String tenantId, String stockItemId, String productId, 
                         String warehouseId, AlertType type, AlertSeverity severity, String message) {
            this.id = id;
            this.tenantId = tenantId;
            this.stockItemId = stockItemId;
            this.productId = productId;
            this.warehouseId = warehouseId;
            this.type = type;
            this.severity = severity;
            this.message = message;
            this.createdAt = LocalDateTime.now();
            this.isActive = true;
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getStockItemId() { return stockItemId; }
        public void setStockItemId(String stockItemId) { this.stockItemId = stockItemId; }
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getWarehouseId() { return warehouseId; }
        public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
        public AlertType getType() { return type; }
        public void setType(AlertType type) { this.type = type; }
        public AlertSeverity getSeverity() { return severity; }
        public void setSeverity(AlertSeverity severity) { this.severity = severity; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
        public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
        public String getAcknowledgedBy() { return acknowledgedBy; }
        public void setAcknowledgedBy(String acknowledgedBy) { this.acknowledgedBy = acknowledgedBy; }
        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
    }
    
    /**
     * Stock movement tracking
     */
    public static class StockMovement {
        private String id;
        private String tenantId;
        private String stockItemId;
        private String productId;
        private String warehouseId;
        private MovementType type;
        private int quantity;
        private BigDecimal unitCost;
        private BigDecimal totalCost;
        private String referenceId;
        private String referenceType;
        private String performedBy;
        private LocalDateTime performedAt;
        private String notes;
        
        public StockMovement() {}
        
        public StockMovement(String id, String tenantId, String stockItemId, String productId, 
                           String warehouseId, MovementType type, int quantity, BigDecimal unitCost, 
                           String referenceId, String referenceType, String performedBy) {
            this.id = id;
            this.tenantId = tenantId;
            this.stockItemId = stockItemId;
            this.productId = productId;
            this.warehouseId = warehouseId;
            this.type = type;
            this.quantity = quantity;
            this.unitCost = unitCost;
            this.totalCost = unitCost.multiply(BigDecimal.valueOf(quantity));
            this.referenceId = referenceId;
            this.referenceType = referenceType;
            this.performedBy = performedBy;
            this.performedAt = LocalDateTime.now();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getStockItemId() { return stockItemId; }
        public void setStockItemId(String stockItemId) { this.stockItemId = stockItemId; }
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getWarehouseId() { return warehouseId; }
        public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
        public MovementType getType() { return type; }
        public void setType(MovementType type) { this.type = type; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { 
            this.quantity = quantity; 
            this.totalCost = this.unitCost.multiply(BigDecimal.valueOf(quantity));
        }
        public BigDecimal getUnitCost() { return unitCost; }
        public void setUnitCost(BigDecimal unitCost) { 
            this.unitCost = unitCost; 
            this.totalCost = unitCost.multiply(BigDecimal.valueOf(this.quantity));
        }
        public BigDecimal getTotalCost() { return totalCost; }
        public String getReferenceId() { return referenceId; }
        public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
        public String getReferenceType() { return referenceType; }
        public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
        public String getPerformedBy() { return performedBy; }
        public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
        public LocalDateTime getPerformedAt() { return performedAt; }
        public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }
    
    /**
     * Stock threshold configuration
     */
    public static class StockThreshold {
        private String id;
        private String tenantId;
        private String productId;
        private String warehouseId;
        private int minThreshold;
        private int maxThreshold;
        private int reorderPoint;
        private int reorderQuantity;
        private boolean isActive;
        private LocalDateTime lastUpdated;
        
        public StockThreshold() {}
        
        public StockThreshold(String id, String tenantId, String productId, String warehouseId, 
                            int minThreshold, int maxThreshold, int reorderPoint, int reorderQuantity) {
            this.id = id;
            this.tenantId = tenantId;
            this.productId = productId;
            this.warehouseId = warehouseId;
            this.minThreshold = minThreshold;
            this.maxThreshold = maxThreshold;
            this.reorderPoint = reorderPoint;
            this.reorderQuantity = reorderQuantity;
            this.isActive = true;
            this.lastUpdated = LocalDateTime.now();
        }
        
        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public String getProductId() { return productId; }
        public void setProductId(String productId) { this.productId = productId; }
        public String getWarehouseId() { return warehouseId; }
        public void setWarehouseId(String warehouseId) { this.warehouseId = warehouseId; }
        public int getMinThreshold() { return minThreshold; }
        public void setMinThreshold(int minThreshold) { this.minThreshold = minThreshold; }
        public int getMaxThreshold() { return maxThreshold; }
        public void setMaxThreshold(int maxThreshold) { this.maxThreshold = maxThreshold; }
        public int getReorderPoint() { return reorderPoint; }
        public void setReorderPoint(int reorderPoint) { this.reorderPoint = reorderPoint; }
        public int getReorderQuantity() { return reorderQuantity; }
        public void setReorderQuantity(int reorderQuantity) { this.reorderQuantity = reorderQuantity; }
        public boolean isActive() { return isActive; }
        public void setActive(boolean active) { isActive = active; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    }
    
    // Enums
    public enum StockStatus { NORMAL, LOW_STOCK, OUT_OF_STOCK, RESERVED, HIGH_STOCK }
    public enum AlertType { LOW_STOCK, OUT_OF_STOCK, HIGH_STOCK, THRESHOLD_BREACH, MOVEMENT_ALERT }
    public enum AlertSeverity { INFO, WARNING, CRITICAL, EMERGENCY }
    public enum MovementType { INBOUND, OUTBOUND, TRANSFER, ADJUSTMENT, RESERVATION, RELEASE }
    
    /**
     * Initialize real-time stock monitoring
     */
    public void initializeStockMonitoring() {
        log.info("Initializing real-time stock monitoring");
        
        // Start stock level monitoring
        scheduler.scheduleAtFixedRate(this::monitorStockLevels, 0, 30, TimeUnit.SECONDS);
        
        // Start movement tracking
        scheduler.scheduleAtFixedRate(this::trackStockMovements, 0, 60, TimeUnit.SECONDS);
        
        // Start alert processing
        scheduler.scheduleAtFixedRate(this::processStockAlerts, 0, 15, TimeUnit.SECONDS);
    }
    
    /**
     * Update stock quantity in real-time
     */
    public StockItem updateStockQuantity(String tenantId, String stockItemId, int newQuantity, 
                                       String updatedBy, String notes) {
        StockItem stockItem = stockItems.get(stockItemId);
        if (stockItem == null) {
            log.warn("Stock item not found: {}", stockItemId);
            return null;
        }
        
        int oldQuantity = stockItem.getCurrentQuantity();
        int quantityChange = newQuantity - oldQuantity;
        
        // Update stock item
        stockItem.setCurrentQuantity(newQuantity);
        stockItem.setLastUpdated(LocalDateTime.now());
        stockItem.setLastUpdatedBy(updatedBy);
        
        // Record movement
        MovementType movementType = quantityChange > 0 ? MovementType.INBOUND : MovementType.OUTBOUND;
        String movementId = UUID.randomUUID().toString();
        StockMovement movement = new StockMovement(movementId, tenantId, stockItemId, 
                                                 stockItem.getProductId(), stockItem.getWarehouseId(),
                                                 movementType, Math.abs(quantityChange), stockItem.getUnitCost(),
                                                 stockItemId, "STOCK_UPDATE", updatedBy);
        movement.setNotes(notes);
        
        // Store movement
        stockMovements.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(movement);
        
        // Check thresholds and generate alerts
        checkStockThresholds(stockItem);
        
        // Send real-time updates
        sendStockUpdateNotification(tenantId, stockItem, movement);
        
        // Broadcast SSE update
        sseService.sendToTenant(tenantId, "stock-update", Map.of(
                "stockItemId", stockItemId,
                "productId", stockItem.getProductId(),
                "warehouseId", stockItem.getWarehouseId(),
                "oldQuantity", oldQuantity,
                "newQuantity", newQuantity,
                "quantityChange", quantityChange,
                "updatedBy", updatedBy,
                "timestamp", LocalDateTime.now(),
                "status", stockItem.getStatus().name()
        ));
        
        log.info("Stock updated: {} - Quantity: {} -> {} (Change: {})", 
                stockItemId, oldQuantity, newQuantity, quantityChange);
        
        return stockItem;
    }
    
    /**
     * Reserve stock quantity
     */
    public boolean reserveStock(String tenantId, String stockItemId, int quantity, String reservedBy) {
        StockItem stockItem = stockItems.get(stockItemId);
        if (stockItem == null || stockItem.getAvailableQuantity() < quantity) {
            log.warn("Cannot reserve stock: {} - Available: {}", stockItemId, 
                    stockItem != null ? stockItem.getAvailableQuantity() : 0);
            return false;
        }
        
        int oldReserved = stockItem.getReservedQuantity();
        stockItem.setReservedQuantity(oldReserved + quantity);
        stockItem.setLastUpdated(LocalDateTime.now());
        stockItem.setLastUpdatedBy(reservedBy);
        
        // Record movement
        String movementId = UUID.randomUUID().toString();
        StockMovement movement = new StockMovement(movementId, tenantId, stockItemId, 
                                                 stockItem.getProductId(), stockItem.getWarehouseId(),
                                                 MovementType.RESERVATION, quantity, stockItem.getUnitCost(),
                                                 stockItemId, "STOCK_RESERVATION", reservedBy);
        
        stockMovements.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(movement);
        
        // Send real-time updates
        sseService.sendToTenant(tenantId, "stock-reservation", Map.of(
                "stockItemId", stockItemId,
                "productId", stockItem.getProductId(),
                "warehouseId", stockItem.getWarehouseId(),
                "reservedQuantity", quantity,
                "totalReserved", stockItem.getReservedQuantity(),
                "availableQuantity", stockItem.getAvailableQuantity(),
                "reservedBy", reservedBy,
                "timestamp", LocalDateTime.now()
        ));
        
        log.info("Stock reserved: {} - Quantity: {} by {}", stockItemId, quantity, reservedBy);
        return true;
    }
    
    /**
     * Release reserved stock
     */
    public boolean releaseStock(String tenantId, String stockItemId, int quantity, String releasedBy) {
        StockItem stockItem = stockItems.get(stockItemId);
        if (stockItem == null || stockItem.getReservedQuantity() < quantity) {
            log.warn("Cannot release stock: {} - Reserved: {}", stockItemId, 
                    stockItem != null ? stockItem.getReservedQuantity() : 0);
            return false;
        }
        
        int oldReserved = stockItem.getReservedQuantity();
        stockItem.setReservedQuantity(oldReserved - quantity);
        stockItem.setLastUpdated(LocalDateTime.now());
        stockItem.setLastUpdatedBy(releasedBy);
        
        // Record movement
        String movementId = UUID.randomUUID().toString();
        StockMovement movement = new StockMovement(movementId, tenantId, stockItemId, 
                                                 stockItem.getProductId(), stockItem.getWarehouseId(),
                                                 MovementType.RELEASE, quantity, stockItem.getUnitCost(),
                                                 stockItemId, "STOCK_RELEASE", releasedBy);
        
        stockMovements.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(movement);
        
        // Send real-time updates
        sseService.sendToTenant(tenantId, "stock-release", Map.of(
                "stockItemId", stockItemId,
                "productId", stockItem.getProductId(),
                "warehouseId", stockItem.getWarehouseId(),
                "releasedQuantity", quantity,
                "totalReserved", stockItem.getReservedQuantity(),
                "availableQuantity", stockItem.getAvailableQuantity(),
                "releasedBy", releasedBy,
                "timestamp", LocalDateTime.now()
        ));
        
        log.info("Stock released: {} - Quantity: {} by {}", stockItemId, quantity, releasedBy);
        return true;
    }
    
    /**
     * Get real-time stock status
     */
    public Map<String, Object> getRealTimeStockStatus(String tenantId) {
        List<StockItem> items = stockItems.values().stream()
                .filter(item -> item.getTenantId().equals(tenantId))
                .collect(Collectors.toList());
        
        Map<String, Object> status = new HashMap<>();
        status.put("totalItems", items.size());
        status.put("totalValue", items.stream()
                .map(StockItem::getTotalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        status.put("totalQuantity", items.stream()
                .mapToInt(StockItem::getCurrentQuantity)
                .sum());
        status.put("totalReserved", items.stream()
                .mapToInt(StockItem::getReservedQuantity)
                .sum());
        status.put("totalAvailable", items.stream()
                .mapToInt(StockItem::getAvailableQuantity)
                .sum());
        
        // Status breakdown
        Map<StockStatus, Long> statusBreakdown = items.stream()
                .collect(Collectors.groupingBy(StockItem::getStatus, Collectors.counting()));
        status.put("statusBreakdown", statusBreakdown);
        
        // Recent movements
        List<StockMovement> recentMovements = stockMovements.getOrDefault(tenantId, new ArrayList<>())
                .stream()
                .sorted((a, b) -> b.getPerformedAt().compareTo(a.getPerformedAt()))
                .limit(10)
                .collect(Collectors.toList());
        status.put("recentMovements", recentMovements);
        
        // Active alerts
        List<StockAlert> activeAlerts = stockAlerts.getOrDefault(tenantId, new ArrayList<>())
                .stream()
                .filter(StockAlert::isActive)
                .collect(Collectors.toList());
        status.put("activeAlerts", activeAlerts);
        
        return status;
    }
    
    // Private methods
    private void monitorStockLevels() {
        stockItems.values().forEach(stockItem -> {
            StockThreshold threshold = stockThresholds.get(stockItem.getProductId() + "_" + stockItem.getWarehouseId());
            if (threshold != null && threshold.isActive()) {
                checkStockThresholds(stockItem);
            }
        });
    }
    
    private void checkStockThresholds(StockItem stockItem) {
        // Implementation for threshold checking
        log.debug("Checking thresholds for stock item: {}", stockItem.getId());
    }
    
    private void trackStockMovements() {
        log.debug("Tracking stock movements...");
    }
    
    private void processStockAlerts() {
        log.debug("Processing stock alerts...");
    }
    
    private void sendStockUpdateNotification(String tenantId, StockItem stockItem, StockMovement movement) {
        sseService.sendToTenant(tenantId, "stock-update", Map.of(
                "stockItemId", stockItem.getId(),
                "productId", stockItem.getProductId(),
                "warehouseId", stockItem.getWarehouseId(),
                "movementType", movement.getType().name(),
                "quantity", movement.getQuantity(),
                "performedBy", movement.getPerformedBy(),
                "timestamp", movement.getPerformedAt()
        ));
    }
    
    /**
     * Cleanup resources
     */
    public void cleanup() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}
