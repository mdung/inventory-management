package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.service.RealTimeNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

/**
 * WebSocket controller for handling real-time messaging.
 * Manages user subscriptions and message routing.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final RealTimeNotificationService notificationService;

    /**
     * Handle user subscription to a topic.
     */
    @MessageMapping("/subscribe")
    @SendToUser("/queue/subscription")
    public Map<String, Object> subscribeToTopic(
            @Payload Map<String, String> subscription,
            Principal principal,
            SimpMessageHeaderAccessor headerAccessor) {
        
        String userId = principal.getName();
        String topic = subscription.get("topic");
        String subscriptionId = subscription.get("subscriptionId");
        
        log.info("User {} subscribing to topic: {} with subscription: {}", userId, topic, subscriptionId);
        
        notificationService.subscribeUser(userId, topic, subscriptionId);
        
        return Map.of(
                "type", "SUBSCRIPTION_CONFIRMED",
                "topic", topic,
                "subscriptionId", subscriptionId,
                "status", "SUBSCRIBED",
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle user unsubscription from a topic.
     */
    @MessageMapping("/unsubscribe")
    @SendToUser("/queue/subscription")
    public Map<String, Object> unsubscribeFromTopic(
            @Payload Map<String, String> subscription,
            Principal principal) {
        
        String userId = principal.getName();
        String topic = subscription.get("topic");
        
        log.info("User {} unsubscribing from topic: {}", userId, topic);
        
        notificationService.unsubscribeUser(userId, topic);
        
        return Map.of(
                "type", "UNSUBSCRIPTION_CONFIRMED",
                "topic", topic,
                "status", "UNSUBSCRIBED",
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle user status updates (online/offline).
     */
    @MessageMapping("/status")
    @SendTo("/topic/user-status")
    public Map<String, Object> updateUserStatus(
            @Payload Map<String, String> statusUpdate,
            Principal principal) {
        
        String userId = principal.getName();
        String status = statusUpdate.get("status");
        
        log.debug("User {} status update: {}", userId, status);
        
        return Map.of(
                "type", "USER_STATUS_UPDATE",
                "userId", userId,
                "status", status,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle user typing indicators in chat-like features.
     */
    @MessageMapping("/typing")
    @SendTo("/topic/typing")
    public Map<String, Object> handleTypingIndicator(
            @Payload Map<String, String> typingData,
            Principal principal) {
        
        String userId = principal.getName();
        String action = typingData.get("action"); // "start" or "stop"
        String context = typingData.get("context");
        
        return Map.of(
                "type", "TYPING_INDICATOR",
                "userId", userId,
                "action", action,
                "context", context,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle user activity tracking.
     */
    @MessageMapping("/activity")
    @SendToUser("/queue/activity")
    public Map<String, Object> trackUserActivity(
            @Payload Map<String, String> activityData,
            Principal principal) {
        
        String userId = principal.getName();
        String activity = activityData.get("activity");
        String details = activityData.get("details");
        
        log.debug("User {} activity: {} - {}", userId, activity, details);
        
        return Map.of(
                "type", "ACTIVITY_TRACKED",
                "activity", activity,
                "details", details,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle user preferences for notifications.
     */
    @MessageMapping("/preferences")
    @SendToUser("/queue/preferences")
    public Map<String, Object> updateUserPreferences(
            @Payload Map<String, Object> preferences,
            Principal principal) {
        
        String userId = principal.getName();
        
        log.debug("User {} updating preferences: {}", userId, preferences);
        
        // Here you would typically save preferences to database
        // For now, just acknowledge the update
        
        return Map.of(
                "type", "PREFERENCES_UPDATED",
                "preferences", preferences,
                "timestamp", System.currentTimeMillis()
        );
    }

    /**
     * Handle ping/pong for connection health monitoring.
     */
    @MessageMapping("/ping")
    @SendToUser("/queue/pong")
    public Map<String, Object> handlePing(
            @Payload Map<String, String> pingData,
            Principal principal) {
        
        String userId = principal.getName();
        String pingId = pingData.get("pingId");
        
        return Map.of(
                "type", "PONG",
                "pingId", pingId,
                "timestamp", System.currentTimeMillis()
        );
    }
}


