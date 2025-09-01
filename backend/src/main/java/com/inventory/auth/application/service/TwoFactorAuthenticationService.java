package com.inventory.auth.application.service;

import com.inventory.auth.domain.entity.TwoFactorAuth;
import com.inventory.common.domain.entity.AdvancedAuditLog;
import com.inventory.common.infrastructure.service.AdvancedAuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class TwoFactorAuthenticationService {
    
    private final AdvancedAuditLogService auditLogService;
    
    private final Map<String, TwoFactorAuth> twoFactorConfigs = new ConcurrentHashMap<>();
    private final Map<String, String> pendingCodes = new ConcurrentHashMap<>();
    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    
    private static final int TOTP_DIGITS = 6;
    private static final int TOTP_PERIOD = 30; // seconds
    private static final int BACKUP_CODE_COUNT = 10;
    private static final int BACKUP_CODE_LENGTH = 8;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;
    
    /**
     * Enable 2FA for a user
     */
    public TwoFactorAuth enableTwoFactor(String tenantId, String userId, String username, 
                                       TwoFactorAuth.TwoFactorMethod method, String contact) {
        
        // Check if 2FA is already enabled
        String key = tenantId + "_" + userId;
        if (twoFactorConfigs.containsKey(key) && twoFactorConfigs.get(key).isEnabled()) {
            throw new IllegalStateException("Two-factor authentication is already enabled for this user");
        }
        
        // Generate secret key for TOTP
        String secretKey = generateSecretKey();
        
        // Generate backup codes
        List<String> backupCodes = generateBackupCodes();
        
        // Create 2FA configuration
        TwoFactorAuth twoFactorAuth = new TwoFactorAuth();
        twoFactorAuth.setTenantId(tenantId);
        twoFactorAuth.setUserId(userId);
        twoFactorAuth.setSecretKey(secretKey);
        twoFactorAuth.setEnabled(true);
        twoFactorAuth.setMethod(method);
        twoFactorAuth.setBackupCodes(String.join(",", backupCodes));
        twoFactorAuth.setQrCodeUrl(generateQrCodeUrl(username, secretKey));
        
        // Set contact information based on method
        if (method == TwoFactorAuth.TwoFactorMethod.SMS) {
            twoFactorAuth.setPhoneNumber(contact);
        } else if (method == TwoFactorAuth.TwoFactorMethod.EMAIL) {
            twoFactorAuth.setEmail(contact);
        }
        
        // Store configuration
        twoFactorConfigs.put(key, twoFactorAuth);
        
        // Send verification code
        String verificationCode = sendVerificationCode(method, contact);
        pendingCodes.put(key, verificationCode);
        
        // Audit log
        auditLogService.logSecurityEvent(tenantId, userId, username, 
                AdvancedAuditLog.AuditAction.TWO_FACTOR_ENABLE, 
                "2FA enabled with method: " + method, 
                AdvancedAuditLog.RiskLevel.LOW, true);
        
        log.info("2FA enabled for user: {} with method: {}", userId, method);
        
        return twoFactorAuth;
    }
    
    /**
     * Disable 2FA for a user
     */
    public boolean disableTwoFactor(String tenantId, String userId, String username, String reason) {
        String key = tenantId + "_" + userId;
        TwoFactorAuth config = twoFactorConfigs.get(key);
        
        if (config == null || !config.isEnabled()) {
            throw new IllegalStateException("Two-factor authentication is not enabled for this user");
        }
        
        // Disable 2FA
        config.setEnabled(false);
        config.setBackupCodes(null);
        config.setQrCodeUrl(null);
        
        // Remove from pending codes
        pendingCodes.remove(key);
        
        // Reset failed attempts
        failedAttempts.remove(key);
        
        // Audit log
        auditLogService.logSecurityEvent(tenantId, userId, username, 
                AdvancedAuditLog.AuditAction.TWO_FACTOR_DISABLE, 
                "2FA disabled. Reason: " + reason, 
                AdvancedAuditLog.RiskLevel.MEDIUM, true);
        
        log.info("2FA disabled for user: {} with reason: {}", userId, reason);
        
        return true;
    }
    
    /**
     * Verify 2FA code
     */
    public boolean verifyTwoFactorCode(String tenantId, String userId, String username, 
                                     String code, String ipAddress) {
        String key = tenantId + "_" + userId;
        
        // Check if user is locked out
        if (isUserLockedOut(key)) {
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "2FA verification failed - user locked out", 
                    AdvancedAuditLog.RiskLevel.HIGH, false);
            throw new SecurityException("Account temporarily locked due to multiple failed attempts");
        }
        
        // Get 2FA configuration
        TwoFactorAuth config = twoFactorConfigs.get(key);
        if (config == null || !config.isEnabled()) {
            throw new IllegalStateException("Two-factor authentication is not enabled for this user");
        }
        
        // Check if 2FA is locked
        if (config.isLocked()) {
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "2FA verification failed - 2FA account locked", 
                    AdvancedAuditLog.RiskLevel.HIGH, false);
            throw new SecurityException("Two-factor authentication account is locked");
        }
        
        boolean isValid = false;
        
        // Verify based on method
        switch (config.getMethod()) {
            case TOTP:
                isValid = verifyTOTPCode(config.getSecretKey(), code);
                break;
            case SMS:
            case EMAIL:
                isValid = verifyPendingCode(key, code);
                break;
            case HARDWARE:
                isValid = verifyHardwareToken(code); // Placeholder for hardware token verification
                break;
        }
        
        if (isValid) {
            // Reset failed attempts
            failedAttempts.remove(key);
            config.resetFailedAttempts();
            config.setLastUsed(LocalDateTime.now());
            
            // Audit log success
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "2FA verification successful", 
                    AdvancedAuditLog.RiskLevel.LOW, true);
            
            log.info("2FA verification successful for user: {}", userId);
        } else {
            // Increment failed attempts
            incrementFailedAttempts(key);
            config.incrementFailedAttempts();
            
            // Audit log failure
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "2FA verification failed - invalid code", 
                    AdvancedAuditLog.RiskLevel.MEDIUM, false);
            
            log.warn("2FA verification failed for user: {} from IP: {}", userId, ipAddress);
        }
        
        return isValid;
    }
    
    /**
     * Verify backup code
     */
    public boolean verifyBackupCode(String tenantId, String userId, String username, String backupCode) {
        String key = tenantId + "_" + userId;
        TwoFactorAuth config = twoFactorConfigs.get(key);
        
        if (config == null || !config.isEnabled()) {
            throw new IllegalStateException("Two-factor authentication is not enabled for this user");
        }
        
        if (config.getBackupCodes() == null) {
            return false;
        }
        
        List<String> codes = Arrays.asList(config.getBackupCodes().split(","));
        boolean isValid = codes.contains(backupCode);
        
        if (isValid) {
            // Remove used backup code
            codes.remove(backupCode);
            config.setBackupCodes(String.join(",", codes));
            
            // Audit log
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "Backup code used successfully", 
                    AdvancedAuditLog.RiskLevel.LOW, true);
            
            log.info("Backup code used for user: {}", userId);
        } else {
            // Audit log failure
            auditLogService.logSecurityEvent(tenantId, userId, username, 
                    AdvancedAuditLog.AuditAction.TWO_FACTOR_VERIFY, 
                    "Backup code verification failed", 
                    AdvancedAuditLog.RiskLevel.MEDIUM, false);
            
            log.warn("Backup code verification failed for user: {}", userId);
        }
        
        return isValid;
    }
    
    /**
     * Generate new backup codes
     */
    public List<String> regenerateBackupCodes(String tenantId, String userId, String username) {
        String key = tenantId + "_" + userId;
        TwoFactorAuth config = twoFactorConfigs.get(key);
        
        if (config == null || !config.isEnabled()) {
            throw new IllegalStateException("Two-factor authentication is not enabled for this user");
        }
        
        List<String> newBackupCodes = generateBackupCodes();
        config.setBackupCodes(String.join(",", newBackupCodes));
        
        // Audit log
        auditLogService.logSecurityEvent(tenantId, userId, username, 
                AdvancedAuditLog.AuditAction.TWO_FACTOR_ENABLE, 
                "Backup codes regenerated", 
                AdvancedAuditLog.RiskLevel.LOW, true);
        
        log.info("Backup codes regenerated for user: {}", userId);
        
        return newBackupCodes;
    }
    
    /**
     * Get 2FA status for user
     */
    public TwoFactorAuth getTwoFactorStatus(String tenantId, String userId) {
        String key = tenantId + "_" + userId;
        return twoFactorConfigs.get(key);
    }
    
    // Private helper methods
    
    private String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20];
        random.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
    
    private List<String> generateBackupCodes() {
        List<String> codes = new ArrayList<>();
        SecureRandom random = new SecureRandom();
        
        for (int i = 0; i < BACKUP_CODE_COUNT; i++) {
            StringBuilder code = new StringBuilder();
            for (int j = 0; j < BACKUP_CODE_LENGTH; j++) {
                code.append(random.nextInt(10));
            }
            codes.add(code.toString());
        }
        
        return codes;
    }
    
    private String generateQrCodeUrl(String username, String secretKey) {
        // Generate Google Authenticator compatible QR code URL
        String issuer = "Inventory Management System";
        String algorithm = "SHA1";
        String digits = String.valueOf(TOTP_DIGITS);
        String period = String.valueOf(TOTP_PERIOD);
        
        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=%s&digits=%s&period=%s",
                issuer, username, secretKey, issuer, algorithm, digits, period);
    }
    
    private String sendVerificationCode(TwoFactorAuth.TwoFactorMethod method, String contact) {
        // Generate a 6-digit verification code
        SecureRandom random = new SecureRandom();
        String code = String.format("%06d", random.nextInt(1000000));
        
        // In production, implement actual SMS/email sending
        switch (method) {
            case SMS:
                // sendSMS(contact, code);
                log.info("SMS verification code sent to {}: {}", contact, code);
                break;
            case EMAIL:
                // sendEmail(contact, code);
                log.info("Email verification code sent to {}: {}", contact, code);
                break;
            default:
                log.info("Verification code generated: {}", code);
        }
        
        return code;
    }
    
    private boolean verifyTOTPCode(String secretKey, String code) {
        try {
            long currentTime = System.currentTimeMillis() / 1000;
            
            // Check current time window and previous/next for clock skew tolerance
            for (int i = -1; i <= 1; i++) {
                long time = currentTime + (i * TOTP_PERIOD);
                String expectedCode = generateTOTPCode(secretKey, time);
                if (expectedCode.equals(code)) {
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            log.error("Error verifying TOTP code", e);
            return false;
        }
    }
    
    private String generateTOTPCode(String secretKey, long time) {
        try {
            // Convert time to byte array
            byte[] timeBytes = new byte[8];
            for (int i = 7; i >= 0; i--) {
                timeBytes[i] = (byte) (time & 0xFF);
                time >>= 8;
            }
            
            // Generate HMAC-SHA1
            Mac mac = Mac.getInstance("HmacSHA1");
            SecretKeySpec keySpec = new SecretKeySpec(Base64.getDecoder().decode(secretKey), "HmacSHA1");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(timeBytes);
            
            // Generate 6-digit code
            int offset = hash[hash.length - 1] & 0x0F;
            int binary = ((hash[offset] & 0x7F) << 24) |
                        ((hash[offset + 1] & 0xFF) << 16) |
                        ((hash[offset + 2] & 0xFF) << 8) |
                        (hash[offset + 3] & 0xFF);
            
            int otp = binary % (int) Math.pow(10, TOTP_DIGITS);
            return String.format("%0" + TOTP_DIGITS + "d", otp);
            
        } catch (Exception e) {
            log.error("Error generating TOTP code", e);
            return null;
        }
    }
    
    private boolean verifyPendingCode(String key, String code) {
        String pendingCode = pendingCodes.get(key);
        if (pendingCode != null && pendingCode.equals(code)) {
            pendingCodes.remove(key);
            return true;
        }
        return false;
    }
    
    private boolean verifyHardwareToken(String code) {
        // Placeholder for hardware token verification
        // In production, implement actual hardware token validation
        return false;
    }
    
    private boolean isUserLockedOut(String key) {
        Integer attempts = failedAttempts.get(key);
        return attempts != null && attempts >= MAX_FAILED_ATTEMPTS;
    }
    
    private void incrementFailedAttempts(String key) {
        failedAttempts.merge(key, 1, Integer::sum);
    }
}
