package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.entity.IpRestriction;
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
public class IpRestrictionService {
    
    private final AdvancedAuditLogService auditLogService;
    
    private final Map<String, List<IpRestriction>> ipRestrictions = new ConcurrentHashMap<>();
    private final Map<String, Integer> ipViolationCounts = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> ipLockouts = new ConcurrentHashMap<>();
    
    private static final int MAX_VIOLATIONS_BEFORE_LOCKOUT = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 30;
    
    /**
     * Check if IP is allowed access
     */
    public boolean isIpAllowed(String tenantId, String ipAddress, String userId, String username) {
        
        // Check if IP is locked out
        if (isIpLockedOut(ipAddress)) {
            auditLogService.logSuspiciousActivity(tenantId, userId, username, 
                    "IP_ACCESS_DENIED_LOCKOUT", 
                    "IP address is locked out due to multiple violations: " + ipAddress,
                    ipAddress, "IP_RESTRICTION_SERVICE", 
                    AdvancedAuditLog.RiskLevel.HIGH);
            return false;
        }
        
        List<IpRestriction> restrictions = ipRestrictions.getOrDefault(tenantId, new ArrayList<>());
        
        // Check blacklist first (most restrictive)
        for (IpRestriction restriction : restrictions) {
            if (restriction.getRestrictionType() == IpRestriction.RestrictionType.BLACKLIST &&
                restriction.isActive() && restriction.matchesIp(ipAddress)) {
                
                logIpViolation(tenantId, ipAddress, userId, username, "BLACKLISTED_IP", restriction);
                return false;
            }
        }
        
        // Check whitelist (most permissive)
        boolean hasWhitelist = restrictions.stream()
                .anyMatch(r -> r.getRestrictionType() == IpRestriction.RestrictionType.WHITELIST && r.isActive());
        
        if (hasWhitelist) {
            boolean isWhitelisted = restrictions.stream()
                    .anyMatch(r -> r.getRestrictionType() == IpRestriction.RestrictionType.WHITELIST && 
                                 r.isActive() && r.matchesIp(ipAddress));
            
            if (!isWhitelisted) {
                logIpViolation(tenantId, ipAddress, userId, username, "IP_NOT_WHITELISTED", null);
                return false;
            }
        }
        
        // Check other restriction types
        for (IpRestriction restriction : restrictions) {
            if (restriction.isActive() && restriction.matchesIp(ipAddress)) {
                switch (restriction.getRestrictionType()) {
                    case TEMPORARY:
                        if (restriction.isExpired()) {
                            continue; // Expired restriction, allow access
                        }
                        break;
                    case GEOGRAPHIC:
                        if (!isGeographicAllowed(ipAddress, restriction)) {
                            logIpViolation(tenantId, ipAddress, userId, username, "GEOGRAPHIC_RESTRICTION", restriction);
                            return false;
                        }
                        break;
                    case ORGANIZATIONAL:
                        if (!isOrganizationalAllowed(ipAddress, restriction)) {
                            logIpViolation(tenantId, ipAddress, userId, username, "ORGANIZATIONAL_RESTRICTION", restriction);
                            return false;
                        }
                        break;
                    case COMPLIANCE:
                        if (!isComplianceAllowed(ipAddress, restriction)) {
                            logIpViolation(tenantId, ipAddress, userId, username, "COMPLIANCE_RESTRICTION", restriction);
                            return false;
                        }
                        break;
                }
            }
        }
        
        // IP is allowed
        return true;
    }
    
    /**
     * Add IP restriction
     */
    public IpRestriction addIpRestriction(String tenantId, String ipAddress, 
                                        IpRestriction.RestrictionType type, String description,
                                        String createdBy, String approvedBy, 
                                        LocalDateTime expiresAt, String... complianceTags) {
        
        IpRestriction restriction = new IpRestriction();
        restriction.setTenantId(tenantId);
        restriction.setIpAddress(ipAddress);
        restriction.setRestrictionType(type);
        restriction.setDescription(description);
        restriction.setCreatedBy(createdBy);
        restriction.setApprovedBy(approvedBy);
        restriction.setApprovalDate(LocalDateTime.now());
        restriction.setExpiresAt(expiresAt);
        restriction.setActive(true);
        
        if (complianceTags != null && complianceTags.length > 0) {
            restriction.setComplianceTags(complianceTags);
        }
        
        // Store restriction
        ipRestrictions.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(restriction);
        
        log.info("IP restriction added: {} - Type: {} - Tenant: {} - Created by: {}", 
                ipAddress, type, tenantId, createdBy);
        
        return restriction;
    }
    
