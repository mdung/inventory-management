package com.inventory.common.domain.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base interface for all domain events in the system.
 * Domain events represent something that happened in the domain that other parts of the system might be interested in.
 */
public interface DomainEvent {

    /**
     * Get the unique identifier for this event.
     */
    UUID getEventId();

    /**
     * Get the timestamp when this event occurred.
     */
    LocalDateTime getOccurredAt();

    /**
     * Get the tenant ID associated with this event.
     */
    String getTenantId();

    /**
     * Get the type/category of this event.
     */
    String getEventType();

    /**
     * Get the version of this event schema.
     */
    String getEventVersion();
}
