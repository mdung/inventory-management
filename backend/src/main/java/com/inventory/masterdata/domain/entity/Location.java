package com.inventory.masterdata.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "locations", indexes = {
    @Index(name = "idx_locations_tenant_code", columnList = "tenant_id, code"),
    @Index(name = "idx_locations_warehouse", columnList = "warehouse_id"),
    @Index(name = "idx_locations_parent", columnList = "parent_location_id")
})
@SQLDelete(sql = "UPDATE locations SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Location extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "code", nullable = false, length = 50)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_location_id")
    private Location parentLocation;

    @OneToMany(mappedBy = "parentLocation", fetch = FetchType.LAZY)
    private Set<Location> subLocations = new HashSet<>();

    @Column(name = "location_type", length = 50)
    private String locationType;

    @Column(name = "aisle", length = 20)
    private String aisle;

    @Column(name = "rack", length = 20)
    private String rack;

    @Column(name = "level", length = 20)
    private String level;

    @Column(name = "position", length = 20)
    private String position;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_pickable", nullable = false)
    private Boolean isPickable;

    @Column(name = "is_storage", nullable = false)
    private Boolean isStorage;

    @Column(name = "capacity", precision = 15, scale = 3)
    private java.math.BigDecimal capacity;

    @Column(name = "capacity_unit", length = 20)
    private String capacityUnit;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Version
    private Long version;

    // Business methods
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    public boolean isPickable() {
        return Boolean.TRUE.equals(isPickable);
    }

    public boolean isStorage() {
        return Boolean.TRUE.equals(isStorage);
    }

    public boolean hasParent() {
        return parentLocation != null;
    }

    public boolean hasSubLocations() {
        return !subLocations.isEmpty();
    }

    public String getFullLocationCode() {
        StringBuilder fullCode = new StringBuilder();
        if (warehouse != null) {
            fullCode.append(warehouse.getCode()).append("-");
        }
        if (aisle != null) {
            fullCode.append(aisle);
        }
        if (rack != null) {
            fullCode.append("-").append(rack);
        }
        if (level != null) {
            fullCode.append("-").append(level);
        }
        if (position != null) {
            fullCode.append("-").append(position);
        }
        return fullCode.toString();
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (isPickable == null) {
            isPickable = true;
        }
        if (isStorage == null) {
            isStorage = true;
        }
        if (sortOrder == null) {
            sortOrder = 0;
        }
    }
}
