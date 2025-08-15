package com.inventory.inventory.domain.service;

import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.enums.CostingMethod;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service responsible for calculating inventory costs using different costing methods.
 * Supports FIFO, LIFO, Moving Average, and Standard Cost methods.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CostingService {

    /**
     * Updates the average cost for a stock item based on its costing method.
     */
    public void updateAverageCost(StockItem stockItem) {
        if (stockItem.getProduct() == null) {
            log.warn("Cannot update cost for stock item without product: {}", stockItem.getId());
            return;
        }

        CostingMethod costingMethod = stockItem.getProduct().getCostingMethod();
        if (costingMethod == null) {
            costingMethod = CostingMethod.MOVING_AVERAGE; // Default to moving average
        }

        switch (costingMethod) {
            case MOVING_AVERAGE:
                updateMovingAverageCost(stockItem);
                break;
            case FIFO:
                updateFIFOCost(stockItem);
                break;
            case LIFO:
                updateLIFOCost(stockItem);
                break;
            case STANDARD:
                updateStandardCost(stockItem);
                break;
            default:
                log.warn("Unsupported costing method: {} for stock item: {}", costingMethod, stockItem.getId());
        }
    }

    /**
     * Updates the moving average cost for a stock item.
     */
    private void updateMovingAverageCost(StockItem stockItem) {
        // This is a simplified implementation
        // In a real system, you would calculate based on actual purchase costs
        if (stockItem.getProduct().getStandardCost() != null) {
            stockItem.setUnitCost(stockItem.getProduct().getStandardCost());
        }
    }

    /**
     * Updates the FIFO cost for a stock item.
     */
    private void updateFIFOCost(StockItem stockItem) {
        // FIFO implementation would track individual cost layers
        // For now, use standard cost as approximation
        if (stockItem.getProduct().getStandardCost() != null) {
            stockItem.setUnitCost(stockItem.getProduct().getStandardCost());
        }
    }

    /**
     * Updates the LIFO cost for a stock item.
     */
    private void updateLIFOCost(StockItem stockItem) {
        // LIFO implementation would track individual cost layers
        // For now, use standard cost as approximation
        if (stockItem.getProduct().getStandardCost() != null) {
            stockItem.setUnitCost(stockItem.getProduct().getStandardCost());
        }
    }

    /**
     * Updates the standard cost for a stock item.
     */
    private void updateStandardCost(StockItem stockItem) {
        if (stockItem.getProduct().getStandardCost() != null) {
            stockItem.setUnitCost(stockItem.getProduct().getStandardCost());
        }
    }

    /**
     * Calculates the total inventory value for a stock item.
     */
    public BigDecimal calculateInventoryValue(StockItem stockItem) {
        if (stockItem.getQuantity() == null || stockItem.getUnitCost() == null) {
            return BigDecimal.ZERO;
        }
        return stockItem.getQuantity()
                .multiply(stockItem.getUnitCost())
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates the weighted average cost for multiple stock items.
     */
    public BigDecimal calculateWeightedAverageCost(Iterable<StockItem> stockItems) {
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;

        for (StockItem item : stockItems) {
            if (item.getQuantity() != null && item.getUnitCost() != null) {
                BigDecimal itemValue = item.getQuantity().multiply(item.getUnitCost());
                totalValue = totalValue.add(itemValue);
                totalQuantity = totalQuantity.add(item.getQuantity());
            }
        }

        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            return totalValue.divide(totalQuantity, 2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
