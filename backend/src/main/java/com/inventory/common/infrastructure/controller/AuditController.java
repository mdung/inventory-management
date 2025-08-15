package com.inventory.common.infrastructure.controller;

import com.inventory.common.domain.entity.AuditLog;
import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Audit functionality.
 * Provides endpoints for viewing audit trail information.
 */
@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Audit", description = "Audit trail and logging endpoints")
public class AuditController {

    private final AuditService auditService;

    /**
     * Get audit logs for the current tenant with pagination.
     */
    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Get audit logs", description = "Retrieves audit logs for the current tenant")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getAuditLogs(
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving audit logs for tenant: {}", tenantId);
        
        Page<AuditLog> auditLogs = auditService.findAuditLogsByTenant(tenantId, pageable);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs retrieved successfully"));
    }

    /**
     * Search audit logs with criteria.
     */
    @GetMapping("/logs/search")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Search audit logs", description = "Search audit logs with multiple criteria")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> searchAuditLogs(
            @Parameter(description = "User ID to filter by")
            @RequestParam(required = false) UUID userId,
            
            @Parameter(description = "Entity type to filter by")
            @RequestParam(required = false) String entityType,
            
            @Parameter(description = "Entity ID to filter by")
            @RequestParam(required = false) UUID entityId,
            
            @Parameter(description = "Action to filter by")
            @RequestParam(required = false) String action,
            
            @Parameter(description = "Start date for filtering")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date for filtering")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Searching audit logs for tenant: {} with criteria", tenantId);
        
        Page<AuditLog> auditLogs = auditService.searchAuditLogs(
                tenantId, userId, entityType, action, startDate, endDate, pageable);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs search completed"));
    }

    /**
     * Get audit logs for a specific entity.
     */
    @GetMapping("/logs/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Get entity audit logs", description = "Retrieves audit logs for a specific entity")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getEntityAuditLogs(
            @Parameter(description = "Entity type")
            @PathVariable String entityType,
            
            @Parameter(description = "Entity ID")
            @PathVariable UUID entityId,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving audit logs for entity {} {} in tenant: {}", entityType, entityId, tenantId);
        
        Page<AuditLog> auditLogs = auditService.searchAuditLogs(
                tenantId, null, entityType, null, null, null, pageable);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Entity audit logs retrieved successfully"));
    }

    /**
     * Get audit logs for a specific user.
     */
    @GetMapping("/logs/user/{userId}")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Get user audit logs", description = "Retrieves audit logs for a specific user")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getUserAuditLogs(
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving audit logs for user {} in tenant: {}", userId, tenantId);
        
        Page<AuditLog> auditLogs = auditService.searchAuditLogs(
                tenantId, userId, null, null, null, null, pageable);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "User audit logs retrieved successfully"));
    }

    /**
     * Get audit statistics for the current tenant.
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Operation(summary = "Get audit statistics", description = "Retrieves audit statistics for the current tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAuditStatistics(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        log.info("Retrieving audit statistics for tenant: {}", tenantId);
        
        Map<String, Object> statistics = auditService.getAuditStatistics(tenantId);
        return ResponseEntity.ok(ApiResponse.success(statistics, "Audit statistics retrieved successfully"));
    }
}
