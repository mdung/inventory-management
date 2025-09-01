package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for handling real-time collaborative features.
 * Manages user presence, activity tracking, and collaborative operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CollaborativeFeaturesService {

    private final RealTimeNotificationService notificationService;
    private final ServerSentEventsService sseService;

    // User presence tracking
    private final Map<String, Map<String, UserPresence>> tenantUserPresence = new ConcurrentHashMap<>();
    
    // Active editing sessions
    private final Map<String, Map<String, EditingSession>> tenantEditingSessions = new ConcurrentHashMap<>();
    
    // Collaborative comments and annotations
    private final Map<String, List<CollaborativeComment>> tenantComments = new ConcurrentHashMap<>();
    
    // User activity tracking
    private final Map<String, Map<String, UserActivity>> tenantUserActivity = new ConcurrentHashMap<>();

    /**
     * User presence information.
     */
    public static class UserPresence {
        private String userId;
        private String username;
        private String status; // ONLINE, AWAY, BUSY, OFFLINE
        private LocalDateTime lastSeen;
        private String currentPage;
        private String currentOperation;
        private boolean isTyping;

        public UserPresence(String userId, String username) {
            this.userId = userId;
            this.username = username;
            this.status = "ONLINE";
            this.lastSeen = LocalDateTime.now();
        }

        // Getters and setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public LocalDateTime getLastSeen() { return lastSeen; }
        public void setLastSeen(LocalDateTime lastSeen) { this.lastSeen = lastSeen; }
        
        public String getCurrentPage() { return currentPage; }
        public void setCurrentPage(String currentPage) { this.currentPage = currentPage; }
        
        public String getCurrentOperation() { return currentOperation; }
        public void setCurrentOperation(String currentOperation) { this.currentOperation = currentOperation; }
        
        public boolean isTyping() { return isTyping; }
        public void setTyping(boolean typing) { isTyping = typing; }
    }

    /**
     * Editing session information.
     */
    public static class EditingSession {
        private String sessionId;
        private String userId;
        private String username;
        private String entityType; // PRODUCT, INVENTORY, ORDER, etc.
        private String entityId;
        private LocalDateTime startedAt;
        private LocalDateTime lastActivity;
        private String operation; // CREATE, UPDATE, DELETE

        public EditingSession(String userId, String username, String entityType, String entityId, String operation) {
            this.sessionId = UUID.randomUUID().toString();
            this.userId = userId;
            this.username = username;
            this.entityType = entityType;
            this.entityId = entityId;
            this.operation = operation;
            this.startedAt = LocalDateTime.now();
            this.lastActivity = LocalDateTime.now();
        }

        // Getters and setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        
        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
        
        public LocalDateTime getStartedAt() { return startedAt; }
        public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
        
        public LocalDateTime getLastActivity() { return lastActivity; }
        public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
        
        public String getOperation() { return operation; }
        public void setOperation(String operation) { this.operation = operation; }
    }

    /**
     * Collaborative comment.
     */
    public static class CollaborativeComment {
        private String commentId;
        private String userId;
        private String username;
        private String entityType;
        private String entityId;
        private String comment;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<String> mentions;
        private String status; // ACTIVE, RESOLVED, ARCHIVED

        public CollaborativeComment(String userId, String username, String entityType, String entityId, String comment) {
            this.commentId = UUID.randomUUID().toString();
            this.userId = userId;
            this.username = username;
            this.entityType = entityType;
            this.entityId = entityId;
            this.comment = comment;
            this.createdAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
            this.status = "ACTIVE";
        }

        // Getters and setters
        public String getCommentId() { return commentId; }
        public void setCommentId(String commentId) { this.commentId = commentId; }
        
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        
        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
        
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
        
        public List<String> getMentions() { return mentions; }
        public void setMentions(List<String> mentions) { this.mentions = mentions; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    /**
     * User activity information.
     */
    public static class UserActivity {
        private String userId;
        private String username;
        private String action;
        private String entityType;
        private String entityId;
        private LocalDateTime timestamp;
        private Map<String, Object> metadata;

        public UserActivity(String userId, String username, String action, String entityType, String entityId) {
            this.userId = userId;
            this.username = username;
            this.action = action;
            this.entityType = entityType;
            this.entityId = entityId;
            this.timestamp = LocalDateTime.now();
        }

        // Getters and setters
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        
        public String getEntityId() { return entityId; }
        public void setEntityId(String entityId) { this.entityId = entityId; }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

    /**
     * Update user presence.
     */
    public void updateUserPresence(String tenantId, String userId, String username, String status, String currentPage, String currentOperation) {
        tenantUserPresence.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                .put(userId, new UserPresence(userId, username));
        
        UserPresence presence = tenantUserPresence.get(tenantId).get(userId);
        presence.setStatus(status);
        presence.setLastSeen(LocalDateTime.now());
        presence.setCurrentPage(currentPage);
        presence.setCurrentOperation(currentOperation);
        
        // Notify other users about presence update
        notificationService.sendTenantNotification(tenantId, "user-presence", Map.of(
                "type", "USER_PRESENCE_UPDATE",
                "userId", userId,
                "username", username,
                "status", status,
                "currentPage", currentPage,
                "currentOperation", currentOperation,
                "timestamp", System.currentTimeMillis()
        ));
        
        log.debug("Updated user presence for tenant: {}, user: {}, status: {}", tenantId, userId, status);
    }

    /**
     * Start an editing session.
     */
    public String startEditingSession(String tenantId, String userId, String username, String entityType, String entityId, String operation) {
        EditingSession session = new EditingSession(userId, username, entityType, entityId, operation);
        
        tenantEditingSessions.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                .put(session.getSessionId(), session);
        
        // Notify other users about editing session
        notificationService.sendTenantNotification(tenantId, "editing-session", Map.of(
                "type", "EDITING_SESSION_STARTED",
                "sessionId", session.getSessionId(),
                "userId", userId,
                "username", username,
                "entityType", entityType,
                "entityId", entityId,
                "operation", operation,
                "timestamp", System.currentTimeMillis()
        ));
        
        log.info("Started editing session: {} for user: {} on entity: {}:{}", session.getSessionId(), userId, entityType, entityId);
        return session.getSessionId();
    }

    /**
     * End an editing session.
     */
    public void endEditingSession(String tenantId, String sessionId) {
        Map<String, EditingSession> sessions = tenantEditingSessions.get(tenantId);
        if (sessions != null) {
            EditingSession session = sessions.remove(sessionId);
            if (session != null) {
                // Notify other users about session end
                notificationService.sendTenantNotification(tenantId, "editing-session", Map.of(
                        "type", "EDITING_SESSION_ENDED",
                        "sessionId", sessionId,
                        "userId", session.getUserId(),
                        "username", session.getUsername(),
                        "entityType", session.getEntityType(),
                        "entityId", session.getEntityId(),
                        "timestamp", System.currentTimeMillis()
                ));
                
                log.info("Ended editing session: {} for user: {}", sessionId, session.getUserId());
            }
        }
    }

    /**
     * Add a collaborative comment.
     */
    public String addComment(String tenantId, String userId, String username, String entityType, String entityId, String comment) {
        CollaborativeComment collaborativeComment = new CollaborativeComment(userId, username, entityType, entityId, comment);
        
        tenantComments.computeIfAbsent(tenantId, k -> new CopyOnWriteArrayList<>())
                .add(collaborativeComment);
        
        // Notify other users about new comment
        notificationService.sendTenantNotification(tenantId, "collaborative-comment", Map.of(
                "type", "NEW_COMMENT",
                "commentId", collaborativeComment.getCommentId(),
                "userId", userId,
                "username", username,
                "entityType", entityType,
                "entityId", entityId,
                "comment", comment,
                "timestamp", System.currentTimeMillis()
        ));
        
        log.info("Added collaborative comment: {} for user: {} on entity: {}:{}", 
                collaborativeComment.getCommentId(), userId, entityType, entityId);
        
        return collaborativeComment.getCommentId();
    }

    /**
     * Track user activity.
     */
    public void trackUserActivity(String tenantId, String userId, String username, String action, String entityType, String entityId) {
        UserActivity activity = new UserActivity(userId, username, action, entityType, entityId);
        
        tenantUserActivity.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                .put(userId, activity);
        
        // Send collaborative update via SSE
        sseService.sendCollaborativeUpdate(tenantId, userId, action, Map.of(
                "entityType", entityType,
                "entityId", entityId,
                "timestamp", System.currentTimeMillis()
        ));
        
        log.debug("Tracked user activity for tenant: {}, user: {}, action: {}", tenantId, userId, action);
    }

    /**
     * Get active users in a tenant.
     */
    public List<UserPresence> getActiveUsers(String tenantId) {
        Map<String, UserPresence> users = tenantUserPresence.get(tenantId);
        if (users != null) {
            return users.values().stream()
                    .filter(user -> "ONLINE".equals(user.getStatus()) || "AWAY".equals(user.getStatus()))
                    .toList();
        }
        return List.of();
    }

    /**
     * Get active editing sessions in a tenant.
     */
    public List<EditingSession> getActiveEditingSessions(String tenantId) {
        Map<String, EditingSession> sessions = tenantEditingSessions.get(tenantId);
        if (sessions != null) {
            return sessions.values().stream()
                    .filter(session -> session.getLastActivity().isAfter(LocalDateTime.now().minusMinutes(30)))
                    .toList();
        }
        return List.of();
    }

    /**
     * Get comments for an entity.
     */
    public List<CollaborativeComment> getEntityComments(String tenantId, String entityType, String entityId) {
        List<CollaborativeComment> comments = tenantComments.get(tenantId);
        if (comments != null) {
            return comments.stream()
                    .filter(comment -> entityType.equals(comment.getEntityType()) && entityId.equals(comment.getEntityId()))
                    .filter(comment -> "ACTIVE".equals(comment.getStatus()))
                    .toList();
        }
        return List.of();
    }

    /**
     * Update comment status.
     */
    public void updateCommentStatus(String tenantId, String commentId, String status) {
        List<CollaborativeComment> comments = tenantComments.get(tenantId);
        if (comments != null) {
            comments.stream()
                    .filter(comment -> commentId.equals(comment.getCommentId()))
                    .findFirst()
                    .ifPresent(comment -> {
                        comment.setStatus(status);
                        comment.setUpdatedAt(LocalDateTime.now());
                        
                        // Notify about comment status update
                        notificationService.sendTenantNotification(tenantId, "collaborative-comment", Map.of(
                                "type", "COMMENT_STATUS_UPDATED",
                                "commentId", commentId,
                                "status", status,
                                "timestamp", System.currentTimeMillis()
                        ));
                    });
        }
    }

    /**
     * Get user activity summary.
     */
    public List<UserActivity> getUserActivity(String tenantId, String userId, int limit) {
        Map<String, UserActivity> activities = tenantUserActivity.get(tenantId);
        if (activities != null) {
            UserActivity activity = activities.get(userId);
            if (activity != null) {
                return List.of(activity);
            }
        }
        return List.of();
    }

    /**
     * Check if entity is being edited.
     */
    public boolean isEntityBeingEdited(String tenantId, String entityType, String entityId) {
        Map<String, EditingSession> sessions = tenantEditingSessions.get(tenantId);
        if (sessions != null) {
            return sessions.values().stream()
                    .anyMatch(session -> entityType.equals(session.getEntityType()) && entityId.equals(session.getEntityId()));
        }
        return false;
    }

    /**
     * Get editing session for an entity.
     */
    public EditingSession getEntityEditingSession(String tenantId, String entityType, String entityId) {
        Map<String, EditingSession> sessions = tenantEditingSessions.get(tenantId);
        if (sessions != null) {
            return sessions.values().stream()
                    .filter(session -> entityType.equals(session.getEntityType()) && entityId.equals(session.getEntityId()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}


