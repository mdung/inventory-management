package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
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
    
    @Column(name = "lot_number")
    private String lotNumber;
    
    @Column(name = "serial_number")
    private String serialNumber;
    
    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;
    
    @Column(name = "manufacturing_date")
    private LocalDateTime manufacturingDate;
    
    @Column(name = "quantity_on_hand", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantityOnHand;
    
    @Column(name = "quantity_committed", precision = 15, scale = 3)
    private BigDecimal quantityCommitted;
    
    @Column(name = "quantity_available", precision = 15, scale = 3)
    private BigDecimal quantityAvailable;
    
    @Column(name = "reorder_point", precision = 15, scale = 3)
    private BigDecimal reorderPoint;
    
    @Column(name = "max_stock_level", precision = 15, scale = 3)
    private BigDecimal maxStockLevel;
    
    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost;
    
    @Column(name = "total_value", precision = 15, scale = 2)
    private BigDecimal totalValue;
    
    @Column(name = "last_count_date")
    private LocalDateTime lastCountDate;
    
    @Column(name = "next_count_date")
    private LocalDateTime nextCountDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private InventoryStatus status;
    
    @Column(name = "notes")
    private String notes;
    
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
