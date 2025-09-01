package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Comprehensive service for notification management.
 * Extends RealTimeNotificationService with additional notification features.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final RealTimeNotificationService realTimeNotificationService;
    
    // In-memory storage for notifications (in production, use database)
    private final Map<String, Map<String, NotificationData>> tenantNotifications = new ConcurrentHashMap<>();
    private final Map<String, Map<String, NotificationData>> userNotifications = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> userPreferences = new ConcurrentHashMap<>();
    private final Map<String, List<NotificationTemplate>> notificationTemplates = new ConcurrentHashMap<>();
    
    private final AtomicLong notificationIdCounter = new AtomicLong(1);

    /**
     * Notification data structure
     */
    public static class NotificationData {
        private String id;
        private String type;
        private String title;
        private String message;
        private String status; // UNREAD, READ, ARCHIVED
        private String priority; // LOW, MEDIUM, HIGH, CRITICAL
        private String recipientId;
        private String tenantId;
        private LocalDateTime createdAt;
        private LocalDateTime readAt;
        private Map<String, Object> metadata;

        public NotificationData() {}

        public NotificationData(String type, String title, String message, String recipientId, String tenantId) {
            this.id = UUID.randomUUID().toString();
            this.type = type;
            this.title = title;
            this.message = message;
            this.status = "UNREAD";
            this.priority = "MEDIUM";
            this.recipientId = recipientId;
            this.tenantId = tenantId;
            this.createdAt = LocalDateTime.now();
            this.metadata = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getRecipientId() { return recipientId; }
        public void setRecipientId(String recipientId) { this.recipientId = recipientId; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public LocalDateTime getReadAt() { return readAt; }
        public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

    /**
     * Notification template structure
     */
    public static class NotificationTemplate {
        private String id;
        private String name;
        private String type;
        private String title;
        private String message;
        private String tenantId;
        private Map<String, Object> variables;

        public NotificationTemplate() {}

        public NotificationTemplate(String name, String type, String title, String message, String tenantId) {
            this.id = UUID.randomUUID().toString();
            this.name = name;
            this.type = type;
            this.title = title;
            this.message = message;
            this.tenantId = tenantId;
            this.variables = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getTenantId() { return tenantId; }
        public void setTenantId(String tenantId) { this.tenantId = tenantId; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
    }

    /**
     * Get user notifications with pagination
     */
    public Page<Map<String, Object>> getUserNotifications(UUID userId, String status, String type, 
                                                         LocalDateTime startDate, LocalDateTime endDate, 
                                                         Pageable pageable, String tenantId) {
        
        Map<String, NotificationData> userNotifs = userNotifications.getOrDefault(userId.toString(), new HashMap<>());
        List<NotificationData> filteredNotifs = userNotifs.values().stream()
                .filter(notif -> notif.getTenantId().equals(tenantId))
                .filter(notif -> status == null || notif.getStatus().equals(status))
                .filter(notif -> type == null || notif.getType().equals(type))
                .filter(notif -> startDate == null || !notif.getCreatedAt().isBefore(startDate))
                .filter(notif -> endDate == null || !notif.getCreatedAt().isAfter(endDate))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();

        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredNotifs.size());
        
        if (start > filteredNotifs.size()) {
            return new PageImpl<>(new ArrayList<>(), pageable, filteredNotifs.size());
        }

        List<Map<String, Object>> pageContent = filteredNotifs.subList(start, end).stream()
                .map(this::convertToMap)
                .toList();

        return new PageImpl<>(pageContent, pageable, filteredNotifs.size());
    }

    /**
     * Get tenant notifications with pagination
     */
    public Page<Map<String, Object>> getTenantNotifications(String tenantId, String status, String type, 
                                                           LocalDateTime startDate, LocalDateTime endDate, 
                                                           Pageable pageable) {
        
        Map<String, NotificationData> tenantNotifs = tenantNotifications.getOrDefault(tenantId, new HashMap<>());
        List<NotificationData> filteredNotifs = tenantNotifs.values().stream()
                .filter(notif -> status == null || notif.getStatus().equals(status))
                .filter(notif -> type == null || notif.getType().equals(type))
                .filter(notif -> startDate == null || !notif.getCreatedAt().isBefore(startDate))
                .filter(notif -> endDate == null || !notif.getCreatedAt().isAfter(endDate))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();

        // Apply pagination
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filteredNotifs.size());
        
        if (start > filteredNotifs.size()) {
            return new PageImpl<>(new ArrayList<>(), pageable, filteredNotifs.size());
        }

        List<Map<String, Object>> pageContent = filteredNotifs.subList(start, end).stream()
                .map(this::convertToMap)
                .toList();

        return new PageImpl<>(pageContent, pageable, filteredNotifs.size());
    }

    /**
     * Send notification to specific user
     */
    public Map<String, Object> sendToUser(UUID userId, Map<String, Object> notificationData, String tenantId) {
        String title = (String) notificationData.getOrDefault("title", "Notification");
        String message = (String) notificationData.getOrDefault("message", "");
        String type = (String) notificationData.getOrDefault("type", "GENERAL");
        String priority = (String) notificationData.getOrDefault("priority", "MEDIUM");

        NotificationData notification = new NotificationData(type, title, message, userId.toString(), tenantId);
        notification.setPriority(priority);
        notification.setMetadata(notificationData);

        // Store notification
        userNotifications.computeIfAbsent(userId.toString(), k -> new HashMap<>())
                .put(notification.getId(), notification);

        // Send real-time notification
        realTimeNotificationService.sendUserNotification(userId.toString(), "notifications", convertToMap(notification));

        log.info("Notification sent to user: {} in tenant: {}", userId, tenantId);
        return convertToMap(notification);
    }

    /**
     * Send notification to all users in tenant
     */
    public Map<String, Object> sendToTenant(String tenantId, Map<String, Object> notificationData) {
        String title = (String) notificationData.getOrDefault("title", "Tenant Notification");
        String message = (String) notificationData.getOrDefault("message", "");
        String type = (String) notificationData.getOrDefault("type", "TENANT");
        String priority = (String) notificationData.getOrDefault("priority", "MEDIUM");

        NotificationData notification = new NotificationData(type, title, message, null, tenantId);
        notification.setPriority(priority);
        notification.setMetadata(notificationData);

        // Store tenant notification
        tenantNotifications.computeIfAbsent(tenantId, k -> new HashMap<>())
                .put(notification.getId(), notification);

        // Send real-time notification
        realTimeNotificationService.sendTenantNotification(tenantId, "notifications", convertToMap(notification));

        log.info("Tenant notification sent to tenant: {}", tenantId);
        return convertToMap(notification);
    }

    /**
     * Send notification to all tenants
     */
    public Map<String, Object> sendToAllTenants(Map<String, Object> notificationData) {
        String title = (String) notificationData.getOrDefault("title", "System Notification");
        String message = (String) notificationData.getOrDefault("message", "");
        String type = (String) notificationData.getOrDefault("type", "SYSTEM");
        String priority = (String) notificationData.getOrDefault("priority", "HIGH");

        NotificationData notification = new NotificationData(type, title, message, null, "ALL");
        notification.setPriority(priority);
        notification.setMetadata(notificationData);

        // Send real-time broadcast
        realTimeNotificationService.broadcastNotification("system", convertToMap(notification));

        log.info("Broadcast notification sent to all tenants");
        return convertToMap(notification);
    }

    /**
     * Mark notification as read
     */
    public Map<String, Object> markAsRead(UUID notificationId, String tenantId) {
        // Check user notifications
        for (Map<String, NotificationData> userNotifs : userNotifications.values()) {
            NotificationData notif = userNotifs.get(notificationId.toString());
            if (notif != null && notif.getTenantId().equals(tenantId)) {
                notif.setStatus("READ");
                notif.setReadAt(LocalDateTime.now());
                return convertToMap(notif);
            }
        }

        // Check tenant notifications
        Map<String, NotificationData> tenantNotifs = tenantNotifications.get(tenantId);
        if (tenantNotifs != null) {
            NotificationData notif = tenantNotifs.get(notificationId.toString());
            if (notif != null) {
                notif.setStatus("READ");
                notif.setReadAt(LocalDateTime.now());
                return convertToMap(notif);
            }
        }

        throw new RuntimeException("Notification not found: " + notificationId);
    }

    /**
     * Mark multiple notifications as read
     */
    public Map<String, Object> markMultipleAsRead(List<UUID> notificationIds, String tenantId) {
        int markedCount = 0;
        List<String> markedIds = new ArrayList<>();

        for (UUID notificationId : notificationIds) {
            try {
                markAsRead(notificationId, tenantId);
                markedCount++;
                markedIds.add(notificationId.toString());
            } catch (Exception e) {
                log.warn("Failed to mark notification as read: {}", notificationId, e);
            }
        }

        return Map.of(
                "markedCount", markedCount,
                "markedIds", markedIds,
                "totalRequested", notificationIds.size()
        );
    }

    /**
     * Delete notification
     */
    public void deleteNotification(UUID notificationId, String tenantId) {
        // Check user notifications
        for (Map<String, NotificationData> userNotifs : userNotifications.values()) {
            if (userNotifs.remove(notificationId.toString()) != null) {
                log.info("User notification deleted: {}", notificationId);
                return;
            }
        }

        // Check tenant notifications
        Map<String, NotificationData> tenantNotifs = tenantNotifications.get(tenantId);
        if (tenantNotifs != null && tenantNotifs.remove(notificationId.toString()) != null) {
            log.info("Tenant notification deleted: {}", notificationId);
            return;
        }

        throw new RuntimeException("Notification not found: " + notificationId);
    }

    /**
     * Delete multiple notifications
     */
    public Map<String, Object> deleteMultipleNotifications(List<UUID> notificationIds, String tenantId) {
        int deletedCount = 0;
        List<String> deletedIds = new ArrayList<>();

        for (UUID notificationId : notificationIds) {
            try {
                deleteNotification(notificationId, tenantId);
                deletedCount++;
                deletedIds.add(notificationId.toString());
            } catch (Exception e) {
                log.warn("Failed to delete notification: {}", notificationId, e);
            }
        }

        return Map.of(
                "deletedCount", deletedCount,
                "deletedIds", deletedIds,
                "totalRequested", notificationIds.size()
        );
    }

    /**
     * Get notification statistics
     */
    public Map<String, Object> getNotificationStats(String tenantId, LocalDateTime startDate, LocalDateTime endDate) {
        int totalNotifications = 0;
        int unreadCount = 0;
        int readCount = 0;
        Map<String, Integer> typeCounts = new HashMap<>();
        Map<String, Integer> priorityCounts = new HashMap<>();

        // Count user notifications
        for (Map<String, NotificationData> userNotifs : userNotifications.values()) {
            for (NotificationData notif : userNotifs.values()) {
                if (notif.getTenantId().equals(tenantId) && isInDateRange(notif.getCreatedAt(), startDate, endDate)) {
                    totalNotifications++;
                    if ("UNREAD".equals(notif.getStatus())) {
                        unreadCount++;
                    } else {
                        readCount++;
                    }
                    
                    typeCounts.merge(notif.getType(), 1, Integer::sum);
                    priorityCounts.merge(notif.getPriority(), 1, Integer::sum);
                }
            }
        }

        // Count tenant notifications
        Map<String, NotificationData> tenantNotifs = tenantNotifications.get(tenantId);
        if (tenantNotifs != null) {
            for (NotificationData notif : tenantNotifs.values()) {
                if (isInDateRange(notif.getCreatedAt(), startDate, endDate)) {
                    totalNotifications++;
                    if ("UNREAD".equals(notif.getStatus())) {
                        unreadCount++;
                    } else {
                        readCount++;
                    }
                    
                    typeCounts.merge(notif.getType(), 1, Integer::sum);
                    priorityCounts.merge(notif.getPriority(), 1, Integer::sum);
                }
            }
        }

        return Map.of(
                "totalNotifications", totalNotifications,
                "unreadCount", unreadCount,
                "readCount", readCount,
                "typeCounts", typeCounts,
                "priorityCounts", priorityCounts,
                "startDate", startDate,
                "endDate", endDate,
                "tenantId", tenantId
        );
    }

    /**
     * Get user notification preferences
     */
    public Map<String, Object> getUserPreferences(UUID userId, String tenantId) {
        String key = userId.toString() + "_" + tenantId;
        return userPreferences.getOrDefault(key, Map.of(
                "emailNotifications", true,
                "pushNotifications", true,
                "smsNotifications", false,
                "notificationTypes", List.of("GENERAL", "ALERT", "SYSTEM"),
                "quietHours", Map.of(
                        "enabled", false,
                        "startTime", "22:00",
                        "endTime", "08:00"
                )
        ));
    }

    /**
     * Update user notification preferences
     */
    public Map<String, Object> updateUserPreferences(UUID userId, Map<String, Object> preferences, String tenantId) {
        String key = userId.toString() + "_" + tenantId;
        Map<String, Object> currentPrefs = new HashMap<>(getUserPreferences(userId, tenantId));
        currentPrefs.putAll(preferences);
        userPreferences.put(key, currentPrefs);
        
        log.info("User preferences updated for user: {} in tenant: {}", userId, tenantId);
        return currentPrefs;
    }

    /**
     * Get notification templates
     */
    public List<Map<String, Object>> getNotificationTemplates(String tenantId, String type) {
        List<NotificationTemplate> templates = notificationTemplates.getOrDefault(tenantId, new ArrayList<>());
        
        if (type != null) {
            templates = templates.stream()
                    .filter(template -> template.getType().equals(type))
                    .toList();
        }

        return templates.stream()
                .map(this::convertTemplateToMap)
                .toList();
    }

    /**
     * Get active connections count
     */
    public int getActiveConnectionsCount() {
        // This would typically come from WebSocket service
        return realTimeNotificationService.getUserSubscriptions("system").size();
    }

    // Private helper methods

    private Map<String, Object> convertToMap(NotificationData notification) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", notification.getId());
        map.put("type", notification.getType());
        map.put("title", notification.getTitle());
        map.put("message", notification.getMessage());
        map.put("status", notification.getStatus());
        map.put("priority", notification.getPriority());
        map.put("recipientId", notification.getRecipientId());
        map.put("tenantId", notification.getTenantId());
        map.put("createdAt", notification.getCreatedAt());
        map.put("readAt", notification.getReadAt());
        map.put("metadata", notification.getMetadata());
        return map;
    }

    private Map<String, Object> convertTemplateToMap(NotificationTemplate template) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", template.getId());
        map.put("name", template.getName());
        map.put("type", template.getType());
        map.put("title", template.getTitle());
        map.put("message", template.getMessage());
        map.put("tenantId", template.getTenantId());
        map.put("variables", template.getVariables());
        return map;
    }

    private boolean isInDateRange(LocalDateTime date, LocalDateTime startDate, LocalDateTime endDate) {
        if (startDate != null && date.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && date.isAfter(endDate)) {
            return false;
        }
        return true;
    }

    /**
     * Initialize default templates for a tenant
     */
    public void initializeDefaultTemplates(String tenantId) {
        List<NotificationTemplate> templates = new ArrayList<>();
        
        templates.add(new NotificationTemplate(
                "Low Stock Alert",
                "ALERT",
                "Low Stock Alert",
                "Product {productName} (SKU: {sku}) is running low on stock at {warehouseName} - {locationName}. Current quantity: {currentQuantity}, Reorder point: {reorderPoint}",
                tenantId
        ));
        
        templates.add(new NotificationTemplate(
                "Order Status Update",
                "ORDER",
                "Order Status Update",
                "Your {orderType} {orderNumber} has been updated to status: {status}",
                tenantId
        ));
        
        templates.add(new NotificationTemplate(
                "System Maintenance",
                "SYSTEM",
                "System Maintenance",
                "Scheduled maintenance will occur on {date} from {startTime} to {endTime}. Expected downtime: {duration}",
                tenantId
        ));
        
        notificationTemplates.put(tenantId, templates);
        log.info("Default notification templates initialized for tenant: {}", tenantId);
    }
}


