package com.inventory.common.domain.entity;

public interface TenantAware {
    String getTenantId();
    void setTenantId(String tenantId);
}
