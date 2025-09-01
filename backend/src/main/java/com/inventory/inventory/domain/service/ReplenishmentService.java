package com.inventory.inventory.domain.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.entity.StockMovement.MovementType;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for managing stock replenishment.
 * Handles automatic reorder point calculations, demand forecasting, and replenishment suggestions.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReplenishmentService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryPostingService inventoryPostingService;

    /**
     * Calculates the optimal reorder point for a product based on demand patterns.
     */
    public BigDecimal calculateReorderPoint(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            String tenantId
    ) {
        log.info("Calculating reorder point for product: {} at warehouse: {} location: {}", 
                productId, warehouseId, locationId);

        // Get historical demand data
        List<StockMovement> movements = stockMovementRepository
                .findByProductAndLocationInDateRange(
                        productId, warehouseId, locationId,
                        LocalDateTime.now().minusDays(90), LocalDateTime.now(),
                        tenantId
                );

        // Calculate average daily demand
        BigDecimal totalDemand = movements.stream()
                .filter(m -> m.getMovementType().name().equals("ISSUE"))
                .map(StockMovement::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageDailyDemand = totalDemand.divide(BigDecimal.valueOf(90), 4, BigDecimal.ROUND_HALF_UP);

        // Calculate lead time (assume 7 days for now - in production this would come from supplier data)
        int leadTimeDays = 7;

        // Calculate safety stock (assume 2 days of demand)
        BigDecimal safetyStock = averageDailyDemand.multiply(BigDecimal.valueOf(2));

        // Reorder point = (Average Daily Demand × Lead Time) + Safety Stock
        BigDecimal reorderPoint = averageDailyDemand
                .multiply(BigDecimal.valueOf(leadTimeDays))
                .add(safetyStock);

        log.info("Reorder point calculated: {} (avg daily demand: {}, lead time: {} days, safety stock: {})", 
                reorderPoint, averageDailyDemand, leadTimeDays, safetyStock);

        return reorderPoint.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Calculates the optimal order quantity using Economic Order Quantity (EOQ) formula.
     */
    public BigDecimal calculateEconomicOrderQuantity(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            String tenantId
    ) {
        log.info("Calculating EOQ for product: {} at warehouse: {} location: {}", 
                productId, warehouseId, locationId);

        // Get product information
        StockItem stockItem = stockItemRepository
                .findByProductIdAndWarehouseIdAndLocationIdAndTenantId(
                        productId, warehouseId, locationId, tenantId)
                .orElseThrow(() -> new BusinessException("Stock item not found"));

        Product product = stockItem.getProduct();

        // Get annual demand
        BigDecimal annualDemand = getAnnualDemand(productId, warehouseId, locationId, tenantId);

        // Get ordering cost (assume $50 per order - in production this would be configurable)
        BigDecimal orderingCost = BigDecimal.valueOf(50);

        // Get holding cost per unit per year (assume 20% of unit cost)
        BigDecimal unitCost = stockItem.getUnitCost() != null ? stockItem.getUnitCost() : BigDecimal.valueOf(10);
        BigDecimal holdingCostPerUnit = unitCost.multiply(BigDecimal.valueOf(0.20));

        // EOQ = sqrt((2 × Annual Demand × Ordering Cost) / Holding Cost per Unit)
        BigDecimal eoq = BigDecimal.valueOf(2)
                .multiply(annualDemand)
                .multiply(orderingCost)
                .divide(holdingCostPerUnit, 4, BigDecimal.ROUND_HALF_UP);

        BigDecimal eoqSqrt = BigDecimal.valueOf(Math.sqrt(eoq.doubleValue()));

        log.info("EOQ calculated: {} (annual demand: {}, ordering cost: {}, holding cost per unit: {})", 
                eoqSqrt, annualDemand, orderingCost, holdingCostPerUnit);

        return eoqSqrt.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Identifies stock items that need replenishment.
     */
    public List<StockItem> findItemsNeedingReplenishment(String tenantId) {
        log.info("Finding items needing replenishment for tenant: {}", tenantId);

        List<StockItem> lowStockItems = stockItemRepository.findLowStockItems(tenantId);
        List<StockItem> itemsNeedingReplenishment = lowStockItems.stream()
                .filter(item -> needsReplenishment(item))
                .toList();

        log.info("Found {} items needing replenishment out of {} low stock items", 
                itemsNeedingReplenishment.size(), lowStockItems.size());

        return itemsNeedingReplenishment;
    }

    /**
     * Generates replenishment suggestions for a specific stock item.
     */
    public ReplenishmentSuggestion generateReplenishmentSuggestion(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            String tenantId
    ) {
        log.info("Generating replenishment suggestion for product: {} at warehouse: {} location: {}", 
                productId, warehouseId, locationId);

        StockItem stockItem = stockItemRepository
                .findByProductIdAndWarehouseIdAndLocationIdAndTenantId(
                        productId, warehouseId, locationId, tenantId)
                .orElseThrow(() -> new BusinessException("Stock item not found"));

        // Calculate reorder point and EOQ
        BigDecimal reorderPoint = calculateReorderPoint(productId, warehouseId, locationId, tenantId);
        BigDecimal economicOrderQuantity = calculateEconomicOrderQuantity(productId, warehouseId, locationId, tenantId);

        // Determine if replenishment is needed
        boolean needsReplenishment = stockItem.getQuantity().compareTo(reorderPoint) <= 0;

        // Calculate suggested order quantity
        BigDecimal suggestedQuantity = needsReplenishment ? economicOrderQuantity : BigDecimal.ZERO;

        // Get supplier information (simplified - in production this would come from product-supplier relationships)
        Supplier suggestedSupplier = getSuggestedSupplier(stockItem.getProduct());

        ReplenishmentSuggestion suggestion = new ReplenishmentSuggestion(
                stockItem,
                needsReplenishment,
                reorderPoint,
                economicOrderQuantity,
                suggestedQuantity,
                suggestedSupplier,
                LocalDate.now().plusDays(7) // Suggested order date
        );

        log.info("Replenishment suggestion generated: needs replenishment: {}, suggested quantity: {}", 
                needsReplenishment, suggestedQuantity);

        return suggestion;
    }

    /**
     * Processes automatic replenishment for items below reorder point.
     */
    @Transactional
    public void processAutomaticReplenishment(String tenantId) {
        log.info("Processing automatic replenishment for tenant: {}", tenantId);

        List<StockItem> itemsNeedingReplenishment = findItemsNeedingReplenishment(tenantId);

        for (StockItem item : itemsNeedingReplenishment) {
            try {
                processReplenishmentForItem(item, tenantId);
            } catch (Exception e) {
                log.error("Failed to process replenishment for item: {}", item.getId(), e);
            }
        }

        log.info("Automatic replenishment processing completed for {} items", itemsNeedingReplenishment.size());
    }

    /**
     * Manually triggers replenishment for a specific item.
     */
    @Transactional
    public void triggerManualReplenishment(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            String reason,
            String tenantId
    ) {
        log.info("Triggering manual replenishment: {} for product {} at warehouse {} location {}", 
                quantity, productId, warehouseId, locationId);

        // Create a replenishment movement
        inventoryPostingService.postMovement(
                productId, warehouseId, locationId,
                MovementType.GOODS_RECEIPT, quantity,
                "MANUAL_REPLENISHMENT", "MANUAL", null,
                reason, tenantId
        );

        log.info("Manual replenishment triggered successfully: {} {}", quantity, reason);
    }

    // Private helper methods

    private BigDecimal getAnnualDemand(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            String tenantId
    ) {
        // Get demand from the last 12 months
        List<StockMovement> movements = stockMovementRepository
                .findByProductAndLocationInDateRange(
                        productId, warehouseId, locationId,
                        LocalDateTime.now().minusDays(365), LocalDateTime.now(),
                        tenantId
                );

        return movements.stream()
                .filter(m -> m.getMovementType().name().equals("ISSUE"))
                .map(StockMovement::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean needsReplenishment(StockItem stockItem) {
        // Check if current quantity is at or below reorder point
        // For now, use a simple threshold - in production this would be configurable
        BigDecimal reorderThreshold = BigDecimal.valueOf(10); // Default threshold
        
        return stockItem.getQuantity().compareTo(reorderThreshold) <= 0;
    }

    private Supplier getSuggestedSupplier(Product product) {
        // Simplified supplier selection - in production this would consider:
        // - Product-supplier relationships
        // - Supplier performance
        // - Pricing
        // - Lead times
        // - Minimum order quantities
        
        // For now, return null
        return null;
    }

    private void processReplenishmentForItem(StockItem stockItem, String tenantId) {
        log.debug("Processing replenishment for item: {}", stockItem.getId());

        // Generate suggestion
        ReplenishmentSuggestion suggestion = generateReplenishmentSuggestion(
                stockItem.getProduct().getId(),
                stockItem.getWarehouse().getId(),
                stockItem.getLocation().getId(),
                tenantId
        );

        if (suggestion.needsReplenishment()) {
            // In a real implementation, this would:
            // 1. Create a purchase requisition
            // 2. Send notification to procurement team
            // 3. Update replenishment status
            
            log.info("Replenishment needed for item: {} - suggested quantity: {}", 
                    stockItem.getId(), suggestion.suggestedQuantity());
        }
    }

    // Record for replenishment suggestions
    public record ReplenishmentSuggestion(
            StockItem stockItem,
            boolean needsReplenishment,
            BigDecimal reorderPoint,
            BigDecimal economicOrderQuantity,
            BigDecimal suggestedQuantity,
            Supplier suggestedSupplier,
            LocalDate suggestedOrderDate
    ) {}
}
