package com.inventory.purchasing.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import com.inventory.masterdata.domain.entity.Product;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "purchase_order_lines", indexes = {
    @Index(name = "idx_purchase_order_lines_po", columnList = "purchase_order_id"),
    @Index(name = "idx_purchase_order_lines_product", columnList = "product_id")
})
@SQLDelete(sql = "UPDATE purchase_order_lines SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class PurchaseOrderLine extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "ordered_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal orderedQuantity;

    @Column(name = "received_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal receivedQuantity;

    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", precision = 15, scale = 2)
    private BigDecimal lineTotal;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "lot_number", length = 100)
    private String lotNumber;

    @Column(name = "serial_number", length = 100)
    private String serialNumber;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isFullyReceived() {
        return receivedQuantity.compareTo(orderedQuantity) >= 0;
    }

    public boolean isPartiallyReceived() {
        return receivedQuantity.compareTo(BigDecimal.ZERO) > 0 && !isFullyReceived();
    }

    public boolean isNotReceived() {
        return receivedQuantity.compareTo(BigDecimal.ZERO) == 0;
    }

    public BigDecimal getRemainingQuantity() {
        return orderedQuantity.subtract(receivedQuantity);
    }

    public BigDecimal getQuantityReceived() {
        return receivedQuantity;
    }

    public BigDecimal getQuantity() {
        return orderedQuantity;
    }

    public void setQuantityReceived(BigDecimal quantityReceived) {
        this.receivedQuantity = quantityReceived;
    }

    // Custom builder method for quantity
    public static class PurchaseOrderLineBuilder<C extends PurchaseOrderLine, B extends PurchaseOrderLineBuilder<C, B>> {
        public B quantity(BigDecimal quantity) {
            this.orderedQuantity = quantity;
            return self();
        }

        protected B self() {
            return (B) this;
        }
    }

    public boolean canReceive() {
        return getRemainingQuantity().compareTo(BigDecimal.ZERO) > 0;
    }

    public void receiveQuantity(BigDecimal quantityToReceive) {
        if (canReceive()) {
            BigDecimal remaining = getRemainingQuantity();
            BigDecimal actualReceive = quantityToReceive.compareTo(remaining) > 0 ? remaining : quantityToReceive;
            this.receivedQuantity = this.receivedQuantity.add(actualReceive);
        } else {
            throw new IllegalStateException("Cannot receive more quantity than ordered");
        }
    }

    public void updateLineTotal() {
        if (unitPrice != null && orderedQuantity != null) {
            this.lineTotal = unitPrice.multiply(orderedQuantity);
        }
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

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (isActive == null) {
            isActive = true;
        }
        if (receivedQuantity == null) {
            receivedQuantity = BigDecimal.ZERO;
        }
        if (lineNumber == null) {
            lineNumber = 0;
        }
        updateLineTotal();
    }
}
