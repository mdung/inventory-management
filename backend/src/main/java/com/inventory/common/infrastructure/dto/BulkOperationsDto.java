package com.inventory.common.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DTOs for bulk operations requests and responses.
 */
public class BulkOperationsDto {

    /**
     * Request for bulk status updates.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkStatusUpdateRequest {
        @NotEmpty(message = "Product SKUs list cannot be empty")
        @Size(max = 1000, message = "Cannot update more than 1000 products at once")
        private List<String> productSkus;
        
        @NotBlank(message = "New status is required")
        @Size(max = 50, message = "Status cannot exceed 50 characters")
        private String newStatus;
        
        private String reason;
        
        private String notes;
    }

    /**
     * Request for bulk delete operations.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkDeleteRequest {
        @NotEmpty(message = "Entity IDs list cannot be empty")
        @Size(max = 1000, message = "Cannot delete more than 1000 entities at once")
        private List<String> entityIds;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        private String reason;
        
        private Boolean forceDelete;
        
        private Boolean archiveInstead;
    }

    /**
     * Request for bulk field updates.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkFieldUpdateRequest {
        @NotEmpty(message = "Entity IDs list cannot be empty")
        @Size(max = 1000, message = "Cannot update more than 1000 entities at once")
        private List<String> entityIds;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        @NotEmpty(message = "Fields to update cannot be empty")
        private Map<String, Object> fieldsToUpdate;
        
        private String reason;
        
        private String notes;
    }

    /**
     * Request for bulk inventory adjustments.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkInventoryAdjustmentRequest {
        @NotEmpty(message = "Adjustment items cannot be empty")
        @Size(max = 1000, message = "Cannot adjust more than 1000 items at once")
        private List<InventoryAdjustmentItem> adjustments;
        
        @NotBlank(message = "Adjustment reason is required")
        private String reason;
        
        @NotBlank(message = "Adjustment type is required")
        private String adjustmentType;
        
        private String notes;
        
        private String referenceNumber;
    }

    /**
     * Individual inventory adjustment item.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InventoryAdjustmentItem {
        @NotBlank(message = "Product SKU is required")
        private String productSku;
        
        @NotBlank(message = "Warehouse is required")
        private String warehouse;
        
        private String location;
        
        @NotNull(message = "Quantity adjustment is required")
        private BigDecimal quantityAdjustment;
        
        @NotNull(message = "Unit cost is required")
        private BigDecimal unitCost;
        
        private String lotNumber;
        
        private String serialNumber;
        
        private String expiryDate;
    }

    /**
     * Request for bulk data synchronization.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkSyncRequest {
        @NotBlank(message = "Source system is required")
        private String sourceSystem;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        @NotEmpty(message = "Sync options cannot be empty")
        private Map<String, Object> syncOptions;
        
        private Boolean fullSync;
        
        private String syncMode;
        
        private List<String> entityIds;
    }

    /**
     * Request for bulk data validation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkValidationRequest {
        @NotEmpty(message = "Data to validate cannot be empty")
        private List<Map<String, Object>> dataToValidate;
        
        @NotBlank(message = "Validation rules are required")
        private String validationRules;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        private Boolean strictMode;
        
        private List<String> customValidators;
    }

    /**
     * Request for bulk data transformation.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkTransformationRequest {
        @NotEmpty(message = "Data to transform cannot be empty")
        private List<Map<String, Object>> dataToTransform;
        
        @NotBlank(message = "Transformation rules are required")
        private String transformationRules;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        private String outputFormat;
        
        private Map<String, Object> transformationOptions;
    }

    /**
     * Request for bulk data archival.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkArchiveRequest {
        @NotEmpty(message = "Entity IDs to archive cannot be empty")
        @Size(max = 1000, message = "Cannot archive more than 1000 entities at once")
        private List<String> entityIds;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        @NotBlank(message = "Archive reason is required")
        private String reason;
        
        private String archiveLocation;
        
        private String retentionPolicy;
        
        private Boolean includeRelatedData;
    }

    /**
     * Request for bulk data restoration.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkRestoreRequest {
        @NotEmpty(message = "Entity IDs to restore cannot be empty")
        @Size(max = 1000, message = "Cannot restore more than 1000 entities at once")
        private List<String> entityIds;
        
        @NotBlank(message = "Entity type is required")
        private String entityType;
        
        private String restoreLocation;
        
        private Boolean overwriteExisting;
        
        private String restoreReason;
    }
}


