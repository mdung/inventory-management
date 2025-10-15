package com.inventory.inventory.domain.repository;

import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.enums.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for StockMovement entity.
 * Provides data access methods for stock movements and movement history.
 */
@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    /**
     * Find movements by stock item ID.
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.tenantId = :tenantId AND sm.product.id IN (SELECT si.product.id FROM StockItem si WHERE si.id = :stockItemId) ORDER BY sm.movementDate DESC")
    List<StockMovement> findByStockItemIdAndTenantIdOrderByMovementDateDesc(
            @Param("stockItemId") UUID stockItemId, @Param("tenantId") String tenantId);

    /**
     * Find movements by product ID.
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.product.id = :productId AND sm.tenantId = :tenantId ORDER BY sm.movementDate DESC")
    List<StockMovement> findByProductIdAndTenantIdOrderByMovementDateDesc(
            @Param("productId") UUID productId, @Param("tenantId") String tenantId);

    /**
     * Find movements by warehouse ID.
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.warehouse.id = :warehouseId AND sm.tenantId = :tenantId ORDER BY sm.movementDate DESC")
    List<StockMovement> findByWarehouseIdAndTenantIdOrderByMovementDateDesc(
            @Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Find movements by location ID.
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.toLocation.id = :locationId AND sm.tenantId = :tenantId ORDER BY sm.movementDate DESC")
    List<StockMovement> findByLocationIdAndTenantIdOrderByMovementDateDesc(
            @Param("locationId") UUID locationId, @Param("tenantId") String tenantId);

    /**
     * Find movements by movement type.
     */
    List<StockMovement> findByMovementTypeAndTenantIdOrderByMovementDateDesc(
            MovementType movementType, String tenantId);

    /**
     * Find movements by reference type and reference ID.
     */
    @Query("SELECT sm FROM StockMovement sm WHERE sm.referenceType = :referenceType AND sm.referenceId = :referenceId AND sm.tenantId = :tenantId")
    List<StockMovement> findByReferenceTypeAndReferenceIdAndTenantId(
            @Param("referenceType") String referenceType, @Param("referenceId") UUID referenceId, @Param("tenantId") String tenantId);

    /**
     * Find movements within a date range.
     */
    List<StockMovement> findByMovementDateBetweenAndTenantIdOrderByMovementDateDesc(
            LocalDateTime startDate, LocalDateTime endDate, String tenantId);

    /**
     * Find movements by product, warehouse, and location within a date range.
     */
    @Query("SELECT sm FROM StockMovement sm " +
           "WHERE sm.product.id = :productId " +
           "AND sm.warehouse.id = :warehouseId " +
           "AND sm.toLocation.id = :locationId " +
           "AND sm.tenantId = :tenantId " +
           "AND sm.movementDate BETWEEN :startDate AND :endDate " +
           "ORDER BY sm.movementDate DESC")
    List<StockMovement> findByProductAndLocationInDateRange(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId
    );

    /**
     * Find recent receipt movements for a stock item (used for costing calculations).
     */
    @Query("SELECT sm FROM StockMovement sm " +
           "WHERE sm.product.id IN (SELECT si.product.id FROM StockItem si WHERE si.id = :stockItemId) " +
           "AND sm.movementType IN ('RECEIPT', 'RETURN_FROM_CUSTOMER', 'TRANSFER_IN') " +
           "AND sm.tenantId = :tenantId " +
           "ORDER BY sm.movementDate DESC")
    List<StockMovement> findRecentReceiptsByStockItemId(
            @Param("stockItemId") UUID stockItemId,
            @Param("tenantId") String tenantId
    );

    /**
     * Find receipt movements by product and location ordered by date (for FIFO costing).
     */
    @Query("SELECT sm FROM StockMovement sm " +
           "WHERE sm.product.id = :productId " +
           "AND sm.warehouse.id = :warehouseId " +
           "AND sm.toLocation.id = :locationId " +
           "AND sm.movementType IN ('RECEIPT', 'RETURN_FROM_CUSTOMER', 'TRANSFER_IN') " +
           "AND sm.tenantId = :tenantId " +
           "ORDER BY sm.movementDate ASC")
    List<StockMovement> findReceiptsByProductAndLocationOrderByDate(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("tenantId") String tenantId
    );

    /**
     * Find movements by multiple criteria with pagination.
     */
    @Query("SELECT sm FROM StockMovement sm " +
           "WHERE sm.product.id = COALESCE(:productId, sm.product.id) " +
           "AND sm.warehouse.id = COALESCE(:warehouseId, sm.warehouse.id) " +
           "AND sm.toLocation.id = COALESCE(:locationId, sm.toLocation.id) " +
           "AND sm.movementType = COALESCE(:movementType, sm.movementType) " +
           "AND sm.movementDate >= COALESCE(:startDate, sm.movementDate) " +
           "AND sm.movementDate <= COALESCE(:endDate, sm.movementDate) " +
           "AND sm.tenantId = :tenantId " +
           "ORDER BY sm.movementDate DESC")
    Page<StockMovement> findMovementsByCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("movementType") MovementType movementType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    /**
     * Count movements by type for a tenant.
     */
    long countByMovementTypeAndTenantId(MovementType movementType, String tenantId);

    /**
     * Count movements within a date range for a tenant.
     */
    long countByMovementDateBetweenAndTenantId(LocalDateTime startDate, LocalDateTime endDate, String tenantId);

    /**
     * Find movements with pagination for a specific tenant.
     */
    Page<StockMovement> findByTenantIdOrderByMovementDateDesc(String tenantId, Pageable pageable);

    /**
     * Find movements by user who created them.
     */
    List<StockMovement> findByCreatedByAndTenantIdOrderByMovementDateDesc(String createdBy, String tenantId);

    /**
     * Find movements with specific notes or reference information.
     */
    @Query("SELECT sm FROM StockMovement sm " +
           "WHERE sm.tenantId = :tenantId " +
           "AND (LOWER(sm.notes) LIKE :searchLike " +
           "OR LOWER(CONCAT(COALESCE(sm.referenceType,''), ':', COALESCE(CAST(sm.referenceId as string),''))) LIKE :searchLike) " +
           "ORDER BY sm.movementDate DESC")
    List<StockMovement> findBySearchTerm(
            @Param("searchLike") String searchLike,
            @Param("tenantId") String tenantId
    );

    /**
     * Find stock movements by search criteria (alias for findMovementsByCriteria).
     */
    @Query("""
    SELECT sm FROM StockMovement sm
    WHERE sm.product.id    = COALESCE(:productId, sm.product.id)
      AND sm.warehouse.id  = COALESCE(:warehouseId, sm.warehouse.id)
      AND sm.toLocation.id = COALESCE(:locationId, sm.toLocation.id)
      AND sm.movementType  = COALESCE(:movementType, sm.movementType)
      AND sm.movementDate >= COALESCE(:startDate, sm.movementDate)
      AND sm.movementDate <= COALESCE(:endDate, sm.movementDate)
      AND sm.tenantId      = :tenantId
    ORDER BY sm.movementDate DESC
""")
    Page<StockMovement> findBySearchCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("movementType") StockMovement.MovementType movementType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

}
