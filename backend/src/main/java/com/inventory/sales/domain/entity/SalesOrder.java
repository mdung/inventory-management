package com.inventory.sales.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import com.inventory.masterdata.domain.entity.Customer;
import com.inventory.masterdata.domain.entity.Warehouse;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import com.inventory.sales.domain.converter.SalesOrderStatusConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "sales_orders", indexes = {
    @Index(name = "idx_sales_orders_tenant_number", columnList = "tenant_id, so_number"),
    @Index(name = "idx_sales_orders_customer", columnList = "customer_id"),
    @Index(name = "idx_sales_orders_status", columnList = "status"),
    @Index(name = "idx_sales_orders_order_date", columnList = "order_date")
})
@SQLDelete(sql = "UPDATE sales_orders SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class SalesOrder extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "so_number", nullable = false, length = 50)
    private String soNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SalesOrderStatus status;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "requested_delivery_date")
    private LocalDateTime requestedDeliveryDate;

    @Column(name = "promised_delivery_date")
    private LocalDateTime promisedDeliveryDate;

    @Column(name = "shipping_address", length = 500)
    private String shippingAddress;

    @Column(name = "billing_address", length = 500)
    private String billingAddress;

    @Column(name = "warehouse_id")
    private UUID warehouseId;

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

    @Column(name = "expected_ship_date")
    private LocalDateTime expectedShipDate;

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

    @OneToMany(mappedBy = "salesOrder", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SalesOrderLine> lines = new HashSet<>();

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isDraft() {
        return status == SalesOrderStatus.DRAFT;
    }

    public boolean isApproved() {
        return status == SalesOrderStatus.CONFIRMED;
    }

    public boolean isConfirmed() {
        return status == SalesOrderStatus.CONFIRMED;
    }

    public boolean isPartiallyShipped() {
        return status == SalesOrderStatus.PACKED || status == SalesOrderStatus.SHIPPED;
    }

    public boolean isFullyShipped() {
        return status == SalesOrderStatus.SHIPPED || status == SalesOrderStatus.DELIVERED;
    }

    public boolean isDelivered() {
        return status == SalesOrderStatus.DELIVERED;
    }

    public boolean isCancelled() {
        return status == SalesOrderStatus.CANCELLED;
    }

    public boolean canApprove() {
        return status == SalesOrderStatus.DRAFT;
    }

    public boolean canConfirm() {
        return status == SalesOrderStatus.DRAFT;
    }

    public boolean canShip() {
        return status == SalesOrderStatus.CONFIRMED || status == SalesOrderStatus.PACKED;
    }

    public boolean canCancel() {
        return status != SalesOrderStatus.CANCELLED && status != SalesOrderStatus.DELIVERED;
    }

    public void approve(String approvedBy) {
        if (canApprove()) {
            this.status = SalesOrderStatus.CONFIRMED;
            this.approvedBy = approvedBy;
            this.approvedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot approve SO in current status: " + status);
        }
    }

    public void confirm() {
        if (canConfirm()) {
            this.status = SalesOrderStatus.CONFIRMED;
        } else {
            throw new IllegalStateException("Cannot confirm SO in current status: " + status);
        }
    }

    public void cancel() {
        if (canCancel()) {
            this.status = SalesOrderStatus.CANCELLED;
        } else {
            throw new IllegalStateException("Cannot cancel SO in current status: " + status);
        }
    }

    public void updateStatus() {
        if (lines.isEmpty()) {
            this.status = SalesOrderStatus.DRAFT;
            return;
        }

        long totalLines = lines.size();
        long shippedLines = lines.stream()
                .filter(line -> line.getShippedQuantity().compareTo(line.getOrderedQuantity()) >= 0)
                .count();

        if (shippedLines == 0) {
            this.status = SalesOrderStatus.CONFIRMED;
        } else if (shippedLines == totalLines) {
            this.status = SalesOrderStatus.SHIPPED;
        } else {
            this.status = SalesOrderStatus.PACKED;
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

        this.totalQuantity = lines.stream()
                .map(line -> line.getOrderedQuantity())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Business methods for external access
    public String getOrderNumber() {
        return soNumber;
    }

    public Warehouse getWarehouse() {
        // This would need to be implemented if warehouse relationship exists
        return null;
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
            status = SalesOrderStatus.DRAFT;
        }
        if (orderDate == null) {
            orderDate = LocalDateTime.now();
        }
        calculateTotals();
    }

    public enum SalesOrderStatus {
        DRAFT,                  // Initial draft state
        CONFIRMED,              // Confirmed with customer
        ALLOCATED,              // Inventory allocated
        PICKING,                // Items being picked
        PICKED,                 // Items picked
        PACKING,                // Items being packed
        PACKED,                 // Items packed
        SHIPPED,                // Items shipped
        DELIVERED,              // Delivered to customer
        CANCELLED,              // Cancelled
        RETURNED                // Returned
    }
}
