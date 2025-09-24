package com.inventory.inventory.domain.repository;

import com.inventory.inventory.domain.entity.StockItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for StockItem entity.
 * Provides data access methods for stock items with support for row-level locking.
 */
@Repository
public interface StockItemRepository extends JpaRepository<StockItem, UUID> {

    /**
     * Find stock item by product, warehouse, location and tenant with row-level locking.
     * This method is used for atomic inventory operations.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.product.id = :productId " +
           "AND si.warehouse.id = :warehouseId " +
           "AND si.location.id = :locationId " +
           "AND si.tenantId = :tenantId")
    Optional<StockItem> findByProductIdAndWarehouseIdAndLocationIdAndTenantIdWithLock(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("tenantId") String tenantId
    );

    /**
     * Find stock item by product, warehouse, location and tenant.
     */
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.product.id = :productId " +
           "AND si.warehouse.id = :warehouseId " +
           "AND si.location.id = :locationId " +
           "AND si.tenantId = :tenantId")
    Optional<StockItem> findByProductIdAndWarehouseIdAndLocationIdAndTenantId(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("tenantId") String tenantId
    );

    /**
     * Find all stock items for a specific product across all warehouses.
     */
    @Query("SELECT si FROM StockItem si WHERE si.product.id = :productId AND si.tenantId = :tenantId")
    List<StockItem> findByProductIdAndTenantId(@Param("productId") UUID productId, @Param("tenantId") String tenantId);

    /**
     * Find all stock items for a specific warehouse.
     */
    @Query("SELECT si FROM StockItem si WHERE si.warehouse.id = :warehouseId AND si.tenantId = :tenantId")
    List<StockItem> findByWarehouseIdAndTenantId(@Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Find all stock items for a specific location.
     */
    @Query("SELECT si FROM StockItem si WHERE si.location.id = :locationId AND si.tenantId = :tenantId")
    List<StockItem> findByLocationIdAndTenantId(@Param("locationId") UUID locationId, @Param("tenantId") String tenantId);

    /**
     * Find stock items with low stock (below reorder point).
     */
    @Query("SELECT si FROM StockItem si " +
           "JOIN Product p ON si.product.id = p.id " +
           "WHERE si.quantity <= p.reorderPoint " +
           "AND si.tenantId = :tenantId " +
           "AND si.isActive = true")
    List<StockItem> findLowStockItems(@Param("tenantId") String tenantId);

    /**
     * Find stock items with zero stock.
     */
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.quantity = 0 " +
           "AND si.tenantId = :tenantId " +
           "AND si.isActive = true")
    List<StockItem> findOutOfStockItems(@Param("tenantId") String tenantId);

    /**
     * Find stock items with negative stock (if allowed).
     */
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.quantity < 0 " +
           "AND si.tenantId = :tenantId")
    List<StockItem> findNegativeStockItems(@Param("tenantId") String tenantId);

    /**
     * Find stock items by active status.
     */
    List<StockItem> findByIsActiveAndTenantId(Boolean isActive, String tenantId);

    /**
     * Find stock items with quantity above a threshold.
     */
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.quantity > :threshold " +
           "AND si.tenantId = :tenantId")
    List<StockItem> findByQuantityAboveThreshold(
            @Param("threshold") BigDecimal threshold,
            @Param("tenantId") String tenantId
    );

    /**
     * Count total stock items for a tenant.
     */
    long countByTenantId(String tenantId);

    /**
     * Count active stock items for a tenant.
     */
    long countByIsActiveAndTenantId(Boolean isActive, String tenantId);

    /**
     * Find stock items that haven't had movements in a specified period.
     */
    @Query("SELECT si FROM StockItem si " +
           "WHERE si.lastMovementDate < :cutoffDate " +
           "AND si.tenantId = :tenantId " +
           "AND si.isActive = true")
    List<StockItem> findInactiveStockItems(
            @Param("cutoffDate") java.time.LocalDate cutoffDate,
            @Param("tenantId") String tenantId
    );

    /**
     * Find stock item by ID and tenant.
     */
    Optional<StockItem> findByIdAndTenantId(UUID id, String tenantId);

    /**
     * Count low stock products for a tenant.
     */
    @Query("SELECT COUNT(DISTINCT si.product.id) FROM StockItem si " +
           "JOIN Product p ON si.product.id = p.id " +
           "WHERE si.quantity <= p.reorderPoint " +
           "AND si.tenantId = :tenantId " +
           "AND si.isActive = true")
    long countLowStockProducts(@Param("tenantId") String tenantId);

    /**
     * Calculate total inventory value for a tenant.
     */
    @Query("SELECT COALESCE(SUM(si.quantity * p.standardCost), 0) FROM StockItem si JOIN Product p ON si.product.id = p.id WHERE si.tenantId = :tenantId")
    BigDecimal calculateTotalInventoryValue(@Param("tenantId") String tenantId);

    /**
     * Find stock items by search criteria.
     */
    @Query("SELECT si FROM StockItem si WHERE " +
           "(:productId IS NULL OR si.product.id = :productId) AND " +
           "(:warehouseId IS NULL OR si.warehouse.id = :warehouseId) AND " +
           "(:locationId IS NULL OR si.location.id = :locationId) AND " +
           "(:status IS NULL OR (:status = 'ACTIVE' AND si.isActive = true) OR (:status = 'INACTIVE' AND si.isActive = false)) AND " +
           "(:lowStock IS NULL OR (:lowStock = true AND si.quantity <= si.product.reorderPoint)) AND " +
           "si.tenantId = :tenantId")
    Page<StockItem> findBySearchCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("status") String status,
            @Param("lowStock") Boolean lowStock,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    /**
     * Find all stock items for a tenant.
     */
    List<StockItem> findByTenantId(String tenantId);
}
