package com.inventory.sales.domain.repository;

import com.inventory.sales.domain.entity.SalesOrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalesOrderLineRepository extends JpaRepository<SalesOrderLine, UUID> {

    Optional<SalesOrderLine> findByIdAndTenantId(UUID id, String tenantId);

    List<SalesOrderLine> findBySalesOrderId(UUID salesOrderId);

    @Modifying
    @Query("DELETE FROM SalesOrderLine sol WHERE sol.salesOrder.id = :salesOrderId")
    void deleteBySalesOrderId(@Param("salesOrderId") UUID salesOrderId);
}
