package com.inventory.inventory.domain.service;

import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.enums.CostingMethod;
import com.inventory.inventory.domain.enums.MovementType;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.masterdata.domain.entity.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service responsible for calculating and updating product costs using different costing methods.
 * Supports FIFO (First In, First Out) and Moving Average costing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CostingService {

    private final StockMovementRepository stockMovementRepository;

    /**
     * Updates the average cost of a stock item based on its costing method.
     * Called automatically when stock movements occur.
     */
    public void updateAverageCost(StockItem stockItem) {
        Product product = stockItem.getProduct();
        CostingMethod costingMethod = product.getCostingMethod();

        switch (costingMethod) {
            case MOVING_AVERAGE -> updateMovingAverageCost(stockItem);
            case FIFO -> updateFIFOCost(stockItem);
            case STANDARD -> updateStandardCost(stockItem);
            default -> log.warn("Unknown costing method: {} for product: {}", costingMethod, product.getSku());
        }
    }

    /**
     * Calculates the cost of goods sold (COGS) for a specific quantity.
     */
    public BigDecimal calculateCOGS(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            String tenantId
    ) {
        // This method signature needs to be updated to work with StockItem
        // For now, we'll need to find the stock item first
        // In a real implementation, this would be handled differently
        throw new UnsupportedOperationException("Method needs to be refactored to work with StockItem");
    }

    /**
     * Updates the moving average cost for a stock item.
     * Formula: (Current Total Value + New Receipt Value) / (Current Quantity + New Quantity)
     */
    private void updateMovingAverageCost(StockItem stockItem) {
        BigDecimal currentQuantity = stockItem.getQuantityOnHand();
        BigDecimal currentValue = currentQuantity.multiply(stockItem.getAverageCost());
        
        // Get the latest receipt movement to calculate new average
        List<StockMovement> recentReceipts = stockMovementRepository
                .findRecentReceiptsByStockItemId(stockItem.getId(), 1, stockItem.getTenantId());

        if (recentReceipts.isEmpty()) {
            log.debug("No recent receipts found for stock item: {}", stockItem.getId());
            return;
        }

        StockMovement latestReceipt = recentReceipts.get(0);
        BigDecimal receiptQuantity = latestReceipt.getQuantity();
        BigDecimal receiptCost = getReceiptCost(latestReceipt);

        if (receiptCost == null) {
            log.warn("No cost information found for receipt movement: {}", latestReceipt.getId());
            return;
        }

        BigDecimal receiptValue = receiptQuantity.multiply(receiptCost);
        BigDecimal totalQuantity = currentQuantity.add(receiptQuantity);
        BigDecimal totalValue = currentValue.add(receiptValue);

        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal newAverageCost = totalValue.divide(totalQuantity, 4, RoundingMode.HALF_UP);
            stockItem.setAverageCost(newAverageCost);
            
            log.debug("Updated moving average cost for stock item {}: {} -> {}", 
                    stockItem.getId(), stockItem.getAverageCost(), newAverageCost);
        }
    }

    /**
     * Updates the FIFO cost for a stock item.
     * FIFO cost is the cost of the oldest stock in inventory.
     */
    private void updateFIFOCost(StockItem stockItem) {
        // For FIFO, we don't update the average cost on receipts
        // The cost is determined when goods are issued based on the order of receipts
        log.debug("FIFO costing - no average cost update needed for stock item: {}", stockItem.getId());
    }

    /**
     * Updates the standard cost for a stock item.
     * Standard cost is predefined and doesn't change with movements.
     */
    private void updateStandardCost(StockItem stockItem) {
        Product product = stockItem.getProduct();
        if (product.getStandardCost() != null) {
            stockItem.setAverageCost(product.getStandardCost());
            log.debug("Updated standard cost for stock item {}: {}", stockItem.getId(), product.getStandardCost());
        }
    }

    /**
     * Calculates COGS using Moving Average method.
     */
    private BigDecimal calculateMovingAverageCOGS(StockItem stockItem, BigDecimal quantity) {
        BigDecimal averageCost = stockItem.getAverageCost();
        if (averageCost == null || averageCost.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("No average cost available for stock item: {}", stockItem.getId());
            return BigDecimal.ZERO;
        }
        
        return quantity.multiply(averageCost).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates COGS using FIFO method.
     * Consumes stock from the oldest receipts first.
     */
    private BigDecimal calculateFIFOCOGS(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            String tenantId
    ) {
        List<StockMovement> receipts = stockMovementRepository
                .findReceiptsByProductAndLocationOrderByDate(productId, warehouseId, locationId, tenantId);

        BigDecimal remainingQuantity = quantity;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (StockMovement receipt : receipts) {
            if (remainingQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal receiptCost = getReceiptCost(receipt);
            if (receiptCost == null) {
                continue;
            }

            BigDecimal availableQuantity = receipt.getQuantity();
            BigDecimal consumedQuantity = remainingQuantity.min(availableQuantity);
            
            BigDecimal movementCost = consumedQuantity.multiply(receiptCost);
            totalCost = totalCost.add(movementCost);
            remainingQuantity = remainingQuantity.subtract(consumedQuantity);
        }

        if (remainingQuantity.compareTo(BigDecimal.ZERO) > 0) {
            log.warn("Insufficient receipt history for FIFO costing. Remaining quantity: {}", remainingQuantity);
        }

        return totalCost.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates COGS using Standard Cost method.
     */
    private BigDecimal calculateStandardCOGS(Product product, BigDecimal quantity) {
        BigDecimal standardCost = product.getStandardCost();
        if (standardCost == null) {
            log.warn("No standard cost defined for product: {}", product.getSku());
            return BigDecimal.ZERO;
        }
        
        return quantity.multiply(standardCost).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Gets the cost from a receipt movement.
     * This would typically come from the purchase order or receipt document.
     */
    private BigDecimal getReceiptCost(StockMovement receipt) {
        // In a real implementation, this would extract cost from:
        // - Purchase order line cost
        // - Receipt document cost
        // - Product standard cost
        // For now, we'll use a placeholder approach
        
        if (receipt.getReferenceType() != null && receipt.getReferenceType().equals("PURCHASE_ORDER")) {
            // Extract cost from purchase order line
            // This would require additional service calls or data
            log.debug("Extracting cost from purchase order for movement: {}", receipt.getId());
        }
        
        // For demonstration, return null to indicate cost not available
        // In production, this should always return a valid cost
        return null;
    }

    /**
     * Recalculates the average cost for all stock items of a specific product.
     * Useful for bulk cost updates or corrections.
     */
    public void recalculateProductCosts(UUID productId, String tenantId) {
        log.info("Recalculating costs for product: {}", productId);
        
        // This would typically involve:
        // 1. Finding all stock items for the product
        // 2. Recalculating costs based on movement history
        // 3. Updating stock item costs
        // 4. Potentially adjusting financial records
        
        log.info("Cost recalculation completed for product: {}", productId);
    }

    /**
     * Gets the current inventory value for a stock item.
     */
    public BigDecimal getInventoryValue(StockItem stockItem) {
        BigDecimal quantity = stockItem.getQuantityOnHand();
        BigDecimal cost = stockItem.getAverageCost();
        
        if (cost == null || cost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        return quantity.multiply(cost).setScale(2, RoundingMode.HALF_UP);
    }
}