    /**
     * Add IP range restriction
     */
    public IpRestriction addIpRangeRestriction(String tenantId, String ipRangeStart, String ipRangeEnd,
                                             IpRestriction.RestrictionType type, String description,
                                             String createdBy, String approvedBy,
                                             LocalDateTime expiresAt, String... complianceTags) {
        
        IpRestriction restriction = new IpRestriction();
        restriction.setTenantId(tenantId);
        restriction.setIpRangeStart(ipRangeStart);
        restriction.setIpRangeEnd(ipRangeEnd);
        restriction.setRestrictionType(type);
        restriction.setDescription(description);
        restriction.setCreatedBy(createdBy);
        restriction.setApprovedBy(approvedBy);
        restriction.setApprovalDate(LocalDateTime.now());
        restriction.setExpiresAt(expiresAt);
        restriction.setActive(true);
        
        if (complianceTags != null && complianceTags.length > 0) {
            restriction.setComplianceTags(complianceTags);
        }
        
        // Store restriction
        ipRestrictions.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(restriction);
        
        log.info("IP range restriction added: {} - {} - Type: {} - Tenant: {} - Created by: {}", 
                ipRangeStart, ipRangeEnd, type, tenantId, createdBy);
        
        return restriction;
    }
    
    /**
     * Add CIDR restriction
     */
    public IpRestriction addCidrRestriction(String tenantId, String cidrNotation,
                                          IpRestriction.RestrictionType type, String description,
                                          String createdBy, String approvedBy,
                                          LocalDateTime expiresAt, String... complianceTags) {
        
        IpRestriction restriction = new IpRestriction();
        restriction.setTenantId(tenantId);
        restriction.setCidrNotation(cidrNotation);
        restriction.setRestrictionType(type);
        restriction.setDescription(description);
        restriction.setCreatedBy(createdBy);
        restriction.setApprovedBy(approvedBy);
        restriction.setApprovalDate(LocalDateTime.now());
        restriction.setExpiresAt(expiresAt);
        restriction.setActive(true);
        
        if (complianceTags != null && complianceTags.length > 0) {
            restriction.setComplianceTags(complianceTags);
        }
        
        // Store restriction
        ipRestrictions.computeIfAbsent(tenantId, k -> new ArrayList<>()).add(restriction);
        
        log.info("CIDR restriction added: {} - Type: {} - Tenant: {} - Created by: {}", 
                cidrNotation, type, tenantId, createdBy);
        
        return restriction;
    }
    
