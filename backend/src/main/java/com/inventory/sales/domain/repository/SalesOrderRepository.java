package com.inventory.sales.domain.repository;

import com.inventory.sales.domain.entity.SalesOrder;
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
public interface SalesOrderRepository extends JpaRepository<SalesOrder, UUID> {

    Optional<SalesOrder> findByIdAndTenantId(UUID id, String tenantId);

    Optional<SalesOrder> findByOrderNumberAndTenantId(String orderNumber, String tenantId);

    boolean existsByOrderNumberAndTenantId(String orderNumber, String tenantId);

    List<SalesOrder> findByCustomerIdAndTenantId(UUID customerId, String tenantId);

    List<SalesOrder> findByStatusAndTenantId(String status, String tenantId);

    @Query("SELECT so FROM SalesOrder so WHERE " +
           "(:customerId IS NULL OR so.customer.id = :customerId) AND " +
           "(:status IS NULL OR so.status = :status) AND " +
           "(:dateFrom IS NULL OR so.orderDate >= :dateFrom) AND " +
           "(:dateTo IS NULL OR so.orderDate <= :dateTo) AND " +
           "(:orderNumber IS NULL OR so.orderNumber LIKE %:orderNumber%) AND " +
           "so.tenantId = :tenantId")
    Page<SalesOrder> findBySearchCriteria(
            @Param("customerId") UUID customerId,
            @Param("status") String status,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo,
            @Param("orderNumber") String orderNumber,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );
}
