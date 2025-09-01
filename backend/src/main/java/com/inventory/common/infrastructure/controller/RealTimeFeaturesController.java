package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.service.ServerSentEventsService;
import com.inventory.common.infrastructure.service.CollaborativeFeaturesService;
import com.inventory.common.infrastructure.service.RealTimeDashboardService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Controller for real-time features including SSE, collaborative features, and real-time dashboards.
 */
@RestController
@RequestMapping("/api/v1/realtime")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Real-time Features", description = "APIs for real-time communication, collaboration, and live dashboards")
public class RealTimeFeaturesController {

    private final ServerSentEventsService sseService;
    private final CollaborativeFeaturesService collaborativeService;
    private final RealTimeDashboardService dashboardService;

    // ==================== Server-Sent Events (SSE) Endpoints ====================

    /**
     * Subscribe to tenant-wide SSE events.
     */
    @GetMapping(value = "/sse/tenant/{tenantId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Subscribe to tenant SSE events", description = "Subscribe to real-time events for a specific tenant")
    public SseEmitter subscribeToTenantEvents(
            @PathVariable String tenantId,
            HttpServletRequest request) {
        
        log.info("Tenant SSE subscription request: {}", tenantId);
        return sseService.createTenantEmitter(tenantId);
    }

    /**
     * Subscribe to user-specific SSE events.
     */
    @GetMapping(value = "/sse/user/{tenantId}/{userId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Subscribe to user SSE events", description = "Subscribe to real-time events for a specific user")
    public SseEmitter subscribeToUserEvents(
            @PathVariable String tenantId,
            @PathVariable String userId,
            HttpServletRequest request) {
        
        log.info("User SSE subscription request: {}:{}", tenantId, userId);
        return sseService.createUserEmitter(tenantId, userId);
    }

    /**
     * Subscribe to dashboard-specific SSE events.
     */
    @GetMapping(value = "/sse/dashboard/{tenantId}/{dashboardType}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Subscribe to dashboard SSE events", description = "Subscribe to real-time updates for a specific dashboard")
    public SseEmitter subscribeToDashboardEvents(
            @PathVariable String tenantId,
            @PathVariable String dashboardType,
            HttpServletRequest request) {
        
        log.info("Dashboard SSE subscription request: {}:{}", tenantId, dashboardType);
        return sseService.createDashboardEmitter(tenantId, dashboardType);
    }

    /**
     * Get SSE connection statistics.
     */
    @GetMapping("/sse/stats")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get SSE connection statistics", description = "Get current SSE connection statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSseStats(HttpServletRequest request) {
        Map<String, Object> stats = sseService.getConnectionStats();
        return ResponseEntity.ok(ApiResponse.success(stats, "SSE connection statistics retrieved"));
    }

    // ==================== Collaborative Features Endpoints ====================

    /**
     * Update user presence.
     */
    @PostMapping("/collaboration/presence")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Update user presence", description = "Update user presence and status")
    public ResponseEntity<ApiResponse<String>> updateUserPresence(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String userId = request.get("userId");
        String username = request.get("username");
        String status = request.get("status");
        String currentPage = request.get("currentPage");
        String currentOperation = request.get("currentOperation");
        
        collaborativeService.updateUserPresence(tenantId, userId, username, status, currentPage, currentOperation);
        
        return ResponseEntity.ok(ApiResponse.success("User presence updated", "User presence updated successfully"));
    }

