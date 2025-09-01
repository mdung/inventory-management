package com.inventory.common.domain.entity;

import com.inventory.common.domain.entity.TenantAware;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "ip_restrictions")
@Data
@EqualsAndHashCode(callSuper = true)
public class IpRestriction extends BaseEntity implements TenantAware {
    
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;
    
    @Column(name = "ip_address", nullable = false)
    private String ipAddress;
    
    @Column(name = "ip_range_start")
    private String ipRangeStart;
    
    @Column(name = "ip_range_end")
    private String ipRangeEnd;
    
    @Column(name = "cidr_notation")
    private String cidrNotation; // e.g., "192.168.1.0/24"
    
    @Column(name = "restriction_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private RestrictionType restrictionType;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approval_date")
    private LocalDateTime approvalDate;
    
    @Column(name = "risk_level")
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.LOW;
    
    @Column(name = "compliance_tags")
    private String complianceTags; // JSON array of compliance tags
    
    @Column(name = "geolocation")
    private String geolocation; // Country, City, etc.
    
    @Column(name = "organization")
    private String organization; // Company or organization name
    
    @Column(name = "notes")
    private String notes;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    public enum RestrictionType {
        WHITELIST,      // Always allow access
        BLACKLIST,      // Always deny access
        TEMPORARY,      // Temporary restriction
        GEOGRAPHIC,     // Geographic-based restriction
        ORGANIZATIONAL, // Organization-based restriction
        COMPLIANCE      // Compliance-based restriction
    }
    
    public enum RiskLevel {
        LOW, MEDIUM, HIGH, CRITICAL
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isActive() {
        return active && !isExpired();
    }
    
    public boolean matchesIp(String ip) {
        if (ipAddress != null && ipAddress.equals(ip)) {
            return true;
        }
        
        if (cidrNotation != null) {
            return isIpInCidrRange(ip, cidrNotation);
        }
        
        if (ipRangeStart != null && ipRangeEnd != null) {
            return isIpInRange(ip, ipRangeStart, ipRangeEnd);
        }
        
        return false;
    }
    
    private boolean isIpInCidrRange(String ip, String cidr) {
        // Simplified CIDR check - in production, use a proper IP address library
        try {
            String[] parts = cidr.split("/");
            if (parts.length != 2) return false;
            
            String network = parts[0];
            int prefixLength = Integer.parseInt(parts[1]);
            
            // Basic validation - in production, implement proper CIDR logic
            return ip.startsWith(network.substring(0, network.lastIndexOf(".") + 1));
        } catch (Exception e) {
            return false;
        }
    }
    
    private boolean isIpInRange(String ip, String start, String end) {
        try {
            long ipLong = ipToLong(ip);
            long startLong = ipToLong(start);
            long endLong = ipToLong(end);
            
            return ipLong >= startLong && ipLong <= endLong;
        } catch (Exception e) {
            return false;
        }
    }
    
    private long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result = result << 8 | Integer.parseInt(parts[i]);
        }
        return result;
    }
    
    public void setComplianceTags(String... tags) {
        if (tags != null && tags.length > 0) {
            this.complianceTags = "[" + String.join(",", tags) + "]";
        }
    }
}
