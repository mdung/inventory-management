package com.inventory.purchasing.domain.repository;

import com.inventory.purchasing.domain.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

    Optional<PurchaseOrder> findByIdAndTenantId(UUID id, String tenantId);

    Optional<PurchaseOrder> findByOrderNumberAndTenantId(String orderNumber, String tenantId);

    boolean existsByOrderNumberAndTenantId(String orderNumber, String tenantId);

    List<PurchaseOrder> findBySupplierIdAndTenantId(UUID supplierId, String tenantId);

    List<PurchaseOrder> findByStatusAndTenantId(String status, String tenantId);

    @Query("SELECT po FROM PurchaseOrder po WHERE " +
           "(:supplierId IS NULL OR po.supplier.id = :supplierId) AND " +
           "(:status IS NULL OR po.status = :status) AND " +
           "(:dateFrom IS NULL OR po.orderDate >= :dateFrom) AND " +
           "(:dateTo IS NULL OR po.orderDate <= :dateTo) AND " +
           "(:orderNumber IS NULL OR po.orderNumber LIKE %:orderNumber%) AND " +
           "po.tenantId = :tenantId")
    Page<PurchaseOrder> findBySearchCriteria(
            @Param("supplierId") UUID supplierId,
            @Param("status") String status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("orderNumber") String orderNumber,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );
}
