package com.inventory.auth.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "permissions", indexes = {
        @Index(name = "idx_permissions_tenant_id", columnList = "tenant_id"),
        @Index(name = "idx_permissions_code", columnList = "tenant_id, code"),
        @Index(name = "idx_permissions_module", columnList = "tenant_id, module")
})
@SQLDelete(sql = "UPDATE permissions SET deleted_at = NOW() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)
public class Permission extends BaseEntity implements TenantAware {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @NotBlank
    @Size(max = 100)
    @Column(name = "code", nullable = false)
    private String code;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false)
    private String name;

    @Size(max = 500)
    @Column(name = "description")
    private String description;

    @NotBlank
    @Size(max = 50)
    @Column(name = "module", nullable = false)
    private String module;

    @NotBlank
    @Size(max = 50)
    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "is_system_permission")
    private Boolean isSystemPermission;

    @Version
    @Column(name = "version")
    private Long version;

    // TenantAware overrides
    @Override
    public String getTenantId() {
        return tenantId;
    }

    @Override
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    // Business methods
    public boolean isSystemPermission() {
        return Boolean.TRUE.equals(isSystemPermission);
    }

    public String getFullPermissionCode() {
        return module + ":" + action;
    }
}
