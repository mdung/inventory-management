package com.inventory.masterdata.domain.repository;

import com.inventory.masterdata.domain.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LocationRepository extends JpaRepository<Location, UUID> {

    Optional<Location> findByIdAndTenantId(UUID id, String tenantId);

    Optional<Location> findByCodeAndWarehouseIdAndTenantId(String code, UUID warehouseId, String tenantId);

    boolean existsByCodeAndWarehouseIdAndTenantId(String code, UUID warehouseId, String tenantId);

    List<Location> findByWarehouseIdAndTenantId(UUID warehouseId, String tenantId);

    List<Location> findByWarehouseIdAndIsActiveTrueAndTenantId(UUID warehouseId, String tenantId);
}
