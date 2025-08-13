package com.inventory.masterdata.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_prices", indexes = {
    @Index(name = "idx_product_prices_tenant_product", columnList = "tenant_id, product_id"),
    @Index(name = "idx_product_prices_price_list", columnList = "price_list_id"),
    @Index(name = "idx_product_prices_valid_from", columnList = "valid_from"),
    @Index(name = "idx_product_prices_valid_to", columnList = "valid_to")
})
@SQLDelete(sql = "UPDATE product_prices SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class ProductPrice extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "price_list_id", nullable = false)
    private PriceList priceList;

    @Column(name = "unit_price", precision = 15, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Column(name = "minimum_quantity", precision = 15, scale = 3)
    private BigDecimal minimumQuantity;

    @Column(name = "maximum_quantity", precision = 15, scale = 3)
    private BigDecimal maximumQuantity;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "notes", length = 500)
    private String notes;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        if (validFrom != null && now.isBefore(validFrom)) {
            return false;
        }
        if (validTo != null && now.isAfter(validTo)) {
            return false;
        }
        return true;
    }

    public BigDecimal getDiscountedPrice() {
        if (discountPercentage != null && discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
            return unitPrice.multiply(BigDecimal.ONE.subtract(discountPercentage.divide(BigDecimal.valueOf(100))));
        }
        return unitPrice;
    }

    public boolean hasQuantityBreak() {
        return minimumQuantity != null || maximumQuantity != null;
    }

    public boolean isQuantityInRange(BigDecimal quantity) {
        if (minimumQuantity != null && quantity.compareTo(minimumQuantity) < 0) {
            return false;
        }
        if (maximumQuantity != null && quantity.compareTo(maximumQuantity) > 0) {
            return false;
        }
        return true;
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (currency == null) {
            currency = "USD";
        }
    }
}
