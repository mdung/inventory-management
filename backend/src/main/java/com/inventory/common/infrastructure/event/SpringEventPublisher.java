package com.inventory.common.infrastructure.event;

import com.inventory.common.domain.event.DomainEvent;
import com.inventory.common.domain.event.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Spring-based implementation of EventPublisher using ApplicationEventPublisher.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SpringEventPublisher implements EventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: {} with ID: {}", event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    public void publishAll(Iterable<DomainEvent> events) {
        events.forEach(this::publish);
    }
}
