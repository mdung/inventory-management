package com.inventory.inventory.infrastructure.event;

import com.inventory.inventory.domain.event.LowStockEvent;
import com.inventory.common.domain.event.EventListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Event listener for low stock events.
 * Handles low stock alerts and can trigger notifications or other actions.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LowStockEventListener implements EventListener<LowStockEvent> {

    @Override
    public void handle(LowStockEvent event) {
        log.warn("Low stock alert for product {} (SKU: {}) at warehouse {} location {}. " +
                "Current quantity: {}, Reorder point: {}", 
                event.getProductName(), 
                event.getProductSku(), 
                event.getWarehouseId(), 
                event.getLocationId(),
                event.getCurrentQuantity(),
                event.getReorderPoint());
        
        // TODO: Implement notification service calls
        // TODO: Send email alerts to warehouse managers
        // TODO: Create replenishment suggestions
        // TODO: Update dashboard metrics
    }

    @Override
    public Class<LowStockEvent> getEventType() {
        return LowStockEvent.class;
    }
}
