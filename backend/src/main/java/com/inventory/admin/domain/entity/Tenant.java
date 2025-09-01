package com.inventory.admin.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.annotation.SQLDelete;
import com.inventory.common.domain.annotation.Where;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tenants", indexes = {
    @Index(name = "idx_tenants_code", columnList = "code"),
    @Index(name = "idx_tenants_status", columnList = "status")
})
@SQLDelete(sql = "UPDATE tenants SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Tenant extends BaseEntity {

    @NotBlank
    @Size(max = 50)
    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TenantStatus status;

    @Column(name = "subscription_plan")
    private String subscriptionPlan;

    @Column(name = "subscription_expires_at")
    private LocalDateTime subscriptionExpiresAt;

    @Column(name = "max_users")
    private Integer maxUsers;

    @Column(name = "max_warehouses")
    private Integer maxWarehouses;

    @Column(name = "features_enabled", columnDefinition = "jsonb")
    private String featuresEnabled;

    @Column(name = "settings", columnDefinition = "jsonb")
    private String settings;

    @Version
    @Column(name = "version")
    private Long version;

    // Business methods
    public boolean isActive() {
        return status == TenantStatus.ACTIVE;
    }

    public boolean isSubscriptionExpired() {
        return subscriptionExpiresAt != null && LocalDateTime.now().isAfter(subscriptionExpiresAt);
    }

    public boolean canAddUser() {
        return maxUsers == null || maxUsers > 0; // TODO: Implement user count check
    }

    public boolean canAddWarehouse() {
        return maxWarehouses == null || maxWarehouses > 0; // TODO: Implement warehouse count check
    }

    public boolean hasFeature(String feature) {
        // TODO: Implement feature check from featuresEnabled JSON
        return true;
    }
}
