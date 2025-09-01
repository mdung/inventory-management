package com.inventory.common.infrastructure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service for handling Server-Sent Events (SSE) for real-time streaming updates.
 * Provides streaming data for dashboards, notifications, and live updates.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServerSentEventsService {

    private final Map<String, CopyOnWriteArrayList<SseEmitter>> tenantEmitters = new ConcurrentHashMap<>();
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> userEmitters = new ConcurrentHashMap<>();
    private final Map<String, CopyOnWriteArrayList<SseEmitter>> dashboardEmitters = new ConcurrentHashMap<>();
    
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    /**
     * Create SSE emitter for a tenant.
     */
    public SseEmitter createTenantEmitter(String tenantId) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        
        tenantEmitters.computeIfAbsent(tenantId, k -> new CopyOnWriteArrayList<>()).add(emitter);
        
        emitter.onCompletion(() -> removeTenantEmitter(tenantId, emitter));
        emitter.onTimeout(() -> removeTenantEmitter(tenantId, emitter));
        emitter.onError((ex) -> removeTenantEmitter(tenantId, emitter));
        
        // Send initial connection confirmation
        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Map.of(
                            "type", "CONNECTION_ESTABLISHED",
                            "tenantId", tenantId,
                            "timestamp", System.currentTimeMillis()
                    )));
        } catch (IOException e) {
            log.error("Failed to send initial connection message to tenant: {}", tenantId, e);
        }
        
        log.info("Created SSE emitter for tenant: {}", tenantId);
        return emitter;
    }

    /**
     * Create SSE emitter for a specific user.
     */
    public SseEmitter createUserEmitter(String tenantId, String userId) {
        String key = tenantId + ":" + userId;
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        
        userEmitters.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(emitter);
        
        emitter.onCompletion(() -> removeUserEmitter(key, emitter));
        emitter.onTimeout(() -> removeUserEmitter(key, emitter));
        emitter.onError((ex) -> removeUserEmitter(key, emitter));
        
        // Send initial connection confirmation
        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Map.of(
                            "type", "USER_CONNECTION_ESTABLISHED",
                            "tenantId", tenantId,
                            "userId", userId,
                            "timestamp", System.currentTimeMillis()
                    )));
        } catch (IOException e) {
            log.error("Failed to send initial connection message to user: {}", key, e);
        }
        
        log.info("Created SSE emitter for user: {}", key);
        return emitter;
    }

    /**
     * Create SSE emitter for dashboard updates.
     */
    public SseEmitter createDashboardEmitter(String tenantId, String dashboardType) {
        String key = tenantId + ":" + dashboardType;
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        
        dashboardEmitters.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(emitter);
        
        emitter.onCompletion(() -> removeDashboardEmitter(key, emitter));
        emitter.onTimeout(() -> removeDashboardEmitter(key, emitter));
        emitter.onError((ex) -> removeDashboardEmitter(key, emitter));
        
        // Send initial dashboard data
        try {
            emitter.send(SseEmitter.event()
                    .name("dashboard-data")
                    .data(Map.of(
                            "type", "DASHBOARD_INITIALIZED",
                            "tenantId", tenantId,
                            "dashboardType", dashboardType,
                            "timestamp", System.currentTimeMillis()
                    )));
        } catch (IOException e) {
            log.error("Failed to send initial dashboard data to: {}", key, e);
        }
        
        log.info("Created SSE emitter for dashboard: {}", key);
        return emitter;
    }

    /**
     * Send event to all tenants.
     */
    public void sendToAllTenants(String eventName, Object data) {
        tenantEmitters.forEach((tenantId, emitters) -> {
            emitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(eventName)
                            .data(data));
                    return false;
                } catch (IOException e) {
                    log.warn("Failed to send event to tenant: {}", tenantId, e);
                    return true;
                }
            });
        });
    }

    /**
     * Send event to a specific tenant.
     */
    public void sendToTenant(String tenantId, String eventName, Object data) {
        CopyOnWriteArrayList<SseEmitter> emitters = tenantEmitters.get(tenantId);
        if (emitters != null) {
            emitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(eventName)
                            .data(data));
                    return false;
                } catch (IOException e) {
                    log.warn("Failed to send event to tenant: {}", tenantId, e);
                    return true;
                }
            });
        }
    }

    /**
     * Send event to a specific user.
     */
    public void sendToUser(String tenantId, String userId, String eventName, Object data) {
        String key = tenantId + ":" + userId;
        CopyOnWriteArrayList<SseEmitter> emitters = userEmitters.get(key);
        if (emitters != null) {
            emitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(eventName)
                            .data(data));
                    return false;
                } catch (IOException e) {
                    log.warn("Failed to send event to user: {}", key, e);
                    return true;
                }
            });
        }
    }

    /**
     * Send dashboard update to all subscribers of a specific dashboard type.
     */
    public void sendDashboardUpdate(String tenantId, String dashboardType, String eventName, Object data) {
        String key = tenantId + ":" + dashboardType;
        CopyOnWriteArrayList<SseEmitter> emitters = dashboardEmitters.get(key);
        if (emitters != null) {
            emitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name(eventName)
                            .data(data));
                    return false;
                } catch (IOException e) {
                    log.warn("Failed to send dashboard update to: {}", key, e);
                    return true;
                }
            });
        }
    }

    /**
     * Send heartbeat to keep connections alive.
     */
    public void startHeartbeat() {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                sendToAllTenants("heartbeat", Map.of(
                        "type", "HEARTBEAT",
                        "timestamp", System.currentTimeMillis()
                ));
            } catch (Exception e) {
                log.error("Error sending heartbeat", e);
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    /**
     * Send real-time inventory update.
     */
    public void sendInventoryUpdate(String tenantId, Object inventoryData) {
        sendToTenant(tenantId, "inventory-update", Map.of(
                "type", "INVENTORY_UPDATE",
                "data", inventoryData,
                "timestamp", System.currentTimeMillis()
        ));
        
        // Also send to inventory dashboard subscribers
        sendDashboardUpdate(tenantId, "inventory", "inventory-update", inventoryData);
    }

    /**
     * Send real-time order update.
     */
    public void sendOrderUpdate(String tenantId, Object orderData) {
        sendToTenant(tenantId, "order-update", Map.of(
                "type", "ORDER_UPDATE",
                "data", orderData,
                "timestamp", System.currentTimeMillis()
        ));
        
        // Also send to orders dashboard subscribers
        sendDashboardUpdate(tenantId, "orders", "order-update", orderData);
    }

    /**
     * Send real-time stock alert.
     */
    public void sendStockAlert(String tenantId, String userId, Object alertData) {
        if (userId != null) {
            sendToUser(tenantId, userId, "stock-alert", Map.of(
                    "type", "STOCK_ALERT",
                    "data", alertData,
                    "timestamp", System.currentTimeMillis()
            ));
        } else {
            sendToTenant(tenantId, "stock-alert", Map.of(
                    "type", "STOCK_ALERT",
                    "data", alertData,
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * Send collaborative update (for real-time collaboration features).
     */
    public void sendCollaborativeUpdate(String tenantId, String userId, String operation, Object data) {
        // Send to all users in the tenant except the sender
        userEmitters.forEach((key, emitters) -> {
            if (key.startsWith(tenantId + ":") && !key.equals(tenantId + ":" + userId)) {
                emitters.removeIf(emitter -> {
                    try {
                        emitter.send(SseEmitter.event()
                                .name("collaborative-update")
                                .data(Map.of(
                                        "type", "COLLABORATIVE_UPDATE",
                                        "userId", userId,
                                        "operation", operation,
                                        "data", data,
                                        "timestamp", System.currentTimeMillis()
                                )));
                        return false;
                    } catch (IOException e) {
                        log.warn("Failed to send collaborative update to: {}", key, e);
                        return true;
                    }
                });
            }
        });
    }

    private void removeTenantEmitter(String tenantId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = tenantEmitters.get(tenantId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                tenantEmitters.remove(tenantId);
            }
        }
        log.debug("Removed SSE emitter for tenant: {}", tenantId);
    }

    private void removeUserEmitter(String key, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = userEmitters.get(key);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                userEmitters.remove(key);
            }
        }
        log.debug("Removed SSE emitter for user: {}", key);
    }

    private void removeDashboardEmitter(String key, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = dashboardEmitters.get(key);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                dashboardEmitters.remove(key);
            }
        }
        log.debug("Removed SSE emitter for dashboard: {}", key);
    }

    /**
     * Get connection statistics.
     */
    public Map<String, Object> getConnectionStats() {
        return Map.of(
                "tenantConnections", tenantEmitters.size(),
                "userConnections", userEmitters.size(),
                "dashboardConnections", dashboardEmitters.size(),
                "totalConnections", tenantEmitters.values().stream().mapToInt(CopyOnWriteArrayList::size).sum() +
                                 userEmitters.values().stream().mapToInt(CopyOnWriteArrayList::size).sum() +
                                 dashboardEmitters.values().stream().mapToInt(CopyOnWriteArrayList::size).sum()
        );
    }
}


