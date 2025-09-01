package com.inventory.auth.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_sessions")
@Data
@EqualsAndHashCode(callSuper = true)
public class UserSession extends BaseEntity implements TenantAware {
    
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "username")
    private String username;
    
    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;
    
    @Column(name = "jwt_token")
    private String jwtToken;
    
    @Column(name = "refresh_token")
    private String refreshToken;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "device_info")
    private String deviceInfo; // Device type, OS, browser
    
    @Column(name = "geolocation")
    private String geolocation; // Country, City, etc.
    
    @Column(name = "login_time", nullable = false)
    private LocalDateTime loginTime;
    
    @Column(name = "last_activity")
    private LocalDateTime lastActivity;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "logout_time")
    private LocalDateTime logoutTime;
    
    @Column(name = "session_status", nullable = false)
    @Enumerated(EnumType.STRING)
    private SessionStatus status = SessionStatus.ACTIVE;
    
    @Column(name = "session_type")
    @Enumerated(EnumType.STRING)
    private SessionType sessionType = SessionType.WEB;
    
    @Column(name = "two_factor_verified")
    private boolean twoFactorVerified = false;
    
    @Column(name = "concurrent_sessions_allowed")
    private boolean concurrentSessionsAllowed = true;
    
    @Column(name = "force_logout_reason")
    private String forceLogoutReason;
    
    @Column(name = "risk_score")
    private Integer riskScore = 0;
    
    @Column(name = "suspicious_activity_detected")
    private boolean suspiciousActivityDetected = false;
    
    @Column(name = "compliance_tags")
    private String complianceTags; // JSON array of compliance tags
    
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON string with additional session data
    
    public enum SessionStatus {
        ACTIVE,         // Session is active and valid
        EXPIRED,        // Session has expired
        LOGGED_OUT,     // User manually logged out
        FORCE_LOGGED_OUT, // Session terminated by admin/system
        SUSPENDED,      // Session suspended due to suspicious activity
        INVALIDATED     // Session invalidated due to security concerns
    }
    
    public enum SessionType {
        WEB,            // Web browser session
        MOBILE,         // Mobile app session
        API,            // API client session
        DESKTOP,        // Desktop application session
        TERMINAL        // Terminal/CLI session
    }
    
    public boolean isActive() {
        return status == SessionStatus.ACTIVE && 
               !isExpired() && 
               !suspiciousActivityDetected;
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isInactive() {
        return lastActivity != null && 
               LocalDateTime.now().isAfter(lastActivity.plusMinutes(30));
    }
    
    public void updateActivity() {
        this.lastActivity = LocalDateTime.now();
    }
    
    public void markAsSuspicious(String reason) {
        this.suspiciousActivityDetected = true;
        this.status = SessionStatus.SUSPENDED;
        this.forceLogoutReason = reason;
        this.riskScore = Math.min(100, this.riskScore + 25);
    }
    
    public void forceLogout(String reason) {
        this.status = SessionStatus.FORCE_LOGGED_OUT;
        this.logoutTime = LocalDateTime.now();
        this.forceLogoutReason = reason;
    }
    
    public void logout() {
        this.status = SessionStatus.LOGGED_OUT;
        this.logoutTime = LocalDateTime.now();
    }
    
    public long getSessionDuration() {
        LocalDateTime endTime = logoutTime != null ? logoutTime : LocalDateTime.now();
        return java.time.Duration.between(loginTime, endTime).toMinutes();
    }
    
    public void setComplianceTags(String... tags) {
        if (tags != null && tags.length > 0) {
            this.complianceTags = "[" + String.join(",", tags) + "]";
        }
    }
    
    public void setMetadata(String key, String value) {
        // In production, implement proper JSON metadata management
        if (this.metadata == null) {
            this.metadata = "{}";
        }
        // Simplified metadata handling - in production, use proper JSON library
    }
}
