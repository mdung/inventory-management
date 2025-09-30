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
import com.vladmihalcea.hibernate.type.basic.PostgreSQLEnumType;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_movements", indexes = {
    @Index(name = "idx_stock_movements_tenant_product", columnList = "tenant_id, product_id"),
    @Index(name = "idx_stock_movements_to_warehouse", columnList = "to_warehouse_id"),
    @Index(name = "idx_stock_movements_movement_date", columnList = "movement_date"),
    @Index(name = "idx_stock_movements_reference", columnList = "reference_type, reference_id"),
    @Index(name = "idx_stock_movements_lot", columnList = "lot_number"),
    @Index(name = "idx_stock_movements_serial", columnList = "serial_number")
})
@SQLDelete(sql = "UPDATE stock_movements SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class StockMovement extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_location_id")
    private Location fromLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_location_id")
    private Location toLocation;

    @Enumerated(EnumType.STRING)
// Map to Postgres enum without Vlad's library:
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)            // Hibernate 6 native
    @Column(name = "movement_type", columnDefinition = "movement_type")
    private MovementType movementType;

    @Column(name = "quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "total_cost", precision = 15, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime movementDate;

    @Column(name = "lot_number", length = 100)
    private String lotNumber;

    @Column(name = "serial_number", length = 100)
    private String serialNumber;

    @Column(name = "expiry_date")
    private java.time.LocalDate expiryDate;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(name = "reference_id")
    private UUID referenceId;

    @Column(name = "reference_line_id")
    private UUID referenceLineId;

    @Column(name = "reason_code", length = 50)
    private String reasonCode;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "is_posted", nullable = false)
    private Boolean isPosted;

    @Column(name = "posted_at")
    private LocalDateTime postedAt;

    // Additional getter methods for compatibility
    public UUID getProductId() {
        return product != null ? product.getId() : null;
    }

    public UUID getWarehouseId() {
        return warehouse != null ? warehouse.getId() : null;
    }

    public UUID getLocationId() {
        return toLocation != null ? toLocation.getId() : null;
    }

    public BigDecimal getQuantityBefore() {
        return quantity;
    }

    public BigDecimal getQuantityAfter() {
        return quantity;
    }

    public String getReference() {
        return referenceType + ":" + referenceId;
    }

    @Version
    private Long version;

    // Business methods
    public boolean isPosted() {
        return Boolean.TRUE.equals(isPosted);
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

    public boolean isInbound() {
        return movementType.isInbound();
    }

    public boolean isOutbound() {
        return movementType.isOutbound();
    }

    public boolean isTransfer() {
        return movementType.isTransfer();
    }

    public boolean isAdjustment() {
        return movementType.isAdjustment();
    }

    public void updateTotalCost() {
        if (unitCost != null && quantity != null) {
            this.totalCost = unitCost.multiply(quantity);
        }
    }

    public void markAsPosted() {
        this.isPosted = true;
        this.postedAt = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (isPosted == null) {
            isPosted = false;
        }
        if (movementDate == null) {
            movementDate = LocalDateTime.now();
        }
        updateTotalCost();
    }

    public enum MovementType {
        // Inbound movements
        GOODS_RECEIPT(true, false, false, false),
        PURCHASE_RETURN(true, false, false, false),
        STOCK_ADJUSTMENT_IN(true, false, false, true),
        TRANSFER_IN(true, false, false, false),

        // Outbound movements
        SALES_ORDER(false, true, false, false),
        SALES_RETURN(false, true, false, false),
        STOCK_ADJUSTMENT_OUT(false, true, false, true),
        TRANSFER_OUT(false, true, false, false),

        // Transfer movements
        INTERNAL_TRANSFER(false, false, true, false),
        LOCATION_TRANSFER(false, false, true, false),

        // Other
        CYCLE_COUNT(false, false, false, true),
        STOCKTAKE(false, false, false, true);

        private final boolean inbound;
        private final boolean outbound;
        private final boolean transfer;
        private final boolean adjustment;

        MovementType(boolean inbound, boolean outbound, boolean transfer, boolean adjustment) {
            this.inbound = inbound;
            this.outbound = outbound;
            this.transfer = transfer;
            this.adjustment = adjustment;
        }

        public boolean isInbound() { return inbound; }
        public boolean isOutbound() { return outbound; }
        public boolean isTransfer() { return transfer; }
        public boolean isAdjustment() { return adjustment; }
    }
}
