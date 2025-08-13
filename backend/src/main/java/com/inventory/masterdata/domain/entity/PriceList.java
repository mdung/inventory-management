package com.inventory.masterdata.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "price_lists", indexes = {
    @Index(name = "idx_price_lists_tenant_code", columnList = "tenant_id, code"),
    @Index(name = "idx_price_lists_tenant_name", columnList = "tenant_id, name")
})
@SQLDelete(sql = "UPDATE price_lists SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class PriceList extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Column(name = "price_list_type", length = 50)
    private String priceListType;

    @OneToMany(mappedBy = "priceList", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<ProductPrice> productPrices = new HashSet<>();

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isDefault() {
        return Boolean.TRUE.equals(isDefault);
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

    public boolean hasProductPrices() {
        return !productPrices.isEmpty();
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (isDefault == null) {
            isDefault = false;
        }
        if (currency == null) {
            currency = "USD";
        }
    }
}
