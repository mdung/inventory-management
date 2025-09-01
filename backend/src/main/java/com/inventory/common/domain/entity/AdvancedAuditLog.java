package com.inventory.common.domain.entity;

import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "advanced_audit_logs")
@Data
@EqualsAndHashCode(callSuper = true)
public class AdvancedAuditLog extends BaseEntity implements TenantAware {
    
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "action", nullable = false)
    @Enumerated(EnumType.STRING)
    private AuditAction action;
    
    @Column(name = "resource_type")
    private String resourceType;
    
    @Column(name = "resource_id")
    private String resourceId;
    
    @Column(name = "resource_name")
    private String resourceName;
    
    @Column(name = "details", columnDefinition = "TEXT")
    private String details; // JSON string with additional details
    
    @Column(name = "risk_level")
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.LOW;
    
    @Column(name = "success", nullable = false)
    private boolean success = true;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
    
    @Column(name = "request_method")
    private String requestMethod;
    
    @Column(name = "request_url")
    private String requestUrl;
    
    @Column(name = "request_headers", columnDefinition = "TEXT")
    private String requestHeaders; // JSON string
    
    @Column(name = "request_body", columnDefinition = "TEXT")
    private String requestBody;
    
    @Column(name = "response_status")
    private Integer responseStatus;
    
    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;
    
    @Column(name = "geolocation")
    private String geolocation; // Country, City, etc.
    
    @Column(name = "device_info")
    private String deviceInfo; // Device type, OS, browser
    
    @Column(name = "compliance_tags")
    private String complianceTags; // JSON array of compliance tags
    
    @Column(name = "retention_date")
    private LocalDateTime retentionDate;
    
    @Column(name = "archived")
    private boolean archived = false;
    
    public enum AuditAction {
        // Authentication & Authorization
        LOGIN, LOGOUT, LOGIN_FAILED, PASSWORD_CHANGE, PASSWORD_RESET,
        TWO_FACTOR_ENABLE, TWO_FACTOR_DISABLE, TWO_FACTOR_VERIFY,
        ROLE_ASSIGN, ROLE_REVOKE, PERMISSION_GRANT, PERMISSION_REVOKE,
        
        // Data Access
        CREATE, READ, UPDATE, DELETE, EXPORT, IMPORT,
        BULK_OPERATION, DATA_ACCESS, DATA_MODIFICATION,
        
        // System Operations
        CONFIGURATION_CHANGE, SYSTEM_MAINTENANCE, BACKUP, RESTORE,
        INTEGRATION_ACCESS, API_ACCESS, FILE_UPLOAD, FILE_DOWNLOAD,
        
        // Security Events
        SUSPICIOUS_ACTIVITY, BRUTE_FORCE_ATTEMPT, UNUSUAL_ACCESS,
        DATA_LEAK_ATTEMPT, UNAUTHORIZED_ACCESS, SESSION_HIJACKING,
        
        // Compliance
        AUDIT_REPORT_GENERATED, COMPLIANCE_CHECK, DATA_RETENTION,
        PRIVACY_REQUEST, DATA_EXPORT_REQUEST, LEGAL_HOLD
    }
    
    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }
    
    public void setRequestHeaders(Map<String, String> headers) {
        if (headers != null) {
            // Remove sensitive headers before storing
            headers.remove("authorization");
            headers.remove("cookie");
            headers.remove("x-api-key");
            this.requestHeaders = headers.toString();
        }
    }
    
    public void setComplianceTags(String... tags) {
        if (tags != null && tags.length > 0) {
            this.complianceTags = "[" + String.join(",", tags) + "]";
        }
    }
    
    public boolean isRetentionExpired() {
        return retentionDate != null && LocalDateTime.now().isAfter(retentionDate);
    }
    
    public boolean requiresImmediateAttention() {
        return riskLevel == RiskLevel.CRITICAL || 
               (riskLevel == RiskLevel.HIGH && !success);
    }
}
