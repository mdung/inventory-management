package com.inventory.sales.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import com.inventory.masterdata.domain.entity.Product;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "sales_order_lines", indexes = {
    @Index(name = "idx_sales_order_lines_so", columnList = "sales_order_id"),
    @Index(name = "idx_sales_order_lines_product", columnList = "product_id")
})
@SQLDelete(sql = "UPDATE sales_order_lines SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class SalesOrderLine extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id", nullable = false)
    private SalesOrder salesOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "ordered_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal orderedQuantity;

    @Column(name = "shipped_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal shippedQuantity;

    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "line_total", precision = 15, scale = 2)
    private BigDecimal lineTotal;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount;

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

    public boolean isFullyShipped() {
        return shippedQuantity.compareTo(orderedQuantity) >= 0;
    }

    public boolean isPartiallyShipped() {
        return shippedQuantity.compareTo(BigDecimal.ZERO) > 0 && !isFullyShipped();
    }

    public boolean isNotShipped() {
        return shippedQuantity.compareTo(BigDecimal.ZERO) == 0;
    }

    public BigDecimal getRemainingQuantity() {
        return orderedQuantity.subtract(shippedQuantity);
    }

    public boolean canShip() {
        return getRemainingQuantity().compareTo(BigDecimal.ZERO) > 0;
    }

    public void shipQuantity(BigDecimal quantityToShip) {
        if (canShip()) {
            BigDecimal remaining = getRemainingQuantity();
            BigDecimal actualShip = quantityToShip.compareTo(remaining) > 0 ? remaining : quantityToShip;
            this.shippedQuantity = this.shippedQuantity.add(actualShip);
        } else {
            throw new IllegalStateException("Cannot ship more quantity than ordered");
        }
    }

    public void updateLineTotal() {
        if (unitPrice != null && orderedQuantity != null) {
            this.lineTotal = unitPrice.multiply(orderedQuantity);
            
            // Apply discount if present
            if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
                this.discountAmount = this.lineTotal.multiply(discountPercentage.divide(BigDecimal.valueOf(100)));
                this.lineTotal = this.lineTotal.subtract(this.discountAmount);
            } else if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
                this.lineTotal = this.lineTotal.subtract(this.discountAmount);
            }
        }
    }

    public BigDecimal getNetUnitPrice() {
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            return unitPrice.multiply(BigDecimal.ONE.subtract(discountPercentage.divide(BigDecimal.valueOf(100))));
        }
        return unitPrice;
    }

    // Alias method for compatibility
    public BigDecimal getQuantity() {
        return orderedQuantity;
    }

    // Additional getter method for compatibility
    public BigDecimal getQuantityShipped() {
        return shippedQuantity;
    }

    public void setQuantityShipped(BigDecimal quantityShipped) {
        this.shippedQuantity = quantityShipped;
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (isActive == null) {
            isActive = true;
        }
        if (shippedQuantity == null) {
            shippedQuantity = BigDecimal.ZERO;
        }
        if (lineNumber == null) {
            lineNumber = 0;
        }
        updateLineTotal();
    }

    // Custom builder class for compatibility
    public static class SalesOrderLineBuilder<C extends SalesOrderLine, B extends SalesOrderLineBuilder<C, B>> {
        // Custom builder method for quantity
        public B quantity(BigDecimal quantity) {
            this.orderedQuantity = quantity;
            return self();
        }

        protected B self() {
            return (B) this;
        }
    }
}
