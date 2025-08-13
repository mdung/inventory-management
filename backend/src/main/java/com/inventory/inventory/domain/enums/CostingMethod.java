package com.inventory.inventory.domain.enums;

/**
 * Enum representing the costing methods used for inventory valuation.
 */
public enum CostingMethod {
    FIFO("First In, First Out - Oldest stock is consumed first"),
    MOVING_AVERAGE("Moving Average - Cost is recalculated with each receipt"),
    STANDARD("Standard Cost - Fixed cost that doesn't change"),
    LIFO("Last In, First Out - Newest stock is consumed first"),
    WEIGHTED_AVERAGE("Weighted Average - Periodic average cost calculation");

    private final String description;

    CostingMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this costing method updates costs on receipts.
     */
    public boolean updatesOnReceipt() {
        return this == MOVING_AVERAGE || this == WEIGHTED_AVERAGE;
    }

    /**
     * Check if this costing method requires cost history tracking.
     */
    public boolean requiresCostHistory() {
        return this == FIFO || this == LIFO;
    }

    /**
     * Check if this costing method is suitable for high-volume, low-value items.
     */
    public boolean isSuitableForHighVolume() {
        return this == MOVING_AVERAGE || this == STANDARD;
    }

    /**
     * Check if this costing method is suitable for low-volume, high-value items.
     */
    public boolean isSuitableForLowVolume() {
        return this == FIFO || this == LIFO;
    }
}
