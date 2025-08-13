package com.inventory.inventory.domain.enums;

/**
 * Enum representing the status of stock items in the inventory system.
 */
public enum StockStatus {
    ACTIVE("Active - Available for transactions"),
    INACTIVE("Inactive - Not available for transactions"),
    QUARANTINE("Quarantine - Under investigation"),
    EXPIRED("Expired - Past expiry date"),
    DAMAGED("Damaged - Not suitable for sale"),
    RESERVED("Reserved - Allocated for specific purpose"),
    TRANSIT("In Transit - Moving between locations"),
    DISCONTINUED("Discontinued - No longer stocked");

    private final String description;

    StockStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this status allows stock transactions.
     */
    public boolean allowsTransactions() {
        return this == ACTIVE || this == RESERVED;
    }

    /**
     * Check if this status indicates stock is available for new transactions.
     */
    public boolean isAvailable() {
        return this == ACTIVE;
    }

    /**
     * Check if this status indicates stock is blocked from transactions.
     */
    public boolean isBlocked() {
        return this == INACTIVE || this == QUARANTINE || this == EXPIRED || this == DAMAGED;
    }
}
