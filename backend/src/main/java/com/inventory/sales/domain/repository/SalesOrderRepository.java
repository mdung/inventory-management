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
  WHERE so.customer.id = COALESCE(:customerId, so.customer.id)
    AND so.status = COALESCE(:status, so.status)
    AND so.orderDate >= COALESCE(:dateFrom, so.orderDate)
    AND so.orderDate <= COALESCE(:dateTo,   so.orderDate)
    AND LOWER(so.soNumber) LIKE LOWER(COALESCE(:soNumberLike, so.soNumber))
    AND so.tenantId = :tenantId
""")
    Page<SalesOrder> findBySearchCriteria(
            @Param("customerId") java.util.UUID customerId,
            @Param("status") com.inventory.sales.domain.entity.SalesOrder.SalesOrderStatus status,
            @Param("dateFrom") java.time.LocalDateTime dateFrom,   // match the entity field type
            @Param("dateTo")   java.time.LocalDateTime dateTo,
            @Param("soNumberLike") String soNumberLike,            // pass already wildcarded: "%abc%"
            @Param("tenantId") String tenantId,
            org.springframework.data.domain.Pageable pageable
    );


}
