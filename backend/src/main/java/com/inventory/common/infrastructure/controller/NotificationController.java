package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Notification management.
 * Provides endpoints for managing system notifications, alerts, and user preferences.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Notification management endpoints")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Get user notifications with pagination
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_READ') or #userId == authentication.principal.id")
    @Operation(summary = "Get user notifications", description = "Retrieve paginated notifications for a specific user")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getUserNotifications(
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            @Parameter(description = "Notification status filter")
            @RequestParam(required = false) String status,
            
            @Parameter(description = "Notification type filter")
            @RequestParam(required = false) String type,
            
            @Parameter(description = "Start date filter")
            @RequestParam(required = false) LocalDateTime startDate,
            
            @Parameter(description = "End date filter")
            @RequestParam(required = false) LocalDateTime endDate,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Getting notifications for user: {} in tenant: {}", userId, tenantId);
        
        Page<Map<String, Object>> notifications = notificationService.getUserNotifications(
                userId, status, type, startDate, endDate, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(notifications, "User notifications retrieved successfully"));
    }

    /**
     * Get tenant-wide notifications
     */
    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_READ')")
    @Operation(summary = "Get tenant notifications", description = "Retrieve paginated notifications for a specific tenant")
    public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> getTenantNotifications(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Notification status filter")
            @RequestParam(required = false) String status,
            
            @Parameter(description = "Notification type filter")
            @RequestParam(required = false) String type,
            
            @Parameter(description = "Start date filter")
            @RequestParam(required = false) LocalDateTime startDate,
            
            @Parameter(description = "End date filter")
            @RequestParam(required = false) LocalDateTime endDate,
            
            Pageable pageable,
            HttpServletRequest request) {
        
        log.info("Getting notifications for tenant: {}", tenantId);
        
        Page<Map<String, Object>> notifications = notificationService.getTenantNotifications(
                tenantId, status, type, startDate, endDate, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(notifications, "Tenant notifications retrieved successfully"));
    }

    /**
     * Send notification to specific user
     */
    @PostMapping("/send/user/{userId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_SEND')")
    @Operation(summary = "Send user notification", description = "Send a notification to a specific user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendUserNotification(
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            @Parameter(description = "Notification data")
            @Valid @RequestBody Map<String, Object> notificationData,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Sending notification to user: {} in tenant: {}", userId, tenantId);
        
        Map<String, Object> notification = notificationService.sendToUser(userId, notificationData, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(notification, "Notification sent successfully"));
    }

    /**
     * Send notification to all users in tenant
     */
    @PostMapping("/send/tenant/{tenantId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_SEND')")
    @Operation(summary = "Send tenant notification", description = "Send a notification to all users in a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendTenantNotification(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Notification data")
            @Valid @RequestBody Map<String, Object> notificationData,
            
            HttpServletRequest request) {
        
        log.info("Sending notification to all users in tenant: {}", tenantId);
        
        Map<String, Object> notification = notificationService.sendToTenant(tenantId, notificationData);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(notification, "Tenant notification sent successfully"));
    }

    /**
     * Send broadcast notification to all tenants
     */
    @PostMapping("/send/broadcast")
    @PreAuthorize("hasAuthority('NOTIFICATION_SEND')")
    @Operation(summary = "Send broadcast notification", description = "Send a notification to all tenants")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendBroadcastNotification(
            @Parameter(description = "Notification data")
            @Valid @RequestBody Map<String, Object> notificationData,
            
            HttpServletRequest request) {
        
        log.info("Sending broadcast notification to all tenants");
        
        Map<String, Object> notification = notificationService.sendToAllTenants(notificationData);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(notification, "Broadcast notification sent successfully"));
    }

    /**
     * Mark notification as read
     */
    @PutMapping("/{notificationId}/read")
    @PreAuthorize("hasAuthority('NOTIFICATION_UPDATE') or hasAuthority('NOTIFICATION_READ')")
    @Operation(summary = "Mark notification as read", description = "Mark a specific notification as read")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markNotificationAsRead(
            @Parameter(description = "Notification ID")
            @PathVariable UUID notificationId,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Marking notification as read: {} in tenant: {}", notificationId, tenantId);
        
        Map<String, Object> notification = notificationService.markAsRead(notificationId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(notification, "Notification marked as read"));
    }

    /**
     * Mark multiple notifications as read
     */
    @PutMapping("/batch/read")
    @PreAuthorize("hasAuthority('NOTIFICATION_UPDATE') or hasAuthority('NOTIFICATION_READ')")
    @Operation(summary = "Mark notifications as read", description = "Mark multiple notifications as read")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markNotificationsAsRead(
            @Parameter(description = "List of notification IDs")
            @RequestBody List<UUID> notificationIds,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Marking {} notifications as read in tenant: {}", notificationIds.size(), tenantId);
        
        Map<String, Object> result = notificationService.markMultipleAsRead(notificationIds, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(result, "Notifications marked as read"));
    }

    /**
     * Delete notification
     */
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_DELETE')")
    @Operation(summary = "Delete notification", description = "Delete a specific notification")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @Parameter(description = "Notification ID")
            @PathVariable UUID notificationId,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting notification: {} in tenant: {}", notificationId, tenantId);
        
        notificationService.deleteNotification(notificationId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Notification deleted successfully"));
    }

    /**
     * Delete multiple notifications
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('NOTIFICATION_DELETE')")
    @Operation(summary = "Delete notifications", description = "Delete multiple notifications")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteNotifications(
            @Parameter(description = "List of notification IDs")
            @RequestBody List<UUID> notificationIds,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting {} notifications in tenant: {}", notificationIds.size(), tenantId);
        
        Map<String, Object> result = notificationService.deleteMultipleNotifications(notificationIds, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(result, "Notifications deleted successfully"));
    }

    /**
     * Get notification statistics
     */
    @GetMapping("/stats/{tenantId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_READ')")
    @Operation(summary = "Get notification statistics", description = "Retrieve notification statistics for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getNotificationStats(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Start date for statistics")
            @RequestParam(required = false) LocalDateTime startDate,
            
            @Parameter(description = "End date for statistics")
            @RequestParam(required = false) LocalDateTime endDate,
            
            HttpServletRequest request) {
        
        log.info("Getting notification statistics for tenant: {}", tenantId);
        
        Map<String, Object> stats = notificationService.getNotificationStats(tenantId, startDate, endDate);
        
        return ResponseEntity.ok(ApiResponse.success(stats, "Notification statistics retrieved successfully"));
    }

    /**
     * Get user notification preferences
     */
    @GetMapping("/preferences/{userId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_READ') or #userId == authentication.principal.id")
    @Operation(summary = "Get user preferences", description = "Retrieve notification preferences for a user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserPreferences(
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Getting notification preferences for user: {} in tenant: {}", userId, tenantId);
        
        Map<String, Object> preferences = notificationService.getUserPreferences(userId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(preferences, "User preferences retrieved successfully"));
    }

    /**
     * Update user notification preferences
     */
    @PutMapping("/preferences/{userId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_UPDATE') or #userId == authentication.principal.id")
    @Operation(summary = "Update user preferences", description = "Update notification preferences for a user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserPreferences(
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            @Parameter(description = "Updated preferences")
            @Valid @RequestBody Map<String, Object> preferences,
            
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Updating notification preferences for user: {} in tenant: {}", userId, tenantId);
        
        Map<String, Object> updatedPreferences = notificationService.updateUserPreferences(userId, preferences, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(updatedPreferences, "User preferences updated successfully"));
    }

    /**
     * Get notification templates
     */
    @GetMapping("/templates/{tenantId}")
    @PreAuthorize("hasAuthority('NOTIFICATION_READ')")
    @Operation(summary = "Get notification templates", description = "Retrieve available notification templates")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getNotificationTemplates(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Template type filter")
            @RequestParam(required = false) String type,
            
            HttpServletRequest request) {
        
        log.info("Getting notification templates for tenant: {}", tenantId);
        
        List<Map<String, Object>> templates = notificationService.getNotificationTemplates(tenantId, type);
        
        return ResponseEntity.ok(ApiResponse.success(templates, "Notification templates retrieved successfully"));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check notification service health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> healthStatus = Map.of(
                "status", "UP",
                "service", "Notification Service",
                "timestamp", LocalDateTime.now(),
                "activeConnections", notificationService.getActiveConnectionsCount()
        );
        
        return ResponseEntity.ok(ApiResponse.success(healthStatus, "Notification service is healthy"));
    }
}