    /**
     * Start an editing session.
     */
    @PostMapping("/collaboration/editing-session/start")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Start editing session", description = "Start a collaborative editing session")
    public ResponseEntity<ApiResponse<Map<String, String>>> startEditingSession(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String userId = request.get("userId");
        String username = request.get("username");
        String entityType = request.get("entityType");
        String entityId = request.get("entityId");
        String operation = request.get("operation");
        
        String sessionId = collaborativeService.startEditingSession(tenantId, userId, username, entityType, entityId, operation);
        
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("sessionId", sessionId), 
                "Editing session started successfully"
        ));
    }

    /**
     * End an editing session.
     */
    @PostMapping("/collaboration/editing-session/end")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "End editing session", description = "End a collaborative editing session")
    public ResponseEntity<ApiResponse<String>> endEditingSession(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String sessionId = request.get("sessionId");
        
        collaborativeService.endEditingSession(tenantId, sessionId);
        
        return ResponseEntity.ok(ApiResponse.success("Session ended", "Editing session ended successfully"));
    }

    /**
     * Add a collaborative comment.
     */
    @PostMapping("/collaboration/comments")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Add collaborative comment", description = "Add a comment for collaborative work")
    public ResponseEntity<ApiResponse<Map<String, String>>> addComment(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String userId = request.get("userId");
        String username = request.get("username");
        String entityType = request.get("entityType");
        String entityId = request.get("entityId");
        String comment = request.get("comment");
        
        String commentId = collaborativeService.addComment(tenantId, userId, username, entityType, entityId, comment);
        
        return ResponseEntity.ok(ApiResponse.success(
                Map.of("commentId", commentId), 
                "Comment added successfully"
        ));
    }

    /**
     * Track user activity.
     */
    @PostMapping("/collaboration/activity")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Track user activity", description = "Track user activity for collaboration")
    public ResponseEntity<ApiResponse<String>> trackUserActivity(
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String userId = request.get("userId");
        String username = request.get("username");
        String action = request.get("action");
        String entityType = request.get("entityType");
        String entityId = request.get("entityId");
        
        collaborativeService.trackUserActivity(tenantId, userId, username, action, entityType, entityId);
        
        return ResponseEntity.ok(ApiResponse.success("Activity tracked", "User activity tracked successfully"));
    }

    /**
     * Get active users in a tenant.
     */
    @GetMapping("/collaboration/users/{tenantId}")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get active users", description = "Get list of active users in a tenant")
    public ResponseEntity<ApiResponse<Object>> getActiveUsers(
            @PathVariable String tenantId,
            HttpServletRequest request) {
        
        Object users = collaborativeService.getActiveUsers(tenantId);
        return ResponseEntity.ok(ApiResponse.success(users, "Active users retrieved"));
    }

    /**
     * Get active editing sessions in a tenant.
     */
    @GetMapping("/collaboration/editing-sessions/{tenantId}")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get editing sessions", description = "Get list of active editing sessions in a tenant")
    public ResponseEntity<ApiResponse<Object>> getActiveEditingSessions(
            @PathVariable String tenantId,
            HttpServletRequest request) {
        
        Object sessions = collaborativeService.getActiveEditingSessions(tenantId);
        return ResponseEntity.ok(ApiResponse.success(sessions, "Active editing sessions retrieved"));
    }

    /**
     * Get comments for an entity.
     */
    @GetMapping("/collaboration/comments/{tenantId}/{entityType}/{entityId}")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get entity comments", description = "Get collaborative comments for a specific entity")
    public ResponseEntity<ApiResponse<Object>> getEntityComments(
            @PathVariable String tenantId,
            @PathVariable String entityType,
            @PathVariable String entityId,
            HttpServletRequest request) {
        
        Object comments = collaborativeService.getEntityComments(tenantId, entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success(comments, "Entity comments retrieved"));
    }

    /**
     * Update comment status.
     */
    @PutMapping("/collaboration/comments/{commentId}/status")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Update comment status", description = "Update the status of a collaborative comment")
    public ResponseEntity<ApiResponse<String>> updateCommentStatus(
            @PathVariable String commentId,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = request.get("tenantId");
        String status = request.get("status");
        
        collaborativeService.updateCommentStatus(tenantId, commentId, status);
        
        return ResponseEntity.ok(ApiResponse.success("Status updated", "Comment status updated successfully"));
    }

    /**
     * Check if entity is being edited.
     */
    @GetMapping("/collaboration/editing-check/{tenantId}/{entityType}/{entityId}")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Check editing status", description = "Check if an entity is currently being edited")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkEditingStatus(
            @PathVariable String tenantId,
            @PathVariable String entityType,
            @PathVariable String entityId,
            HttpServletRequest request) {
        
        boolean isBeingEdited = collaborativeService.isEntityBeingEdited(tenantId, entityType, entityId);
        Object editingSession = null;
        
        if (isBeingEdited) {
            editingSession = collaborativeService.getEntityEditingSession(tenantId, entityType, entityId);
        }
        
        Map<String, Object> result = Map.of(
                "isBeingEdited", isBeingEdited,
                "editingSession", editingSession
        );
        
        return ResponseEntity.ok(ApiResponse.success(result, "Editing status checked"));
    }

    // ==================== Real-time Dashboard Endpoints ====================

    /**
     * Get real-time dashboard data.
     */
    @GetMapping("/dashboard/{tenantId}/{dashboardType}")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get dashboard data", description = "Get real-time dashboard data for a specific tenant and dashboard type")
    public ResponseEntity<ApiResponse<Object>> getDashboardData(
            @PathVariable String tenantId,
            @PathVariable String dashboardType,
            HttpServletRequest request) {
        
        Object dashboardData = dashboardService.getRealTimeDashboardData(tenantId, dashboardType);
        return ResponseEntity.ok(ApiResponse.success(dashboardData, "Dashboard data retrieved"));
    }

    /**
     * Get dashboard statistics.
     */
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Get dashboard stats", description = "Get real-time dashboard statistics")
    public ResponseEntity<ApiResponse<Object>> getDashboardStats(HttpServletRequest request) {
        Object stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats, "Dashboard statistics retrieved"));
    }

    /**
     * Force refresh dashboard data.
     */
    @PostMapping("/dashboard/refresh/{tenantId}")
    @PreAuthorize("hasAuthority('REALTIME_WRITE')")
    @Operation(summary = "Refresh dashboard", description = "Force refresh dashboard data for a specific tenant")
    public ResponseEntity<ApiResponse<String>> refreshDashboard(
            @PathVariable String tenantId,
            HttpServletRequest httpRequest) {
        
        dashboardService.refreshDashboardData(tenantId);
        return ResponseEntity.ok(ApiResponse.success("Dashboard refreshed", "Dashboard data refreshed successfully"));
    }

    // ==================== Health Check Endpoints ====================

    /**
     * Health check for real-time features.
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Health check for real-time features")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck(HttpServletRequest request) {
        Map<String, Object> health = Map.of(
                "status", "HEALTHY",
                "timestamp", System.currentTimeMillis(),
                "features", Map.of(
                        "sse", "ACTIVE",
                        "collaboration", "ACTIVE",
                        "dashboard", "ACTIVE"
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(health, "Real-time features are healthy"));
    }
}


