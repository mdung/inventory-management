package com.inventory.common.infrastructure.repository;

import com.inventory.common.domain.entity.AuditLog;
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
 * Repository interface for AuditLog entities.
 * Provides data access methods for audit trail information.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    /**
     * Find audit logs by tenant ID with pagination.
     */
    Page<AuditLog> findByTenantIdOrderByTimestampDesc(String tenantId, Pageable pageable);

    /**
     * Find audit logs by user ID and tenant ID.
     */
    List<AuditLog> findByUserIdAndTenantIdOrderByTimestampDesc(UUID userId, String tenantId);

    /**
     * Find audit logs by entity type and entity ID.
     */
    List<AuditLog> findByEntityTypeAndEntityIdAndTenantIdOrderByTimestampDesc(
            String entityType, UUID entityId, String tenantId);

    /**
     * Find audit logs by action and tenant ID.
     */
    List<AuditLog> findByActionAndTenantIdOrderByTimestampDesc(String action, String tenantId);

    /**
     * Find audit logs within a date range for a tenant.
     */
    @Query("SELECT al FROM AuditLog al WHERE al.tenantId = :tenantId " +
           "AND al.timestamp BETWEEN :startDate AND :endDate " +
           "ORDER BY al.timestamp DESC")
    List<AuditLog> findByTenantIdAndTimestampBetween(
            @Param("tenantId") String tenantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find audit logs by multiple criteria with pagination.
     */
    @Query("SELECT al FROM AuditLog al WHERE " +
           "(:tenantId IS NULL OR al.tenantId = :tenantId) AND " +
           "(:userId IS NULL OR al.userId = :userId) AND " +
           "(:entityType IS NULL OR al.entityType = :entityType) AND " +
           "(:action IS NULL OR al.action = :action) AND " +
           "(:startDate IS NULL OR al.timestamp >= :startDate) AND " +
           "(:endDate IS NULL OR al.timestamp <= :endDate) " +
           "ORDER BY al.timestamp DESC")
    Page<AuditLog> findBySearchCriteria(
            @Param("tenantId") String tenantId,
            @Param("userId") UUID userId,
            @Param("entityType") String entityType,
            @Param("action") String action,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    /**
     * Count audit logs by tenant ID.
     */
    long countByTenantId(String tenantId);

    /**
     * Count audit logs by action and tenant ID.
     */
    long countByActionAndTenantId(String action, String tenantId);
}
