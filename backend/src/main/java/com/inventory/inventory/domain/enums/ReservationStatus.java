package com.inventory.inventory.domain.enums;

/**
 * Enum representing the status of stock reservations.
 */
public enum ReservationStatus {
    ACTIVE("Active - Stock is reserved and unavailable"),
    FULFILLED("Fulfilled - Reservation has been converted to stock movement"),
    RELEASED("Released - Reservation has been cancelled and stock is available"),
    EXPIRED("Expired - Reservation has passed its expiry date"),
    CANCELLED("Cancelled - Reservation was manually cancelled");

    private final String description;

    ReservationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this status indicates the reservation is still active.
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * Check if this status indicates the reservation has been completed.
     */
    public boolean isCompleted() {
        return this == FULFILLED || this == RELEASED || this == EXPIRED || this == CANCELLED;
    }

    /**
     * Check if this status indicates the reservation can be modified.
     */
    public boolean canBeModified() {
        return this == ACTIVE;
    }
}
