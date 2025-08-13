package com.inventory.masterdata.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_products_tenant_sku", columnList = "tenant_id, sku"),
    @Index(name = "idx_products_tenant_barcode", columnList = "tenant_id, barcode"),
    @Index(name = "idx_products_tenant_name", columnList = "tenant_id, name"),
    @Index(name = "idx_products_category", columnList = "category_id"),
    @Index(name = "idx_products_brand", columnList = "brand_id")
})
@SQLDelete(sql = "UPDATE products SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Product extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "sku", nullable = false, length = 100)
    private String sku;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private ProductCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private ProductBrand brand;

    @Column(name = "unit_of_measure", nullable = false, length = 20)
    private String unitOfMeasure;

    @Column(name = "barcode", length = 100)
    private String barcode;

    @Enumerated(EnumType.STRING)
    @Column(name = "costing_method", nullable = false)
    private CostingMethod costingMethod;

    @Column(name = "track_lots", nullable = false)
    private Boolean trackLots;

    @Column(name = "track_serials", nullable = false)
    private Boolean trackSerials;

    @Column(name = "track_expiry", nullable = false)
    private Boolean trackExpiry;

    @Column(name = "min_stock_level", precision = 15, scale = 3)
    private BigDecimal minStockLevel;

    @Column(name = "max_stock_level", precision = 15, scale = 3)
    private BigDecimal maxStockLevel;

    @Column(name = "reorder_point", precision = 15, scale = 3)
    private BigDecimal reorderPoint;

    @Column(name = "reorder_quantity", precision = 15, scale = 3)
    private BigDecimal reorderQuantity;

    @Column(name = "standard_cost", precision = 15, scale = 2)
    private BigDecimal standardCost;

    @Column(name = "selling_price", precision = 15, scale = 2)
    private BigDecimal sellingPrice;

    @Column(name = "weight", precision = 10, scale = 3)
    private BigDecimal weight;

    @Column(name = "dimensions", length = 100)
    private String dimensions;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_kit", nullable = false)
    private Boolean isKit;

    @Column(name = "kit_components", columnDefinition = "jsonb")
    private String kitComponents;

    @Column(name = "attributes", columnDefinition = "jsonb")
    private String attributes;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isKit() {
        return Boolean.TRUE.equals(isKit);
    }

    public boolean tracksLots() {
        return Boolean.TRUE.equals(trackLots);
    }

    public boolean tracksSerials() {
        return Boolean.TRUE.equals(trackSerials);
    }

    public boolean tracksExpiry() {
        return Boolean.TRUE.equals(trackExpiry);
    }

    public boolean needsReorder() {
        return minStockLevel != null && reorderPoint != null;
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (isKit == null) {
            isKit = false;
        }
        if (trackLots == null) {
            trackLots = false;
        }
        if (trackSerials == null) {
            trackSerials = false;
        }
        if (trackExpiry == null) {
            trackExpiry = false;
        }
    }

    public enum CostingMethod {
        FIFO, MOVING_AVERAGE, STANDARD
    }
}
