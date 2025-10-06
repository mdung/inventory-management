package com.inventory.purchasing.domain.repository;

import com.inventory.purchasing.domain.entity.PurchaseOrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseOrderLineRepository extends JpaRepository<PurchaseOrderLine, UUID> {

    Optional<PurchaseOrderLine> findByIdAndTenantId(UUID id, String tenantId);

    List<PurchaseOrderLine> findByPurchaseOrderId(UUID purchaseOrderId);

    @Modifying
    @Transactional
    @Query("DELETE FROM PurchaseOrderLine pol WHERE pol.purchaseOrder.id = :purchaseOrderId")
    void deleteByPurchaseOrderId(@Param("purchaseOrderId") UUID purchaseOrderId);
}
