package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for sending real-time notifications via WebSocket.
 * Handles broadcasting messages to all users and sending user-specific messages.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RealTimeNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final SimpUserRegistry userRegistry;

    // Store user subscriptions for different notification types
    private final Map<String, Map<String, String>> userSubscriptions = new ConcurrentHashMap<>();

    /**
     * Send notification to all connected users.
     */
    public void broadcastNotification(String topic, Object payload) {
        log.debug("Broadcasting notification to topic: {} with payload: {}", topic, payload);
        messagingTemplate.convertAndSend("/topic/" + topic, payload);
    }

    /**
     * Send notification to a specific user.
     */
    public void sendUserNotification(String userId, String topic, Object payload) {
        log.debug("Sending notification to user: {} on topic: {} with payload: {}", userId, topic, payload);
        messagingTemplate.convertAndSendToUser(userId, "/queue/" + topic, payload);
    }

    /**
     * Send notification to users with specific role.
     */
    public void sendRoleNotification(String role, String topic, Object payload) {
        log.debug("Sending notification to role: {} on topic: {} with payload: {}", role, topic, payload);
        messagingTemplate.convertAndSend("/topic/role/" + role + "/" + topic, payload);
    }

    /**
     * Send notification to users in a specific tenant.
     */
    public void sendTenantNotification(String tenantId, String topic, Object payload) {
        log.debug("Sending notification to tenant: {} on topic: {} with payload: {}", tenantId, topic, payload);
        messagingTemplate.convertAndSend("/topic/tenant/" + tenantId + "/" + topic, payload);
    }

    /**
     * Send low stock alert notification.
     */
    public void sendLowStockAlert(String productName, String productSku, String warehouseName, 
                                 String locationName, String currentQuantity, String reorderPoint) {
        Map<String, Object> alert = Map.of(
                "type", "LOW_STOCK_ALERT",
                "productName", productName,
                "productSku", productSku,
                "warehouseName", warehouseName,
                "locationName", locationName,
                "currentQuantity", currentQuantity,
                "reorderPoint", reorderPoint,
                "timestamp", System.currentTimeMillis()
        );
        
        // Send to all users with inventory management role
        sendRoleNotification("INVENTORY_MANAGER", "alerts", alert);
        sendRoleNotification("WAREHOUSE_MANAGER", "alerts", alert);
    }

    /**
     * Send order status update notification.
     */
    public void sendOrderStatusUpdate(String orderType, String orderNumber, String status, String userId) {
        Map<String, Object> update = Map.of(
                "type", "ORDER_STATUS_UPDATE",
                "orderType", orderType,
                "orderNumber", orderNumber,
                "status", status,
                "timestamp", System.currentTimeMillis()
        );
        
        // Send to specific user and broadcast to relevant roles
        sendUserNotification(userId, "orders", update);
        
        if ("PURCHASE_ORDER".equals(orderType)) {
            sendRoleNotification("PURCHASING_MANAGER", "orders", update);
        } else if ("SALES_ORDER".equals(orderType)) {
            sendRoleNotification("SALES_MANAGER", "orders", update);
        }
    }

    /**
     * Send inventory movement notification.
     */
    public void sendInventoryMovementNotification(String productName, String movementType, 
                                               String quantity, String warehouseName, String locationName) {
        Map<String, Object> movement = Map.of(
                "type", "INVENTORY_MOVEMENT",
                "productName", productName,
                "movementType", movementType,
                "quantity", quantity,
                "warehouseName", warehouseName,
                "locationName", locationName,
                "timestamp", System.currentTimeMillis()
        );
        
        // Broadcast to all inventory-related users
        broadcastNotification("inventory", movement);
    }

    /**
     * Send system notification.
     */
    public void sendSystemNotification(String message, String level, String userId) {
        Map<String, Object> notification = Map.of(
                "type", "SYSTEM_NOTIFICATION",
                "message", message,
                "level", level, // INFO, WARNING, ERROR
                "timestamp", System.currentTimeMillis()
        );
        
        if (userId != null) {
            sendUserNotification(userId, "system", notification);
        } else {
            broadcastNotification("system", notification);
        }
    }

    /**
     * Send dashboard update notification.
     */
    public void sendDashboardUpdate(String metric, Object value, String tenantId) {
        Map<String, Object> update = Map.of(
                "type", "DASHBOARD_UPDATE",
                "metric", metric,
                "value", value,
                "timestamp", System.currentTimeMillis()
        );
        
        sendTenantNotification(tenantId, "dashboard", update);
    }

    /**
     * Subscribe user to a notification topic.
     */
    public void subscribeUser(String userId, String topic, String subscriptionId) {
        userSubscriptions.computeIfAbsent(userId, k -> new ConcurrentHashMap<>())
                .put(topic, subscriptionId);
        log.debug("User {} subscribed to topic: {} with subscription: {}", userId, topic, subscriptionId);
    }

    /**
     * Unsubscribe user from a notification topic.
     */
    public void unsubscribeUser(String userId, String topic) {
        Map<String, String> userTopics = userSubscriptions.get(userId);
        if (userTopics != null) {
            userTopics.remove(topic);
            log.debug("User {} unsubscribed from topic: {}", userId, topic);
        }
    }

    /**
     * Get user's active subscriptions.
     */
    public Map<String, String> getUserSubscriptions(String userId) {
        return userSubscriptions.getOrDefault(userId, Map.of());
    }

    /**
     * Check if user is subscribed to a topic.
     */
    public boolean isUserSubscribed(String userId, String topic) {
        Map<String, String> userTopics = userSubscriptions.get(userId);
        return userTopics != null && userTopics.containsKey(topic);
    }
}


