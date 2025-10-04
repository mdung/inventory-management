package com.inventory.sales.domain.repository;

import com.inventory.sales.domain.entity.SalesOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalesOrderRepository extends JpaRepository<SalesOrder, UUID> {

    Optional<SalesOrder> findByIdAndTenantId(UUID id, String tenantId);

    Optional<SalesOrder> findBySoNumberAndTenantId(String soNumber, String tenantId);

    boolean existsBySoNumberAndTenantId(String soNumber, String tenantId);

    List<SalesOrder> findByCustomerIdAndTenantId(UUID customerId, String tenantId);

    // 👇 change String -> SalesOrder.SalesOrderStatus
    List<SalesOrder> findByStatusAndTenantId(SalesOrder.SalesOrderStatus status, String tenantId);

    @Query("""
           SELECT so FROM SalesOrder so
           WHERE (:customerId IS NULL OR so.customer.id = :customerId)
            AND (
                 :status IS NULL
                 OR CAST(so.status AS string) = CAST(:status AS string)
            )
             AND (:dateFrom   IS NULL OR so.orderDate >= :dateFrom)
             AND (:dateTo     IS NULL OR so.orderDate <= :dateTo)
             AND (:soNumberLike IS NULL OR LOWER(so.soNumber) LIKE LOWER(:soNumberLike))
             AND so.tenantId = :tenantId
           """)
    Page<SalesOrder> findBySearchCriteria(
            @Param("customerId") java.util.UUID customerId,
            @Param("status") SalesOrder.SalesOrderStatus status,
            @Param("dateFrom") java.time.LocalDate dateFrom,
            @Param("dateTo") java.time.LocalDate dateTo,
            @Param("soNumberLike") String soNumberLike,
            @Param("tenantId") String tenantId,
            org.springframework.data.domain.Pageable pageable
    );
}
