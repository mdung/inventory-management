package com.inventory.inventory.domain.enums;

/**
 * Enum representing the types of stock reservations.
 */
public enum ReservationType {
    SALES_ORDER("Sales Order - Reserved for customer order"),
    PRODUCTION_ORDER("Production Order - Reserved for manufacturing"),
    TRANSFER_ORDER("Transfer Order - Reserved for location transfer"),
    CYCLE_COUNT("Cycle Count - Reserved for counting process"),
    STOCKTAKE("Stocktake - Reserved for inventory audit"),
    QUARANTINE("Quarantine - Reserved for quality inspection"),
    DEMO("Demo - Reserved for demonstration purposes"),
    INTERNAL_USE("Internal Use - Reserved for internal consumption");

    private final String description;

    ReservationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this reservation type is for customer-facing operations.
     */
    public boolean isCustomerFacing() {
        return this == SALES_ORDER || this == DEMO;
    }

    /**
     * Check if this reservation type is for internal operations.
     */
    public boolean isInternal() {
        return this == PRODUCTION_ORDER || this == TRANSFER_ORDER || this == INTERNAL_USE;
    }

    /**
     * Check if this reservation type is for audit/quality operations.
     */
    public boolean isAuditRelated() {
        return this == CYCLE_COUNT || this == STOCKTAKE || this == QUARANTINE;
    }

    /**
     * Check if this reservation type typically has a short duration.
     */
    public boolean isShortTerm() {
        return this == CYCLE_COUNT || this == STOCKTAKE || this == QUARANTINE;
    }

    /**
     * Check if this reservation type typically has a long duration.
     */
    public boolean isLongTerm() {
        return this == SALES_ORDER || this == PRODUCTION_ORDER || this == TRANSFER_ORDER;
    }
}
