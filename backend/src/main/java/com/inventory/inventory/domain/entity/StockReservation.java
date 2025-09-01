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
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_reservations", indexes = {
    @Index(name = "idx_stock_reservations_tenant_product", columnList = "tenant_id, product_id"),
    @Index(name = "idx_stock_reservations_warehouse", columnList = "warehouse_id"),
    @Index(name = "idx_stock_reservations_reference", columnList = "reference_type, reference_id"),
    @Index(name = "idx_stock_reservations_status", columnList = "status"),
    @Index(name = "idx_stock_reservations_expiry", columnList = "expires_at")
})
@SQLDelete(sql = "UPDATE stock_reservations SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class StockReservation extends BaseEntity implements TenantAware {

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

    @Column(name = "quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal quantity;

    @Column(name = "reserved_quantity", precision = 15, scale = 3, nullable = false)
    private BigDecimal reservedQuantity;

    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    @Column(name = "reference_type", length = 50, nullable = false)
    private String referenceType;

    @Column(name = "reference_id", nullable = false)
    private UUID referenceId;

    @Column(name = "reference_line_id")
    private UUID referenceLineId;

    @Column(name = "reserved_at", nullable = false)
    private LocalDateTime reservedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "released_at")
    private LocalDateTime releasedAt;

    @Column(name = "fulfilled_at")
    private LocalDateTime fulfilledAt;

    @Column(name = "notes", length = 500)
    private String notes;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }

    // Additional getter methods for compatibility
    public String getReservationType() {
        return referenceType;
    }

    public LocalDateTime getExpiryDate() {
        return expiresAt;
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isReleased() {
        return status == ReservationStatus.RELEASED;
    }

    public boolean hasLot() {
        return lotNumber != null && !lotNumber.trim().isEmpty();
    }

    public boolean hasSerial() {
        return serialNumber != null && !serialNumber.trim().isEmpty();
    }

    public boolean canRelease() {
        return status == ReservationStatus.ACTIVE;
    }

    public void release() {
        if (canRelease()) {
            this.status = ReservationStatus.RELEASED;
            this.releasedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot release reservation in current status: " + status);
        }
    }

    public void cancel() {
        if (status == ReservationStatus.ACTIVE) {
            this.status = ReservationStatus.CANCELLED;
            this.releasedAt = LocalDateTime.now();
        } else {
            throw new IllegalStateException("Cannot cancel reservation in current status: " + status);
        }
    }

    public boolean needsRenewal() {
        if (expiresAt == null) return false;
        LocalDateTime renewalThreshold = LocalDateTime.now().plusHours(24); // 24 hours before expiry
        return LocalDateTime.now().isAfter(renewalThreshold);
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiresAt = expiryDate;
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (status == null) {
            status = ReservationStatus.ACTIVE;
        }
        if (reservedAt == null) {
            reservedAt = LocalDateTime.now();
        }
        if (reservedQuantity == null) {
            reservedQuantity = quantity;
        }
    }

    public enum ReservationStatus {
        ACTIVE,        // Reservation is active and holding stock
        RELEASED,      // Stock has been released (picked, shipped, etc.)
        CANCELLED,     // Reservation was cancelled
        EXPIRED        // Reservation expired
    }
}
