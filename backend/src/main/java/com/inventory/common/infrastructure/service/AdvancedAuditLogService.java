package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.entity.AdvancedAuditLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvancedAuditLogService {
    
    private final Map<String, List<AdvancedAuditLog>> auditLogs = new ConcurrentHashMap<>();
    private final Map<String, Integer> riskScores = new ConcurrentHashMap<>();
    private final Map<String, List<String>> complianceViolations = new ConcurrentHashMap<>();
    
    /**
     * Log a security event
     */
    public void logSecurityEvent(String tenantId, String userId, String username, 
                                AdvancedAuditLog.AuditAction action, String details, 
                                AdvancedAuditLog.RiskLevel riskLevel, boolean success) {
        
        AdvancedAuditLog auditLog = new AdvancedAuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setAction(action);
        auditLog.setDetails(details);
        auditLog.setRiskLevel(riskLevel);
        auditLog.setSuccess(success);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        // Set retention date based on risk level
        LocalDateTime retentionDate = calculateRetentionDate(riskLevel);
        auditLog.setRetentionDate(retentionDate);
        
        // Add compliance tags based on action
        String[] tags = generateComplianceTags(action, riskLevel);
        auditLog.setComplianceTags(tags);
        
        // Store audit log
        String key = tenantId + "_" + userId;
        auditLogs.computeIfAbsent(key, k -> new ArrayList<>()).add(auditLog);
        
        // Update risk score
        updateRiskScore(key, riskLevel, success);
        
        // Check for compliance violations
        checkComplianceViolations(tenantId, userId, action, riskLevel, success);
        
        // Log to system log
        logAuditEvent(auditLog);
        
        // Trigger alerts for high-risk events
        if (riskLevel == AdvancedAuditLog.RiskLevel.CRITICAL || 
            (riskLevel == AdvancedAuditLog.RiskLevel.HIGH && !success)) {
            triggerSecurityAlert(auditLog);
        }
    }
    
    /**
     * Log data access event
     */
    public void logDataAccess(String tenantId, String userId, String username, 
                             String resourceType, String resourceId, String resourceName,
                             String requestMethod, String requestUrl, String ipAddress,
                             String userAgent, boolean success, Long executionTime) {
        
        AdvancedAuditLog auditLog = new AdvancedAuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setAction(AdvancedAuditLog.AuditAction.DATA_ACCESS);
        auditLog.setResourceType(resourceType);
        auditLog.setResourceId(resourceId);
        auditLog.setResourceName(resourceName);
        auditLog.setRequestMethod(requestMethod);
        auditLog.setRequestUrl(requestUrl);
        auditLog.setIpAddress(ipAddress);
        auditLog.setUserAgent(userAgent);
        auditLog.setSuccess(success);
        auditLog.setExecutionTimeMs(executionTime);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        // Determine risk level based on resource type and access pattern
        AdvancedAuditLog.RiskLevel riskLevel = determineDataAccessRiskLevel(resourceType, success);
        auditLog.setRiskLevel(riskLevel);
        
        // Set retention date
        LocalDateTime retentionDate = calculateRetentionDate(riskLevel);
        auditLog.setRetentionDate(retentionDate);
        
        // Store audit log
        String key = tenantId + "_" + userId;
        auditLogs.computeIfAbsent(key, k -> new ArrayList<>()).add(auditLog);
        
        // Update risk score
        updateRiskScore(key, riskLevel, success);
        
        // Log to system log
        logAuditEvent(auditLog);
    }
    
    /**
     * Log system configuration change
     */
    public void logConfigurationChange(String tenantId, String userId, String username,
                                     String configurationKey, String oldValue, String newValue,
                                     String reason, boolean approved) {
        
        AdvancedAuditLog auditLog = new AdvancedAuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setAction(AdvancedAuditLog.AuditAction.CONFIGURATION_CHANGE);
        auditLog.setDetails(String.format("Configuration change: %s from '%s' to '%s'. Reason: %s. Approved: %s",
                configurationKey, oldValue, newValue, reason, approved));
        auditLog.setRiskLevel(AdvancedAuditLog.RiskLevel.MEDIUM);
        auditLog.setSuccess(approved);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        // Set retention date
        LocalDateTime retentionDate = calculateRetentionDate(AdvancedAuditLog.RiskLevel.MEDIUM);
        auditLog.setRetentionDate(retentionDate);
        
        // Store audit log
        String key = tenantId + "_" + userId;
        auditLogs.computeIfAbsent(key, k -> new ArrayList<>()).add(auditLog);
        
        // Log to system log
        logAuditEvent(auditLog);
    }
    
    /**
     * Log suspicious activity
     */
    public void logSuspiciousActivity(String tenantId, String userId, String username,
                                    String activityType, String details, String ipAddress,
                                    String userAgent, AdvancedAuditLog.RiskLevel riskLevel) {
        
        AdvancedAuditLog auditLog = new AdvancedAuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setAction(AdvancedAuditLog.AuditAction.SUSPICIOUS_ACTIVITY);
        auditLog.setDetails(details);
        auditLog.setRiskLevel(riskLevel);
        auditLog.setSuccess(false);
        auditLog.setIpAddress(ipAddress);
        auditLog.setUserAgent(userAgent);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        // Set retention date
        LocalDateTime retentionDate = calculateRetentionDate(riskLevel);
        auditLog.setRetentionDate(retentionDate);
        
        // Store audit log
        String key = tenantId + "_" + userId;
        auditLogs.computeIfAbsent(key, k -> new ArrayList<>()).add(auditLog);
        
        // Update risk score
        updateRiskScore(key, riskLevel, false);
        
        // Log to system log
        logAuditEvent(auditLog);
        
        // Trigger immediate security alert
        triggerSecurityAlert(auditLog);
    }
    
    /**
     * Get audit logs for a user
     */
    public List<AdvancedAuditLog> getUserAuditLogs(String tenantId, String userId, 
                                                  LocalDateTime startDate, LocalDateTime endDate,
                                                  AdvancedAuditLog.AuditAction action,
                                                  AdvancedAuditLog.RiskLevel riskLevel) {
        
        String key = tenantId + "_" + userId;
        List<AdvancedAuditLog> userLogs = auditLogs.getOrDefault(key, new ArrayList<>());
        
        return userLogs.stream()
                .filter(log -> (startDate == null || log.getCreatedAt().isAfter(startDate)) &&
                              (endDate == null || log.getCreatedAt().isBefore(endDate)) &&
                              (action == null || log.getAction() == action) &&
                              (riskLevel == null || log.getRiskLevel() == riskLevel))
                .sorted(Comparator.comparing(AdvancedAuditLog::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
    
    /**
     * Get audit logs for a tenant
     */
    public List<AdvancedAuditLog> getTenantAuditLogs(String tenantId, 
                                                    LocalDateTime startDate, LocalDateTime endDate,
                                                    AdvancedAuditLog.AuditAction action,
                                                    AdvancedAuditLog.RiskLevel riskLevel) {
        
        return auditLogs.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(tenantId + "_"))
                .flatMap(entry -> entry.getValue().stream())
                .filter(log -> (startDate == null || log.getCreatedAt().isAfter(startDate)) &&
                              (endDate == null || log.getCreatedAt().isBefore(endDate)) &&
                              (action == null || log.getAction() == action) &&
                              (riskLevel == null || log.getRiskLevel() == riskLevel))
                .sorted(Comparator.comparing(AdvancedAuditLog::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
    
    /**
     * Get risk score for a user
     */
    public int getUserRiskScore(String tenantId, String userId) {
        String key = tenantId + "_" + userId;
        return riskScores.getOrDefault(key, 0);
    }
    
    /**
     * Get compliance violations for a user
     */
    public List<String> getUserComplianceViolations(String tenantId, String userId) {
        String key = tenantId + "_" + userId;
        return complianceViolations.getOrDefault(key, new ArrayList<>());
    }
    
    /**
     * Generate compliance report
     */
    public Map<String, Object> generateComplianceReport(String tenantId, 
                                                       LocalDateTime startDate, LocalDateTime endDate) {
        
        List<AdvancedAuditLog> logs = getTenantAuditLogs(tenantId, startDate, endDate, null, null);
        
        Map<String, Object> report = new HashMap<>();
        report.put("tenantId", tenantId);
        report.put("startDate", startDate);
        report.put("endDate", endDate);
        report.put("totalEvents", logs.size());
        
        // Event counts by action
        Map<AdvancedAuditLog.AuditAction, Long> actionCounts = logs.stream()
                .collect(Collectors.groupingBy(AdvancedAuditLog::getAction, Collectors.counting()));
        report.put("actionCounts", actionCounts);
        
        // Risk level distribution
        Map<AdvancedAuditLog.RiskLevel, Long> riskLevelCounts = logs.stream()
                .collect(Collectors.groupingBy(AdvancedAuditLog::getRiskLevel, Collectors.counting()));
        report.put("riskLevelCounts", riskLevelCounts);
        
        // Success/failure rates
        long successCount = logs.stream().filter(AdvancedAuditLog::isSuccess).count();
        long failureCount = logs.size() - successCount;
        report.put("successRate", (double) successCount / logs.size());
        report.put("failureRate", (double) failureCount / logs.size());
        
        // High-risk events
        List<AdvancedAuditLog> highRiskEvents = logs.stream()
                .filter(log -> log.getRiskLevel() == AdvancedAuditLog.RiskLevel.HIGH || 
                              log.getRiskLevel() == AdvancedAuditLog.RiskLevel.CRITICAL)
                .collect(Collectors.toList());
        report.put("highRiskEvents", highRiskEvents);
        
        // Compliance violations
        List<String> violations = logs.stream()
                .filter(log -> !log.isSuccess() && log.getRiskLevel() == AdvancedAuditLog.RiskLevel.HIGH)
                .map(AdvancedAuditLog::getDetails)
                .collect(Collectors.toList());
        report.put("complianceViolations", violations);
        
        return report;
    }
    
    /**
     * Clean up expired audit logs
     */
    public void cleanupExpiredLogs() {
        LocalDateTime now = LocalDateTime.now();
        
        auditLogs.forEach((key, logs) -> {
            logs.removeIf(log -> log.isRetentionExpired());
        });
        
        // Remove empty user entries
        auditLogs.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        
        log.info("Cleanup completed. Remaining audit logs: {}", 
                auditLogs.values().stream().mapToInt(List::size).sum());
    }
    
    // Private helper methods
    
    private LocalDateTime calculateRetentionDate(AdvancedAuditLog.RiskLevel riskLevel) {
        LocalDateTime now = LocalDateTime.now();
        
        switch (riskLevel) {
            case LOW:
                return now.plusYears(1);
            case MEDIUM:
                return now.plusYears(3);
            case HIGH:
                return now.plusYears(7);
            case CRITICAL:
                return now.plusYears(10);
            default:
                return now.plusYears(1);
        }
    }
    
    private String[] generateComplianceTags(AdvancedAuditLog.AuditAction action, 
                                          AdvancedAuditLog.RiskLevel riskLevel) {
        
        List<String> tags = new ArrayList<>();
        
        // Add action-based tags
        switch (action) {
            case LOGIN:
            case LOGOUT:
            case LOGIN_FAILED:
                tags.add("AUTHENTICATION");
                break;
            case TWO_FACTOR_ENABLE:
            case TWO_FACTOR_DISABLE:
            case TWO_FACTOR_VERIFY:
                tags.add("MULTI_FACTOR_AUTH");
                break;
            case DATA_ACCESS:
            case DATA_MODIFICATION:
                tags.add("DATA_PROTECTION");
                break;
            case CONFIGURATION_CHANGE:
                tags.add("SYSTEM_SECURITY");
                break;
            case SUSPICIOUS_ACTIVITY:
                tags.add("SECURITY_MONITORING");
                break;
        }
        
        // Add risk-based tags
        if (riskLevel == AdvancedAuditLog.RiskLevel.HIGH || 
            riskLevel == AdvancedAuditLog.RiskLevel.CRITICAL) {
            tags.add("HIGH_RISK");
        }
        
        return tags.toArray(new String[0]);
    }
    
    private void updateRiskScore(String key, AdvancedAuditLog.RiskLevel riskLevel, boolean success) {
        int currentScore = riskScores.getOrDefault(key, 0);
        int scoreChange = 0;
        
        if (!success) {
            switch (riskLevel) {
                case LOW:
                    scoreChange = 5;
                    break;
                case MEDIUM:
                    scoreChange = 15;
                    break;
                case HIGH:
                    scoreChange = 30;
                    break;
                case CRITICAL:
                    scoreChange = 50;
                    break;
            }
        } else {
            // Reduce risk score for successful operations
            scoreChange = -2;
        }
        
        int newScore = Math.max(0, Math.min(100, currentScore + scoreChange));
        riskScores.put(key, newScore);
    }
    
    private void checkComplianceViolations(String tenantId, String userId, 
                                         AdvancedAuditLog.AuditAction action,
                                         AdvancedAuditLog.RiskLevel riskLevel, boolean success) {
        
        if (!success && riskLevel == AdvancedAuditLog.RiskLevel.HIGH) {
            String key = tenantId + "_" + userId;
            String violation = String.format("%s: %s at %s", action, 
                    "High-risk operation failed", LocalDateTime.now());
            
            complianceViolations.computeIfAbsent(key, k -> new ArrayList<>()).add(violation);
        }
    }
    
    private AdvancedAuditLog.RiskLevel determineDataAccessRiskLevel(String resourceType, boolean success) {
        if (!success) {
            return AdvancedAuditLog.RiskLevel.HIGH;
        }
        
        // Determine risk based on resource type
        switch (resourceType.toLowerCase()) {
            case "user":
            case "role":
            case "permission":
                return AdvancedAuditLog.RiskLevel.MEDIUM;
            case "audit_log":
            case "system_config":
                return AdvancedAuditLog.RiskLevel.HIGH;
            default:
                return AdvancedAuditLog.RiskLevel.LOW;
        }
    }
    
    private void logAuditEvent(AdvancedAuditLog auditLog) {
        String level = auditLog.getRiskLevel() == AdvancedAuditLog.RiskLevel.CRITICAL ? "ERROR" : "INFO";
        log.atLevel(org.slf4j.event.Level.valueOf(level))
           .log("AUDIT: {} - User: {} - Action: {} - Risk: {} - Success: {} - Details: {}",
                auditLog.getTenantId(), auditLog.getUsername(), auditLog.getAction(),
                auditLog.getRiskLevel(), auditLog.isSuccess(), auditLog.getDetails());
    }
    
    private void triggerSecurityAlert(AdvancedAuditLog auditLog) {
        // In production, implement actual security alert system
        log.warn("SECURITY ALERT TRIGGERED: {} - User: {} - Action: {} - Risk: {} - Details: {}",
                auditLog.getTenantId(), auditLog.getUsername(), auditLog.getAction(),
                auditLog.getRiskLevel(), auditLog.getDetails());
    }
}
