package com.inventory.inventory.domain.event;

import com.inventory.common.domain.event.AbstractDomainEvent;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain event that represents a low stock alert.
 */
@Getter
public class LowStockEvent extends AbstractDomainEvent {

    private final UUID productId;
    private final UUID warehouseId;
    private final UUID locationId;
    private final BigDecimal currentQuantity;
    private final BigDecimal reorderPoint;
    private final String productName;
    private final String productSku;

    public LowStockEvent(
            String tenantId,
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal currentQuantity,
            BigDecimal reorderPoint,
            String productName,
            String productSku
    ) {
        super(tenantId);
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.locationId = locationId;
        this.currentQuantity = currentQuantity;
        this.reorderPoint = reorderPoint;
        this.productName = productName;
        this.productSku = productSku;
    }
}
