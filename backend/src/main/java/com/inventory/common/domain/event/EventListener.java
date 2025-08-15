package com.inventory.common.domain.event;

/**
 * Interface for handling domain events.
 * 
 * @param <T> the type of domain event this listener can handle
 */
public interface EventListener<T extends DomainEvent> {

    /**
     * Handle a domain event.
     * 
     * @param event the domain event to handle
     */
    void handle(T event);

    /**
     * Get the event type this listener can handle.
     * 
     * @return the event type class
     */
    Class<T> getEventType();
}
