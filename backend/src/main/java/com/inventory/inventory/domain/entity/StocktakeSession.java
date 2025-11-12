package com.inventory.inventory.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing stocktake sessions
 */
@Entity
@Table(name = "stocktake_sessions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class StocktakeSession extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    
    @Column(name = "warehouse_id", nullable = false)
    private UUID warehouseId;
    
    @Column(name = "session_name", nullable = false)
    private String sessionName;
    
    @Column(name = "session_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private SessionType sessionType;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    
    @Column(name = "assigned_to")
    private String assignedTo;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "estimated_items")
    private Integer estimatedItems;
    
    @Column(name = "counted_items")
    private Integer countedItems;
    
    @Column(name = "variances_found")
    private Integer variancesFound;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    public enum SessionType {
        FULL_STOCKTAKE, PARTIAL_STOCKTAKE, SPOT_CHECK, RECONCILIATION
    }
    
    public enum Status {
        PLANNED, IN_PROGRESS, COMPLETED, CANCELLED, ON_HOLD, REVIEW
    }
}








































