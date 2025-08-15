package com.inventory.common.domain.event;

/**
 * Interface for publishing domain events.
 * Implementations can handle synchronous or asynchronous event publishing.
 */
public interface EventPublisher {

    /**
     * Publish a domain event.
     * 
     * @param event the domain event to publish
     */
    void publish(DomainEvent event);

    /**
     * Publish multiple domain events.
     * 
     * @param events the domain events to publish
     */
    void publishAll(Iterable<DomainEvent> events);
}
