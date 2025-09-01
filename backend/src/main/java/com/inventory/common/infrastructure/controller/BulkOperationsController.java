package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.service.BulkOperationsService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import com.inventory.common.infrastructure.dto.BulkOperationsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Bulk Operations functionality.
 * Provides endpoints for data import/export and batch processing operations.
 */
@RestController
@RequestMapping("/api/v1/bulk")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bulk Operations", description = "Bulk data import/export and batch processing endpoints")
public class BulkOperationsController {

    private final BulkOperationsService bulkOperationsService;

    /**
     * Import products from CSV file.
     */
    @PostMapping("/import/products")
    @PreAuthorize("hasAuthority('PRODUCT_WRITE')")
    @Operation(summary = "Import products from CSV", description = "Bulk import products from a CSV file")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkImportResult>> importProductsFromCsv(
            @Parameter(description = "CSV file containing product data")
            @RequestParam("file") MultipartFile file,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        String userId = request.getHeader("X-User-ID");
        
        log.info("Bulk product import request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            BulkOperationsService.BulkImportResult result = bulkOperationsService.importProductsFromCsv(file, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Products imported successfully"));
        } catch (Exception e) {
            log.error("Bulk product import failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Import failed: " + e.getMessage()));
        }
    }

    /**
     * Import inventory data from CSV file.
     */
    @PostMapping("/import/inventory")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Import inventory from CSV", description = "Bulk import inventory data from a CSV file")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkImportResult>> importInventoryFromCsv(
            @Parameter(description = "CSV file containing inventory data")
            @RequestParam("file") MultipartFile file,
            
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        String userId = request.getHeader("X-User-ID");
        
        log.info("Bulk inventory import request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            BulkOperationsService.BulkImportResult result = bulkOperationsService.importInventoryFromCsv(file, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Inventory imported successfully"));
        } catch (Exception e) {
            log.error("Bulk inventory import failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Import failed: " + e.getMessage()));
        }
    }

    /**
     * Export products to CSV format.
     */
    @PostMapping("/export/products")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    @Operation(summary = "Export products to CSV", description = "Export products data to CSV format")
    public ResponseEntity<String> exportProductsToCsv(
            @RequestBody List<Map<String, Object>> products,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        
        log.info("Bulk product export request for tenant: {}", tenantId);
        
        String csvContent = bulkOperationsService.exportProductsToCsv(products, tenantId);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"products_export.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }

    /**
     * Export inventory data to CSV format.
     */
    @PostMapping("/export/inventory")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    @Operation(summary = "Export inventory to CSV", description = "Export inventory data to CSV format")
    public ResponseEntity<String> exportInventoryToCsv(
            @RequestBody List<Map<String, Object>> inventoryItems,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        
        log.info("Bulk inventory export request for tenant: {}", tenantId);
        
        String csvContent = bulkOperationsService.exportInventoryToCsv(inventoryItems, tenantId);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory_export.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent);
    }

    /**
     * Bulk update product statuses.
     */
    @PostMapping("/update/product-statuses")
    @PreAuthorize("hasAuthority('PRODUCT_WRITE')")
    @Operation(summary = "Bulk update product statuses", description = "Update status for multiple products")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkUpdateProductStatuses(
            @RequestBody BulkStatusUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk product status update request for tenant: {} by user: {} - {} products to status: {}", 
                tenantId, userId, request.getProductSkus().size(), request.getNewStatus());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkUpdateProductStatuses(
                    request.getProductSkus(), request.getNewStatus(), tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Product statuses updated successfully"));
        } catch (Exception e) {
            log.error("Bulk product status update failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Update failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk delete products.
     */
    @PostMapping("/delete/products")
    @PreAuthorize("hasAuthority('PRODUCT_WRITE')")
    @Operation(summary = "Bulk delete products", description = "Delete multiple products")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkDeleteResult>> bulkDeleteProducts(
            @RequestBody BulkDeleteRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk product delete request for tenant: {} by user: {} - {} products", 
                tenantId, userId, request.getProductSkus().size());
        
        try {
            BulkOperationsService.BulkDeleteResult result = bulkOperationsService.bulkDeleteProducts(
                    request.getProductSkus(), tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Products deleted successfully"));
        } catch (Exception e) {
            log.error("Bulk product delete failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Delete failed: " + e.getMessage()));
        }
    }

    /**
     * Get job status by ID.
     */
    @GetMapping("/jobs/{jobId}")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_READ')")
    @Operation(summary = "Get job status", description = "Get the status of a bulk operation job")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkJobStatus>> getJobStatus(
            @PathVariable String jobId,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        
        log.debug("Getting job status for job: {} in tenant: {}", jobId, tenantId);
        
        BulkOperationsService.BulkJobStatus jobStatus = bulkOperationsService.getJobStatus(jobId);
        
        if (jobStatus == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(ApiResponse.success(jobStatus, "Job status retrieved successfully"));
    }

    /**
     * Get all job statuses for the current user.
     */
    @GetMapping("/jobs")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_READ')")
    @Operation(summary = "Get user job statuses", description = "Get all bulk operation jobs for the current user")
    public ResponseEntity<ApiResponse<List<BulkOperationsService.BulkJobStatus>>> getUserJobStatuses(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        String userId = request.getHeader("X-User-ID");
        
        log.debug("Getting job statuses for user: {} in tenant: {}", userId, tenantId);
        
        List<BulkOperationsService.BulkJobStatus> jobStatuses = bulkOperationsService.getUserJobStatuses(userId);
        
        return ResponseEntity.ok(ApiResponse.success(jobStatuses, "Job statuses retrieved successfully"));
    }

    /**
     * Cancel a running job.
     */
    @PostMapping("/jobs/{jobId}/cancel")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_WRITE')")
    @Operation(summary = "Cancel job", description = "Cancel a running bulk operation job")
    public ResponseEntity<ApiResponse<String>> cancelJob(
            @PathVariable String jobId,
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        String userId = request.getHeader("X-User-ID");
        
        log.info("Cancelling job: {} for tenant: {} by user: {}", jobId, tenantId, userId);
        
        boolean cancelled = bulkOperationsService.cancelJob(jobId, userId);
        
        if (cancelled) {
            return ResponseEntity.ok(ApiResponse.success("Job cancelled successfully", "Job cancelled successfully"));
        } else {
            return ResponseEntity.badRequest().body(ApiResponse.error("Job could not be cancelled"));
        }
    }

    /**
     * Bulk update multiple fields for entities.
     */
    @PostMapping("/update/fields")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_WRITE')")
    @Operation(summary = "Bulk update fields", description = "Update multiple fields for multiple entities")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkUpdateFields(
            @RequestBody BulkOperationsDto.BulkFieldUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk field update request for tenant: {} by user: {} - {} entities of type: {}", 
                tenantId, userId, request.getEntityIds().size(), request.getEntityType());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkUpdateFields(request, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Fields updated successfully"));
        } catch (Exception e) {
            log.error("Bulk field update failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Update failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk inventory adjustments.
     */
    @PostMapping("/adjustments/inventory")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Bulk inventory adjustments", description = "Perform bulk inventory adjustments")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkInventoryAdjustments(
            @RequestBody BulkOperationsDto.BulkInventoryAdjustmentRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk inventory adjustment request for tenant: {} by user: {} - {} adjustments", 
                tenantId, userId, request.getAdjustments().size());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkInventoryAdjustments(request, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Inventory adjustments completed successfully"));
        } catch (Exception e) {
            log.error("Bulk inventory adjustment failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Adjustment failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk data synchronization.
     */
    @PostMapping("/sync/data")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_WRITE')")
    @Operation(summary = "Bulk data sync", description = "Synchronize data with external systems")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkDataSync(
            @RequestBody BulkOperationsDto.BulkSyncRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk data sync request for tenant: {} by user: {} - entity type: {} from source: {}", 
                tenantId, userId, request.getEntityType(), request.getSourceSystem());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkDataSync(request, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Data synchronization started successfully"));
        } catch (Exception e) {
            log.error("Bulk data sync failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Sync failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk data validation.
     */
    @PostMapping("/validate/data")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_READ')")
    @Operation(summary = "Bulk data validation", description = "Validate data against business rules")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkDataValidation(
            @RequestBody BulkOperationsDto.BulkValidationRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk data validation request for tenant: {} by user: {} - {} records of type: {}", 
                tenantId, userId, request.getDataToValidate().size(), request.getEntityType());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkDataValidation(request, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Data validation completed successfully"));
        } catch (Exception e) {
            log.error("Bulk data validation failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Validation failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk data archival.
     */
    @PostMapping("/archive/data")
    @PreAuthorize("hasAuthority('BULK_OPERATIONS_WRITE')")
    @Operation(summary = "Bulk data archival", description = "Archive data according to retention policies")
    public ResponseEntity<ApiResponse<BulkOperationsService.BulkUpdateResult>> bulkDataArchival(
            @RequestBody BulkOperationsDto.BulkArchiveRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Bulk data archival request for tenant: {} by user: {} - {} entities of type: {}", 
                tenantId, userId, request.getEntityIds().size(), request.getEntityType());
        
        try {
            BulkOperationsService.BulkUpdateResult result = bulkOperationsService.bulkDataArchival(request, tenantId, userId);
            return ResponseEntity.ok(ApiResponse.success(result, "Data archival started successfully"));
        } catch (Exception e) {
            log.error("Bulk data archival failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Archival failed: " + e.getMessage()));
        }
    }

    /**
     * Get CSV template for product import.
     */
    @GetMapping("/templates/products")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    @Operation(summary = "Get product import template", description = "Download CSV template for product import")
    public ResponseEntity<String> getProductImportTemplate() {
        String template = "SKU,Name,Description,Category,Brand,UnitCost,SellingPrice,MinStockLevel,MaxStockLevel,ReorderPoint,Status\n" +
                "PROD001,Sample Product,Product description,Category1,Brand1,10.00,15.00,5,100,10,ACTIVE\n" +
                "PROD002,Another Product,Another description,Category2,Brand2,20.00,30.00,10,200,20,ACTIVE";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"product_import_template.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(template);
    }

    /**
     * Get CSV template for inventory import.
     */
    @GetMapping("/templates/inventory")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    @Operation(summary = "Get inventory import template", description = "Download CSV template for inventory import")
    public ResponseEntity<String> getInventoryImportTemplate() {
        String template = "ProductSKU,Warehouse,Location,Quantity,UnitCost\n" +
                "PROD001,Main Warehouse,A1-B2,100,10.00\n" +
                "PROD002,Main Warehouse,A1-B3,50,20.00";
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"inventory_import_template.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(template);
    }

    // Request DTOs

    public static class BulkStatusUpdateRequest {
        private List<String> productSkus;
        private String newStatus;

        // Getters and setters
        public List<String> getProductSkus() { return productSkus; }
        public void setProductSkus(List<String> productSkus) { this.productSkus = productSkus; }
        public String getNewStatus() { return newStatus; }
        public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
    }

    public static class BulkDeleteRequest {
        private List<String> productSkus;

        // Getters and setters
        public List<String> getProductSkus() { return productSkus; }
        public void setProductSkus(List<String> productSkus) { this.productSkus = productSkus; }
    }
}
