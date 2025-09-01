package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import com.inventory.masterdata.domain.entity.Location;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "stock_items", indexes = {
    @Index(name = "idx_stock_items_tenant_product", columnList = "tenant_id, product_id"),
    @Index(name = "idx_stock_items_warehouse", columnList = "warehouse_id"),
    @Index(name = "idx_stock_items_location", columnList = "location_id"),
    @Index(name = "idx_stock_items_lot", columnList = "lot_number"),
    @Index(name = "idx_stock_items_serial", columnList = "serial_number"),
    @Index(name = "idx_stock_items_expiry", columnList = "expiry_date")
})
@SQLDelete(sql = "UPDATE stock_items SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class StockItem extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Column(name = "lot_number", length = 100)
    private String lotNumber;

    @Column(name = "serial_number", length = 100)
    private String serialNumber;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "reserved_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal reservedQuantity;

    @Column(name = "available_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal availableQuantity;

    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "total_value", precision = 15, scale = 2)
    private BigDecimal totalValue;

    @Column(name = "last_movement_date")
    private LocalDate lastMovementDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean hasLot() {
        return lotNumber != null && !lotNumber.trim().isEmpty();
    }

    public boolean hasSerial() {
        return serialNumber != null && !serialNumber.trim().isEmpty();
    }

    public boolean hasExpiry() {
        return expiryDate != null;
    }

    // Additional getter methods for compatibility
    public BigDecimal getQuantityOnHand() {
        return quantity;
    }

    public BigDecimal getQuantityReserved() {
        return reservedQuantity;
    }

    public String getStatus() {
        return isActive ? "ACTIVE" : "INACTIVE";
    }

    public boolean isExpired() {
        return hasExpiry() && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon(int daysThreshold) {
        if (!hasExpiry()) return false;
        LocalDate thresholdDate = LocalDate.now().plusDays(daysThreshold);
        return !expiryDate.isAfter(thresholdDate);
    }

    public BigDecimal getAvailableQuantity() {
        return quantity.subtract(reservedQuantity);
    }

    public void updateAvailableQuantity() {
        this.availableQuantity = getAvailableQuantity();
    }

    public void updateTotalValue() {
        if (unitCost != null && quantity != null) {
            this.totalValue = unitCost.multiply(quantity);
        }
    }

    public boolean canReserve(BigDecimal requestedQuantity) {
        return availableQuantity.compareTo(requestedQuantity) >= 0;
    }

    public void reserveQuantity(BigDecimal quantityToReserve) {
        if (canReserve(quantityToReserve)) {
            this.reservedQuantity = this.reservedQuantity.add(quantityToReserve);
            updateAvailableQuantity();
        } else {
            throw new IllegalStateException("Insufficient available quantity for reservation");
        }
    }

    public void releaseReservation(BigDecimal quantityToRelease) {
        if (this.reservedQuantity.compareTo(quantityToRelease) >= 0) {
            this.reservedQuantity = this.reservedQuantity.subtract(quantityToRelease);
            updateAvailableQuantity();
        } else {
            throw new IllegalStateException("Cannot release more than reserved quantity");
        }
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (isActive == null) {
            isActive = true;
        }
        if (reservedQuantity == null) {
            reservedQuantity = BigDecimal.ZERO;
        }
        updateAvailableQuantity();
        updateTotalValue();
    }
}
