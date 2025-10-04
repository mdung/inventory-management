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

@Repository
public interface StockItemRepository extends JpaRepository<StockItem, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.product.id  = :productId
             AND si.warehouse.id = :warehouseId
             AND si.location.id  = :locationId
             AND si.tenantId     = :tenantId
           """)
    Optional<StockItem> findByProductIdAndWarehouseIdAndLocationIdAndTenantIdWithLock(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("tenantId") String tenantId
    );

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.product.id  = :productId
             AND si.warehouse.id = :warehouseId
             AND si.location.id  = :locationId
             AND si.tenantId     = :tenantId
           """)
    Optional<StockItem> findByProductIdAndWarehouseIdAndLocationIdAndTenantId(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("tenantId") String tenantId
    );

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.product.id = :productId
             AND si.tenantId   = :tenantId
           """)
    List<StockItem> findByProductIdAndTenantId(@Param("productId") UUID productId, @Param("tenantId") String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.warehouse.id = :warehouseId
             AND si.tenantId     = :tenantId
           """)
    List<StockItem> findByWarehouseIdAndTenantId(@Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.location.id = :locationId
             AND si.tenantId    = :tenantId
           """)
    List<StockItem> findByLocationIdAndTenantId(@Param("locationId") UUID locationId, @Param("tenantId") String tenantId);

    /** Low stock items (quantity <= product.reorderPoint) */
    @Query("""
           SELECT si
           FROM StockItem si
           JOIN si.product p
           WHERE p.reorderPoint IS NOT NULL
             AND si.quantity     <= p.reorderPoint
             AND si.tenantId     = :tenantId
             AND UPPER(si.status) = 'ACTIVE'
           """)
    List<StockItem> findLowStockItems(@Param("tenantId") String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.quantity = 0
             AND si.tenantId = :tenantId
             AND UPPER(si.status) = 'ACTIVE'
           """)
    List<StockItem> findOutOfStockItems(@Param("tenantId") String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.quantity < 0
             AND si.tenantId = :tenantId
           """)
    List<StockItem> findNegativeStockItems(@Param("tenantId") String tenantId);

    long countByStatusAndTenantId(String status, String tenantId);
    List<StockItem> findByStatusAndTenantId(String status, String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.quantity > :threshold
             AND si.tenantId = :tenantId
           """)
    List<StockItem> findByQuantityAboveThreshold(
            @Param("threshold") BigDecimal threshold,
            @Param("tenantId") String tenantId
    );

    /**
     * Some services expect a method named findByIsActiveAndTenantId, but the entity does not have a boolean field
     * named isActive. We provide an explicit query mapping the boolean flag to the string status column instead.
     */
    @Query("""
           SELECT si
           FROM StockItem si
           WHERE (
                    (:isActive = true  AND UPPER(si.status) = 'ACTIVE')
                 OR (:isActive = false AND UPPER(si.status) <> 'ACTIVE')
                 )
             AND si.tenantId = :tenantId
           """)
    List<StockItem> findByIsActiveAndTenantId(@Param("isActive") boolean isActive, @Param("tenantId") String tenantId);

    long countByTenantId(String tenantId);

    @Query("""
           SELECT si
           FROM StockItem si
           WHERE si.lastMovementDate < :cutoffDate
             AND si.tenantId = :tenantId
             AND UPPER(si.status) = 'ACTIVE'
           """)
    List<StockItem> findInactiveStockItems(
            @Param("cutoffDate") java.time.LocalDateTime cutoffDate,
            @Param("tenantId") String tenantId
    );

    Optional<StockItem> findByIdAndTenantId(UUID id, String tenantId);

    @Query("""
           SELECT COUNT(DISTINCT si.product.id)
           FROM StockItem si
           JOIN si.product p
           WHERE p.reorderPoint IS NOT NULL
             AND si.quantity     <= p.reorderPoint
             AND si.tenantId     = :tenantId
             AND UPPER(si.status) = 'ACTIVE'
           """)
    long countLowStockProducts(@Param("tenantId") String tenantId);

    @Query("""
           SELECT COALESCE(SUM(si.quantity * p.standardCost), 0)
           FROM StockItem si
           JOIN si.product p
           WHERE si.tenantId = :tenantId
           """)
    BigDecimal calculateTotalInventoryValue(@Param("tenantId") String tenantId);

    /** 🔧 FIXED: use COALESCE to give Postgres typed expressions for nullable params */
    @Query("""
           SELECT si
           FROM StockItem si
           JOIN si.product p
           WHERE si.product.id   = COALESCE(:productId,  si.product.id)
             AND si.warehouse.id = COALESCE(:warehouseId, si.warehouse.id)
             AND si.location.id  = COALESCE(:locationId, si.location.id)
             AND si.status       = COALESCE(:status,     si.status)
             AND (
                   COALESCE(:lowStock, false) = false
                   OR (p.reorderPoint IS NOT NULL AND si.quantity <= p.reorderPoint)
                 )
             AND si.tenantId = :tenantId
           """)
    Page<StockItem> findBySearchCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("status") String status,
            @Param("lowStock") Boolean lowStock,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    List<StockItem> findByTenantId(String tenantId);

    @Query("select si from StockItem si where upper(si.status) = 'ACTIVE' and si.tenantId = :tenantId")
    List<StockItem> findActiveByTenantId(@Param("tenantId") String tenantId);
}
