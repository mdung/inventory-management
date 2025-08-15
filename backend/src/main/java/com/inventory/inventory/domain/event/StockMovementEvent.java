package com.inventory.inventory.domain.event;

import com.inventory.common.domain.event.AbstractDomainEvent;
import com.inventory.inventory.domain.enums.MovementType;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain event that represents a stock movement.
 */
@Getter
public class StockMovementEvent extends AbstractDomainEvent {

    private final UUID productId;
    private final UUID warehouseId;
    private final UUID locationId;
    private final MovementType movementType;
    private final BigDecimal quantity;
    private final BigDecimal oldQuantity;
    private final BigDecimal newQuantity;
    private final String reference;
    private final String referenceType;
    private final UUID referenceId;
    private final String notes;

    public StockMovementEvent(
            String tenantId,
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            MovementType movementType,
            BigDecimal quantity,
            BigDecimal oldQuantity,
            BigDecimal newQuantity,
            String reference,
            String referenceType,
            UUID referenceId,
            String notes
    ) {
        super(tenantId);
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.locationId = locationId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.oldQuantity = oldQuantity;
        this.newQuantity = newQuantity;
        this.reference = reference;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.notes = notes;
    }
}
