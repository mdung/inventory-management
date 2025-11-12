package com.inventory.purchasing.domain.repository;

import com.inventory.purchasing.domain.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

    Optional<PurchaseOrder> findByIdAndTenantId(UUID id, String tenantId);

    Optional<PurchaseOrder> findByPoNumberAndTenantId(String poNumber, String tenantId);

    boolean existsByPoNumberAndTenantId(String poNumber, String tenantId);

    List<PurchaseOrder> findBySupplierIdAndTenantId(UUID supplierId, String tenantId);

    List<PurchaseOrder> findByStatusAndTenantId(PurchaseOrder.PurchaseOrderStatus status, String tenantId);

    // ---------- NO STATUS FILTER ----------
    @Query("""
       SELECT po FROM PurchaseOrder po
       WHERE po.supplier.id = COALESCE(:supplierId, po.supplier.id)
         AND po.orderDate   >= COALESCE(:dateFrom, po.orderDate)
         AND po.orderDate   <= COALESCE(:dateTo,   po.orderDate)
         AND po.poNumber     LIKE COALESCE(:poNumberLike, po.poNumber)
         AND po.tenantId     = :tenantId
       """)
    Page<PurchaseOrder> findByCriteriaNoStatus(
            @Param("supplierId") UUID supplierId,
            @Param("dateFrom")   LocalDateTime dateFrom,
            @Param("dateTo")     LocalDateTime dateTo,
            @Param("poNumberLike") String poNumberLike,
            @Param("tenantId")   String tenantId,
            Pageable pageable);

    // ---------- WITH STATUS FILTER ----------
    @Query("""
       SELECT po FROM PurchaseOrder po
       WHERE po.supplier.id = COALESCE(:supplierId, po.supplier.id)
         AND po.status       = :status
         AND po.orderDate   >= COALESCE(:dateFrom, po.orderDate)
         AND po.orderDate   <= COALESCE(:dateTo,   po.orderDate)
         AND po.poNumber     LIKE COALESCE(:poNumberLike, po.poNumber)
         AND po.tenantId     = :tenantId
       """)
    Page<PurchaseOrder> findByCriteriaWithStatus(
            @Param("supplierId") UUID supplierId,
            @Param("status")     PurchaseOrder.PurchaseOrderStatus status,
            @Param("dateFrom")   LocalDateTime dateFrom,
            @Param("dateTo")     LocalDateTime dateTo,
            @Param("poNumberLike") String poNumberLike,
            @Param("tenantId")   String tenantId,
            Pageable pageable);

    // ---------- FETCH-JOIN METHODS FOR WAREHOUSE DATA ----------
    @Query("""
       SELECT po FROM PurchaseOrder po
       LEFT JOIN FETCH po.deliveryWarehouse w
       WHERE po.supplier.id = COALESCE(:supplierId, po.supplier.id)
         AND po.orderDate   >= COALESCE(:dateFrom, po.orderDate)
         AND po.orderDate   <= COALESCE(:dateTo,   po.orderDate)
         AND po.poNumber     LIKE COALESCE(:poNumberLike, po.poNumber)
         AND po.tenantId     = :tenantId
       """)
    Page<PurchaseOrder> findBySearchCriteriaWithWarehouse(
            @Param("supplierId") UUID supplierId,
            @Param("dateFrom")   LocalDateTime dateFrom,
            @Param("dateTo")     LocalDateTime dateTo,
            @Param("poNumberLike") String poNumberLike,
            @Param("tenantId")   String tenantId,
            Pageable pageable);

    @Query("""
       SELECT po FROM PurchaseOrder po
       LEFT JOIN FETCH po.deliveryWarehouse w
       WHERE po.supplier.id = COALESCE(:supplierId, po.supplier.id)
         AND po.status       = :status
         AND po.orderDate   >= COALESCE(:dateFrom, po.orderDate)
         AND po.orderDate   <= COALESCE(:dateTo,   po.orderDate)
         AND po.poNumber     LIKE COALESCE(:poNumberLike, po.poNumber)
         AND po.tenantId     = :tenantId
       """)
    Page<PurchaseOrder> findBySearchCriteriaWithWarehouseAndStatus(
            @Param("supplierId") UUID supplierId,
            @Param("status")     PurchaseOrder.PurchaseOrderStatus status,
            @Param("dateFrom")   LocalDateTime dateFrom,
            @Param("dateTo")     LocalDateTime dateTo,
            @Param("poNumberLike") String poNumberLike,
            @Param("tenantId")   String tenantId,
            Pageable pageable);
}
