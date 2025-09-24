package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Inventory item entity representing stock items in warehouses
 */
@Entity
@Table(name = "stock_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryItem extends BaseEntity {
    

    
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    
    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;
    
    @Column(name = "location_id")
    private UUID locationId;
    
    @Column(name = "lot_no")
    private String lotNumber;
    
    @Column(name = "serial_no")
    private String serialNumber;
    
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    
    @Column(name = "qty_on_hand", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantityOnHand;
    
    @Column(name = "qty_reserved", precision = 15, scale = 3)
    private BigDecimal quantityCommitted;
    
    @Column(name = "qty_available", precision = 15, scale = 3)
    private BigDecimal quantityAvailable;
    
    @Column(name = "qty_allocated", precision = 15, scale = 3)
    private BigDecimal qtyAllocated;
    
    @Column(name = "unit_cost", precision = 19, scale = 4)
    private BigDecimal unitCost;
    
    @Column(name = "total_cost", precision = 19, scale = 4)
    private BigDecimal totalValue;
    
    @Column(name = "last_movement_at")
    private LocalDateTime lastMovementAt;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InventoryStatus status;
    
    @PrePersist
    @PreUpdate
    public void calculateValues() {
        if (quantityOnHand != null && unitCost != null) {
            totalValue = quantityOnHand.multiply(unitCost);
        }
        
        if (quantityOnHand != null && quantityCommitted != null) {
            quantityAvailable = quantityOnHand.subtract(quantityCommitted);
        }
    }
    
    public enum InventoryStatus {
        ACTIVE, INACTIVE, QUARANTINED, EXPIRED, DAMAGED
    }
}
