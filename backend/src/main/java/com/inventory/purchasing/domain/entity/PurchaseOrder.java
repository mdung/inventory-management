package com.inventory.purchasing.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import com.inventory.masterdata.domain.entity.Supplier;
import com.inventory.masterdata.domain.entity.Warehouse;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "purchase_orders", indexes = {
    @Index(name = "idx_purchase_orders_tenant_number", columnList = "tenant_id, po_number"),
    @Index(name = "idx_purchase_orders_supplier", columnList = "supplier_id"),
    @Index(name = "idx_purchase_orders_status", columnList = "status"),
    @Index(name = "idx_purchase_orders_order_date", columnList = "order_date")
})
@SQLDelete(sql = "UPDATE purchase_orders SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class PurchaseOrder extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "po_number", nullable = false, length = 50)
    private String poNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PurchaseOrderStatus status;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "expected_delivery_date")
    private LocalDateTime expectedDeliveryDate;

    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    @Column(name = "delivery_warehouse_id")
    private UUID deliveryWarehouseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_warehouse_id", insertable = false, updatable = false)
    private Warehouse deliveryWarehouse;

    @Column(name = "subtotal", precision = 15, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "shipping_amount", precision = 15, scale = 2)
    private BigDecimal shippingAmount;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "total_quantity", precision = 15, scale = 3)
    private BigDecimal totalQuantity;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @Column(name = "payment_terms", length = 100)
    private String paymentTerms;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    // Business methods
    public String getOrderNumber() {
        return poNumber;
    }

    public Warehouse getWarehouse() {
        return deliveryWarehouse;
    }

    @OneToMany(mappedBy = "purchaseOrder", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PurchaseOrderLine> lines = new HashSet<>();

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isDraft() {
        return status == PurchaseOrderStatus.DRAFT;
    }

    public boolean isApproved() {
        return status == PurchaseOrderStatus.APPROVED;
    }

    public boolean isOrdered() {
        return status == PurchaseOrderStatus.ORDERED;
    }

    public boolean isPartiallyReceived() {
        return status == PurchaseOrderStatus.PARTIALLY_RECEIVED;
    }

    public boolean isFullyReceived() {
        return status == PurchaseOrderStatus.FULLY_RECEIVED;
    }

    public boolean isCancelled() {
        return status == PurchaseOrderStatus.CANCELLED;
    }

    public boolean canApprove() {
        return status == PurchaseOrderStatus.DRAFT;
    }

    public boolean canOrder() {
        return status == PurchaseOrderStatus.APPROVED;
    }

    public boolean canReceive() {
        return status == PurchaseOrderStatus.ORDERED || status == PurchaseOrderStatus.PARTIALLY_RECEIVED;
    }

    public boolean canCancel() {
        return status != PurchaseOrderStatus.CANCELLED && status != PurchaseOrderStatus.FULLY_RECEIVED;
    }

    public void approve(String approvedBy) {
        if (canApprove()) {
            this.status = PurchaseOrderStatus.APPROVED;
            this.approvedBy = approvedBy;
            this.approvedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot approve PO in current status: " + status);
        }
    }

    public void order() {
        if (canOrder()) {
            this.status = PurchaseOrderStatus.ORDERED;
        } else {
            throw new IllegalStateException("Cannot order PO in current status: " + status);
        }
    }

    public void cancel() {
        if (canCancel()) {
            this.status = PurchaseOrderStatus.CANCELLED;
        } else {
            throw new IllegalStateException("Cannot cancel PO in current status: " + status);
        }
    }

    public void updateStatus() {
        if (lines.isEmpty()) {
            this.status = PurchaseOrderStatus.DRAFT;
            return;
        }

        long totalLines = lines.size();
        long receivedLines = lines.stream()
                .filter(line -> line.getReceivedQuantity().compareTo(line.getOrderedQuantity()) >= 0)
                .count();

        if (receivedLines == 0) {
            this.status = PurchaseOrderStatus.ORDERED;
        } else if (receivedLines == totalLines) {
            this.status = PurchaseOrderStatus.FULLY_RECEIVED;
        } else {
            this.status = PurchaseOrderStatus.PARTIALLY_RECEIVED;
        }
    }

    public void calculateTotals() {
        this.subtotal = lines.stream()
                .map(line -> line.getLineTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalAmount = subtotal
                .add(taxAmount != null ? taxAmount : BigDecimal.ZERO)
                .add(shippingAmount != null ? shippingAmount : BigDecimal.ZERO)
                .subtract(discountAmount != null ? discountAmount : BigDecimal.ZERO);
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
        if (isActive == null) {
            isActive = true;
        }
        if (currency == null) {
            currency = "USD";
        }
        if (status == null) {
            status = PurchaseOrderStatus.DRAFT;
        }
        if (orderDate == null) {
            orderDate = LocalDateTime.now();
        }
        calculateTotals();
    }

    public enum PurchaseOrderStatus {
        DRAFT,                  // Initial draft state
        APPROVED,               // Approved by manager
        ORDERED,                // Sent to supplier
        PARTIALLY_RECEIVED,     // Some items received
        FULLY_RECEIVED,         // All items received
        CANCELLED               // Cancelled
    }
}
