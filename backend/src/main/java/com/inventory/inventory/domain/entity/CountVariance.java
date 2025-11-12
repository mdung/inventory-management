package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing count variances
 */
@Entity
@Table(name = "count_variances")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CountVariance extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    
    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;
    
    @Column(name = "location_id")
    private UUID locationId;
    
    @Column(name = "session_id")
    private UUID sessionId;
    
    @Column(name = "session_type")
    private String sessionType;
    
    @Column(name = "lot_number")
    private String lotNumber;
    
    @Column(name = "serial_number")
    private String serialNumber;
    
    @Column(name = "expected_quantity", nullable = false, precision = 15, scale = 3)
    private BigDecimal expectedQuantity;
    
    @Column(name = "actual_quantity", nullable = false, precision = 15, scale = 3)
    private BigDecimal actualQuantity;
    
    @Column(name = "variance", precision = 15, scale = 3)
    private BigDecimal variance;
    
    @Column(name = "variance_percentage", precision = 5, scale = 2)
    private BigDecimal variancePercentage;
    
    @Column(name = "variance_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private VarianceType varianceType;
    
    @Column(name = "counted_by")
    private String countedBy;
    
    @Column(name = "counted_at")
    private LocalDateTime countedAt;
    
    @Column(name = "variance_reason")
    private String varianceReason;
    
    @Column(name = "corrective_action")
    private String correctiveAction;
    
    @Column(name = "requires_investigation")
    private Boolean requiresInvestigation;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "notes")
    private String notes;
    
    public enum VarianceType {
        OVER, UNDER, EXACT
    }
    
    public enum Status {
        OPEN, INVESTIGATING, RESOLVED, CLOSED
    }
    
    @PrePersist
    @PreUpdate
    public void calculateVariance() {
        if (expectedQuantity != null && actualQuantity != null) {
            variance = actualQuantity.subtract(expectedQuantity);
            
            if (expectedQuantity.compareTo(BigDecimal.ZERO) != 0) {
                variancePercentage = variance.divide(expectedQuantity, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
            }
            
            if (variance.compareTo(BigDecimal.ZERO) > 0) {
                varianceType = VarianceType.OVER;
            } else if (variance.compareTo(BigDecimal.ZERO) < 0) {
                varianceType = VarianceType.UNDER;
            } else {
                varianceType = VarianceType.EXACT;
            }
        }
    }
}








































