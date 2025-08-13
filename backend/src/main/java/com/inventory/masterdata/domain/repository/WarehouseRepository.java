package com.inventory.masterdata.domain.repository;

import com.inventory.masterdata.domain.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, UUID> {

    Optional<Warehouse> findByIdAndTenantId(UUID id, String tenantId);

    Optional<Warehouse> findByCodeAndTenantId(String code, String tenantId);

    boolean existsByCodeAndTenantId(String code, String tenantId);

    List<Warehouse> findByIsActiveTrueAndTenantId(String tenantId);

    /**
     * Check if warehouse has active stock.
     */
    @Query("SELECT COUNT(si) > 0 FROM StockItem si " +
           "WHERE si.warehouse.id = :warehouseId " +
           "AND si.tenantId = :tenantId " +
           "AND si.quantity > 0")
    boolean hasActiveStock(@Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Check if warehouse has active orders.
     */
    @Query("SELECT COUNT(po) > 0 FROM PurchaseOrder po " +
           "WHERE po.warehouseId = :warehouseId " +
           "AND po.tenantId = :tenantId " +
           "AND po.status IN ('PENDING', 'APPROVED', 'PARTIALLY_RECEIVED')")
    boolean hasActiveOrders(@Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Find warehouses by search criteria with pagination.
     */
    @Query("SELECT w FROM Warehouse w WHERE " +
           "(:code IS NULL OR LOWER(w.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
           "(:name IS NULL OR LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:status IS NULL OR w.status = :status) AND " +
           "(:activeOnly IS NULL OR (:activeOnly = true AND w.isActive = true)) AND " +
           "w.tenantId = :tenantId")
    Page<Warehouse> findBySearchCriteria(
            @Param("code") String code,
            @Param("name") String name,
            @Param("status") String status,
            @Param("activeOnly") Boolean activeOnly,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    /**
     * Find all warehouses for a tenant.
     */
    List<Warehouse> findByTenantId(String tenantId);
}
