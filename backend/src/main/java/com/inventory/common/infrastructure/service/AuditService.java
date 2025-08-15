package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.entity.AuditLog;
import com.inventory.common.infrastructure.repository.AuditLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing audit trail information.
 * Provides methods for logging and retrieving audit information.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    /**
     * Log an audit event asynchronously.
     */
    @Async
    @Transactional
    public void logEvent(
            String tenantId,
            UUID userId,
            String action,
            String entityType,
            UUID entityId,
            Object oldValues,
            Object newValues,
            String ipAddress,
            String userAgent,
            Map<String, Object> metadata
    ) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .tenantId(tenantId)
                    .userId(userId)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValues(serializeToJson(oldValues))
                    .newValues(serializeToJson(newValues))
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .metadata(serializeToJson(metadata))
                    .timestamp(LocalDateTime.now())
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit event logged: {} {} {} {}", action, entityType, entityId, tenantId);
        } catch (Exception e) {
            log.error("Failed to log audit event: {}", e.getMessage(), e);
        }
    }

    /**
     * Log a simple audit event.
     */
    @Async
    @Transactional
    public void logEvent(
            String tenantId,
            UUID userId,
            String action,
            String entityType,
            UUID entityId
    ) {
        logEvent(tenantId, userId, action, entityType, entityId, null, null, null, null, null);
    }

    /**
     * Log an audit event with old and new values.
     */
    @Async
    @Transactional
    public void logEvent(
            String tenantId,
            UUID userId,
            String action,
            String entityType,
            UUID entityId,
            Object oldValues,
            Object newValues
    ) {
        logEvent(tenantId, userId, action, entityType, entityId, oldValues, newValues, null, null, null);
    }

    /**
     * Find audit logs by tenant ID with pagination.
     */
    public Page<AuditLog> findAuditLogsByTenant(String tenantId, Pageable pageable) {
        return auditLogRepository.findByTenantIdOrderByTimestampDesc(tenantId, pageable);
    }

    /**
     * Find audit logs by entity.
     */
    public List<AuditLog> findAuditLogsByEntity(String tenantId, String entityType, UUID entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByTimestampDesc(
                entityType, entityId, tenantId);
    }

    /**
     * Find audit logs by user.
     */
    public List<AuditLog> findAuditLogsByUser(String tenantId, UUID userId) {
        return auditLogRepository.findByUserIdAndTenantIdOrderByTimestampDesc(userId, tenantId);
    }

    /**
     * Find audit logs by action.
     */
    public List<AuditLog> findAuditLogsByAction(String tenantId, String action) {
        return auditLogRepository.findByActionAndTenantIdOrderByTimestampDesc(action, tenantId);
    }

    /**
     * Find audit logs within a date range.
     */
    public List<AuditLog> findAuditLogsByDateRange(
            String tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByTenantIdAndTimestampBetween(tenantId, startDate, endDate);
    }

    /**
     * Search audit logs with multiple criteria.
     */
    public Page<AuditLog> searchAuditLogs(
            String tenantId,
            UUID userId,
            String entityType,
            String action,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {
        return auditLogRepository.findBySearchCriteria(
                tenantId, userId, entityType, action, startDate, endDate, pageable);
    }

    /**
     * Get audit log statistics for a tenant.
     */
    public Map<String, Object> getAuditStatistics(String tenantId) {
        long totalLogs = auditLogRepository.countByTenantId(tenantId);
        long createLogs = auditLogRepository.countByActionAndTenantId("CREATE", tenantId);
        long updateLogs = auditLogRepository.countByActionAndTenantId("UPDATE", tenantId);
        long deleteLogs = auditLogRepository.countByActionAndTenantId("DELETE", tenantId);

        return Map.of(
                "totalLogs", totalLogs,
                "createLogs", createLogs,
                "updateLogs", updateLogs,
                "deleteLogs", deleteLogs
        );
    }

    /**
     * Serialize object to JSON string.
     */
    private String serializeToJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize object to JSON: {}", e.getMessage());
            return obj.toString();
        }
    }
}