    /**
     * Update IP restriction
     */
    public boolean updateIpRestriction(String tenantId, String restrictionId, 
                                     String description, boolean active, LocalDateTime expiresAt) {
        
        List<IpRestriction> restrictions = ipRestrictions.get(tenantId);
        if (restrictions == null) {
            return false;
        }
        
        for (IpRestriction restriction : restrictions) {
            if (restriction.getId().equals(restrictionId)) {
                restriction.setDescription(description);
                restriction.setActive(active);
                restriction.setExpiresAt(expiresAt);
                restriction.setLastUpdated(LocalDateTime.now());
                
                log.info("IP restriction updated: {} - Tenant: {}", restrictionId, tenantId);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Remove IP restriction
     */
    public boolean removeIpRestriction(String tenantId, String restrictionId, String removedBy) {
        
        List<IpRestriction> restrictions = ipRestrictions.get(tenantId);
        if (restrictions == null) {
            return false;
        }
        
        boolean removed = restrictions.removeIf(r -> r.getId().equals(restrictionId));
        
        if (removed) {
            log.info("IP restriction removed: {} - Tenant: {} - Removed by: {}", 
                    restrictionId, tenantId, removedBy);
        }
        
        return removed;
    }
    
    /**
     * Get IP restrictions for tenant
     */
    public List<IpRestriction> getTenantIpRestrictions(String tenantId, 
                                                      IpRestriction.RestrictionType type,
                                                      boolean activeOnly) {
        
        List<IpRestriction> restrictions = ipRestrictions.getOrDefault(tenantId, new ArrayList<>());
        
        return restrictions.stream()
                .filter(r -> type == null || r.getRestrictionType() == type)
                .filter(r -> !activeOnly || r.isActive())
                .sorted(Comparator.comparing(IpRestriction::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
    
    /**
     * Get IP restriction statistics
     */
    public Map<String, Object> getIpRestrictionStats(String tenantId) {
        
        List<IpRestriction> restrictions = ipRestrictions.getOrDefault(tenantId, new ArrayList<>());
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRestrictions", restrictions.size());
        stats.put("activeRestrictions", restrictions.stream().filter(IpRestriction::isActive).count());
        stats.put("expiredRestrictions", restrictions.stream().filter(IpRestriction::isExpired).count());
        
        // Count by type
        Map<IpRestriction.RestrictionType, Long> typeCounts = restrictions.stream()
                .collect(Collectors.groupingBy(IpRestriction::getRestrictionType, Collectors.counting()));
        stats.put("restrictionsByType", typeCounts);
        
        // Count by risk level
        Map<IpRestriction.RiskLevel, Long> riskCounts = restrictions.stream()
                .collect(Collectors.groupingBy(IpRestriction::getRiskLevel, Collectors.counting()));
        stats.put("restrictionsByRisk", riskCounts);
        
        // Violation statistics
        stats.put("totalViolations", ipViolationCounts.values().stream().mapToInt(Integer::intValue).sum());
        stats.put("lockedOutIps", ipLockouts.size());
        
        return stats;
    }
    
    /**
     * Clean up expired restrictions
     */
    public void cleanupExpiredRestrictions() {
        LocalDateTime now = LocalDateTime.now();
        
        ipRestrictions.forEach((tenantId, restrictions) -> {
            restrictions.removeIf(IpRestriction::isExpired);
        });
        
        // Remove empty tenant entries
        ipRestrictions.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        
        log.info("Cleanup completed. Remaining IP restrictions: {}", 
                ipRestrictions.values().stream().mapToInt(List::size).sum());
    }
    
    /**
     * Reset IP lockout
     */
    public boolean resetIpLockout(String ipAddress, String resetBy) {
        if (ipLockouts.containsKey(ipAddress)) {
            ipLockouts.remove(ipAddress);
            ipViolationCounts.remove(ipAddress);
            
            log.info("IP lockout reset for: {} by: {}", ipAddress, resetBy);
            return true;
        }
        
        return false;
    }
    
    // Private helper methods
    
    private boolean isIpLockedOut(String ipAddress) {
        LocalDateTime lockoutUntil = ipLockouts.get(ipAddress);
        if (lockoutUntil != null) {
            if (LocalDateTime.now().isAfter(lockoutUntil)) {
                // Lockout expired, remove it
                ipLockouts.remove(ipAddress);
                ipViolationCounts.remove(ipAddress);
                return false;
            }
            return true;
        }
        return false;
    }
    
    private void logIpViolation(String tenantId, String ipAddress, String userId, String username,
                               String violationType, IpRestriction restriction) {
        
        // Increment violation count
        int violations = ipViolationCounts.getOrDefault(ipAddress, 0) + 1;
        ipViolationCounts.put(ipAddress, violations);
        
        // Check if IP should be locked out
        if (violations >= MAX_VIOLATIONS_BEFORE_LOCKOUT) {
            LocalDateTime lockoutUntil = LocalDateTime.now().plusMinutes(LOCKOUT_DURATION_MINUTES);
            ipLockouts.put(ipAddress, lockoutUntil);
            
            log.warn("IP address locked out due to multiple violations: {} - Lockout until: {}", 
                    ipAddress, lockoutUntil);
        }
        
        // Log suspicious activity
        String details = String.format("IP access violation: %s - IP: %s - Violations: %d", 
                violationType, ipAddress, violations);
        
        if (restriction != null) {
            details += String.format(" - Restriction: %s (%s)", 
                    restriction.getDescription(), restriction.getRestrictionType());
        }
        
        auditLogService.logSuspiciousActivity(tenantId, userId, username, 
                "IP_ACCESS_VIOLATION", details, ipAddress, "IP_RESTRICTION_SERVICE", 
                AdvancedAuditLog.RiskLevel.MEDIUM);
    }
    
    private boolean isGeographicAllowed(String ipAddress, IpRestriction restriction) {
        // In production, implement actual geographic IP lookup
        // For now, return true (allow access)
        return true;
    }
    
    private boolean isOrganizationalAllowed(String ipAddress, IpRestriction restriction) {
        // In production, implement actual organizational IP lookup
        // For now, return true (allow access)
        return true;
    }
    
    private boolean isComplianceAllowed(String ipAddress, IpRestriction restriction) {
        // In production, implement actual compliance checks
        // For now, return true (allow access)
        return true;
    }
}
