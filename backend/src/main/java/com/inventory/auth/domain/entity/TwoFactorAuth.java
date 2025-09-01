package com.inventory.auth.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "two_factor_auth")
@Data
@EqualsAndHashCode(callSuper = true)
public class TwoFactorAuth extends BaseEntity implements TenantAware {
    
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @Column(name = "secret_key", nullable = false)
    private String secretKey;
    
    @Column(name = "is_enabled", nullable = false)
    private boolean enabled = false;
    
    @Column(name = "backup_codes")
    private String backupCodes; // JSON array of backup codes
    
    @Column(name = "last_used")
    private LocalDateTime lastUsed;
    
    @Column(name = "failed_attempts")
    private int failedAttempts = 0;
    
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;
    
    @Column(name = "qr_code_url")
    private String qrCodeUrl;
    
    @Column(name = "method")
    @Enumerated(EnumType.STRING)
    private TwoFactorMethod method = TwoFactorMethod.TOTP;
    
    @Column(name = "phone_number")
    private String phoneNumber; // For SMS-based 2FA
    
    @Column(name = "email")
    private String email; // For email-based 2FA
    
    public enum TwoFactorMethod {
        TOTP,      // Time-based One-Time Password (Google Authenticator)
        SMS,       // SMS-based codes
        EMAIL,     // Email-based codes
        HARDWARE   // Hardware tokens
    }
    
    public boolean isLocked() {
        return lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil);
    }
    
    public void incrementFailedAttempts() {
        this.failedAttempts++;
        if (this.failedAttempts >= 5) {
            this.lockedUntil = LocalDateTime.now().plusMinutes(30);
        }
    }
    
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }
}
