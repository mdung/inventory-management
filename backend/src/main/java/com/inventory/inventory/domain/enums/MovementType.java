package com.inventory.inventory.domain.enums;

/**
 * Enum representing the types of stock movements in the inventory system.
 */
public enum MovementType {
    // Receipt movements (increase stock)
    RECEIPT("Receipt from supplier"),
    RETURN_FROM_CUSTOMER("Return from customer"),
    TRANSFER_IN("Transfer from another location"),
    ADJUSTMENT_POSITIVE("Positive adjustment"),
    
    // Issue movements (decrease stock)
    ISSUE("Issue to production/sales"),
    TRANSFER_OUT("Transfer to another location"),
    RETURN_TO_SUPPLIER("Return to supplier"),
    ADJUSTMENT_NEGATIVE("Negative adjustment"),
    
    // Reservation movements (affect available quantity)
    RESERVATION("Stock reservation"),
    RESERVATION_RELEASE("Release of reservation"),
    
    // Special movements
    CYCLE_COUNT("Cycle count adjustment"),
    STOCKTAKE("Stocktake adjustment"),
    REPLENISHMENT("Replenishment movement");

    private final String description;

    MovementType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this movement type increases stock quantity.
     */
    public boolean isReceipt() {
        return this == RECEIPT || 
               this == RETURN_FROM_CUSTOMER || 
               this == TRANSFER_IN || 
               this == ADJUSTMENT_POSITIVE;
    }

    /**
     * Check if this movement type decreases stock quantity.
     */
    public boolean isIssue() {
        return this == ISSUE || 
               this == TRANSFER_OUT || 
               this == RETURN_TO_SUPPLIER || 
               this == ADJUSTMENT_NEGATIVE;
    }

    /**
     * Check if this movement type affects stock quantity.
     */
    public boolean affectsQuantity() {
        return isReceipt() || isIssue();
    }

    /**
     * Check if this movement type is an adjustment.
     */
    public boolean isAdjustment() {
        return this == ADJUSTMENT_POSITIVE || this == ADJUSTMENT_NEGATIVE;
    }
}
