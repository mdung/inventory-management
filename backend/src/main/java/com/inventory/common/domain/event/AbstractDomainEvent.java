package com.inventory.common.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base class for domain events that provides common functionality.
 */
@Getter
@NoArgsConstructor
public abstract class AbstractDomainEvent implements DomainEvent {

    private UUID eventId;
    private LocalDateTime occurredAt;
    private String tenantId;
    private String eventType;
    private String eventVersion;

    protected AbstractDomainEvent(String tenantId) {
        this.eventId = UUID.randomUUID();
        this.occurredAt = LocalDateTime.now();
        this.tenantId = tenantId;
        this.eventType = this.getClass().getSimpleName();
        this.eventVersion = "1.0";
    }

    protected AbstractDomainEvent(String tenantId, String eventVersion) {
        this(tenantId);
        this.eventVersion = eventVersion;
    }
}
