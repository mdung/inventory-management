package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing count accuracy
 */
@Entity
@Table(name = "count_accuracy")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CountAccuracy extends BaseEntity {
    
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
    
    @Column(name = "accuracy_level", nullable = false)
    @Enumerated(EnumType.STRING)
    private AccuracyLevel accuracyLevel;
    
    @Column(name = "counted_by")
    private String countedBy;
    
    @Column(name = "counted_at")
    private LocalDateTime countedAt;
    
    @Column(name = "accuracy_score", precision = 3, scale = 2)
    private BigDecimal accuracyScore;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "notes")
    private String notes;
    
    public enum AccuracyLevel {
        EXCELLENT, GOOD, ACCEPTABLE, POOR, UNACCEPTABLE
    }
    
    public enum Status {
        PENDING, REVIEWED, APPROVED, REJECTED
    }
    
    @PrePersist
    @PreUpdate
    public void calculateAccuracy() {
        if (expectedQuantity != null && actualQuantity != null) {
            variance = actualQuantity.subtract(expectedQuantity);
            
            if (expectedQuantity.compareTo(BigDecimal.ZERO) != 0) {
                variancePercentage = variance.abs().divide(expectedQuantity, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
                
                // Calculate accuracy score (0.00 to 1.00)
                if (variancePercentage.compareTo(new BigDecimal("1")) <= 0) {
                    accuracyScore = new BigDecimal("1.00");
                    accuracyLevel = AccuracyLevel.EXCELLENT;
                } else if (variancePercentage.compareTo(new BigDecimal("5")) <= 0) {
                    accuracyScore = new BigDecimal("0.90");
                    accuracyLevel = AccuracyLevel.GOOD;
                } else if (variancePercentage.compareTo(new BigDecimal("10")) <= 0) {
                    accuracyScore = new BigDecimal("0.75");
                    accuracyLevel = AccuracyLevel.ACCEPTABLE;
                } else if (variancePercentage.compareTo(new BigDecimal("20")) <= 0) {
                    accuracyScore = new BigDecimal("0.50");
                    accuracyLevel = AccuracyLevel.POOR;
                } else {
                    accuracyScore = new BigDecimal("0.25");
                    accuracyLevel = AccuracyLevel.UNACCEPTABLE;
                }
            }
        }
    }
}








































