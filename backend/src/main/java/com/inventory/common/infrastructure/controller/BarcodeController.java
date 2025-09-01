package com.inventory.common.infrastructure.controller;

import com.inventory.common.domain.entity.Barcode;
import com.inventory.common.infrastructure.service.BarcodeGenerationService;
import com.inventory.common.presentation.dto.ApiResponse;
import com.inventory.common.presentation.dto.BarcodeScanRequest;
import com.inventory.common.presentation.dto.BarcodeVerificationRequest;
import com.inventory.common.presentation.dto.GenerateBarcodeRequest;
import com.inventory.common.presentation.dto.GenerateBarcodeWithFormatRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for barcode management operations.
 * Provides endpoints for generating, managing, and validating barcodes.
 */
@RestController
@RequestMapping("/api/v1/barcodes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Barcode Management", description = "APIs for managing barcodes, QR codes, and scanning operations")
public class BarcodeController {

    private final BarcodeGenerationService barcodeGenerationService;

    /**
     * Generate a new barcode for an entity.
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    @Operation(summary = "Generate a new barcode", description = "Generate a new barcode for an entity with default format")
    public ResponseEntity<ApiResponse<Barcode>> generateBarcode(
            @Valid @RequestBody GenerateBarcodeRequest request,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.info("Generating barcode for entity {} {} in tenant: {}", 
                request.entityType(), request.entityId(), tenantId);

        Barcode barcode = barcodeGenerationService.generateBarcode(
                tenantId,
                request.entityType(),
                request.entityId(),
                request.barcodeType(),
                request.description(),
                request.generatedBy(),
                request.customValue()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Barcode>success("Barcode generated successfully", barcode));
    }

    /**
     * Generate a barcode with specific format and dimensions.
     */
    @PostMapping("/generate-with-format")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    @Operation(summary = "Generate barcode with format", description = "Generate a barcode with specific format and dimensions")
    public ResponseEntity<ApiResponse<Barcode>> generateBarcodeWithFormat(
            @Valid @RequestBody GenerateBarcodeWithFormatRequest request,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.info("Generating barcode with format {} for entity {} {} in tenant: {}", 
                request.barcodeFormat(), request.entityType(), request.entityId(), tenantId);

        Barcode barcode = barcodeGenerationService.generateBarcodeWithFormat(
                tenantId,
                request.entityType(),
                request.entityId(),
                request.barcodeType(),
                request.barcodeFormat(),
                request.description(),
                request.generatedBy(),
                request.customValue(),
                request.dimensions(),
                request.qualityScore()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Barcode>success("Barcode generated successfully with specified format", barcode));
    }

    /**
     * Record a barcode scan event.
     */
    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Record barcode scan", description = "Record a barcode scan event for tracking and analytics")
    public ResponseEntity<ApiResponse<Void>> recordBarcodeScan(
            @Valid @RequestBody BarcodeScanRequest request,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Recording barcode scan: {} in tenant: {}", request.barcodeValue(), tenantId);

        barcodeGenerationService.recordBarcodeScan(
                request.barcodeValue(),
                tenantId,
                request.scanLocation(),
                request.scannedBy()
        );

        return ResponseEntity.ok(ApiResponse.<Void>success("Barcode scan recorded successfully", null));
    }

    /**
     * Validate a barcode.
     */
    @GetMapping("/validate/{barcodeValue}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Validate barcode", description = "Validate a barcode value and return validation result")
    public ResponseEntity<ApiResponse<Boolean>> validateBarcode(
            @PathVariable String barcodeValue,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Validating barcode: {} in tenant: {}", barcodeValue, tenantId);

        boolean isValid = barcodeGenerationService.validateBarcode(barcodeValue, tenantId);

        return ResponseEntity.ok(ApiResponse.<Boolean>success(
                isValid ? "Barcode is valid" : "Barcode is invalid or expired", isValid));
    }

    /**
     * Get barcode information by value.
     */
    @GetMapping("/by-value/{barcodeValue}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Get barcode by value", description = "Retrieve barcode information by its value")
    public ResponseEntity<ApiResponse<Barcode>> getBarcodeByValue(
            @PathVariable String barcodeValue,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting barcode by value: {} in tenant: {}", barcodeValue, tenantId);

        var barcodeOpt = barcodeGenerationService.getBarcodeByValue(barcodeValue, tenantId);
        
        if (barcodeOpt.isPresent()) {
            return ResponseEntity.ok(ApiResponse.<Barcode>success("Barcode found", barcodeOpt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.<Barcode>error("Barcode not found"));
        }
    }

    /**
     * Get all barcodes for an entity.
     */
    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Get entity barcodes", description = "Retrieve all barcodes associated with a specific entity")
    public ResponseEntity<ApiResponse<List<Barcode>>> getBarcodesForEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting barcodes for entity {} {} in tenant: {}", entityType, entityId, tenantId);

        List<Barcode> barcodes = barcodeGenerationService.getBarcodesForEntity(tenantId, entityType, entityId);

        return ResponseEntity.ok(ApiResponse.<List<Barcode>>success(
                String.format("Found %d barcodes for entity %s %s", barcodes.size(), entityType, entityId), barcodes));
    }

    /**
     * Get primary barcode for an entity.
     */
    @GetMapping("/entity/{entityType}/{entityId}/primary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Get primary barcode", description = "Retrieve the primary barcode for a specific entity")
    public ResponseEntity<ApiResponse<Barcode>> getPrimaryBarcodeForEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting primary barcode for entity {} {} in tenant: {}", entityType, entityId, tenantId);

        var barcodeOpt = barcodeGenerationService.getPrimaryBarcodeForEntity(tenantId, entityType, entityId);
        
        if (barcodeOpt.isPresent()) {
            return ResponseEntity.ok(ApiResponse.<Barcode>success("Primary barcode found", barcodeOpt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.<Barcode>error("Primary barcode not found"));
        }
    }

    /**
     * Set a barcode as primary for an entity.
     */
    @PutMapping("/{barcodeId}/set-primary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Set primary barcode", description = "Set a barcode as the primary barcode for its entity")
    public ResponseEntity<ApiResponse<Void>> setPrimaryBarcode(
            @PathVariable UUID barcodeId,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.info("Setting barcode {} as primary in tenant: {}", barcodeId, tenantId);

        barcodeGenerationService.setPrimaryBarcode(barcodeId, tenantId);

        return ResponseEntity.ok(ApiResponse.<Void>success("Barcode set as primary successfully", null));
    }

    /**
     * Deactivate a barcode.
     */
    @PutMapping("/{barcodeId}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Deactivate barcode", description = "Deactivate a barcode (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deactivateBarcode(
            @PathVariable UUID barcodeId,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.info("Deactivating barcode {} in tenant: {}", barcodeId, tenantId);

        barcodeGenerationService.deactivateBarcode(barcodeId, tenantId);

        return ResponseEntity.ok(ApiResponse.<Void>success("Barcode deactivated successfully", null));
    }

    /**
     * Verify a barcode.
     */
    @PutMapping("/{barcodeId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')")
    @Operation(summary = "Verify barcode", description = "Mark a barcode as verified with verification details")
    public ResponseEntity<ApiResponse<Void>> verifyBarcode(
            @PathVariable UUID barcodeId,
            @Valid @RequestBody BarcodeVerificationRequest request,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.info("Verifying barcode {} using method {} in tenant: {}", 
                barcodeId, request.verificationMethod(), tenantId);

        barcodeGenerationService.verifyBarcode(
                barcodeId, 
                tenantId, 
                request.verificationMethod(), 
                request.notes()
        );

        return ResponseEntity.ok(ApiResponse.<Void>success("Barcode verified successfully", null));
    }

    /**
     * Search barcodes with criteria.
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Search barcodes", description = "Search barcodes using various criteria with pagination")
    public ResponseEntity<ApiResponse<Page<Barcode>>> searchBarcodes(
            @Parameter(description = "Entity type filter") @RequestParam(required = false) String entityType,
            @Parameter(description = "Barcode type filter") @RequestParam(required = false) Barcode.BarcodeType barcodeType,
            @Parameter(description = "Barcode format filter") @RequestParam(required = false) Barcode.BarcodeFormat barcodeFormat,
            @Parameter(description = "Active status filter") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "Verification status filter") @RequestParam(required = false) Boolean isVerified,
            @Parameter(description = "Search term for barcode value or description") @RequestParam(required = false) String searchTerm,
            @Parameter(description = "Pagination and sorting") Pageable pageable,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Searching barcodes in tenant: {} with criteria: entityType={}, barcodeType={}, searchTerm={}", 
                tenantId, entityType, barcodeType, searchTerm);

        Page<Barcode> barcodes = barcodeGenerationService.searchBarcodes(
                tenantId, entityType, barcodeType, barcodeFormat, isActive, isVerified, searchTerm, pageable);

        return ResponseEntity.ok(ApiResponse.<Page<Barcode>>success(
                String.format("Found %d barcodes matching criteria", barcodes.getTotalElements()), barcodes));
    }

    /**
     * Get barcode statistics for a tenant.
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Get barcode statistics", description = "Retrieve barcode statistics and metrics for the tenant")
    public ResponseEntity<ApiResponse<BarcodeGenerationService.BarcodeStatistics>> getBarcodeStatistics(
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting barcode statistics for tenant: {}", tenantId);

        var statistics = barcodeGenerationService.getBarcodeStatistics(tenantId);

        return ResponseEntity.ok(ApiResponse.<BarcodeGenerationService.BarcodeStatistics>success(
                "Barcode statistics retrieved successfully", statistics));
    }

    /**
     * Get all barcodes with pagination.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Get all barcodes", description = "Retrieve all barcodes for the tenant with pagination")
    public ResponseEntity<ApiResponse<Page<Barcode>>> getAllBarcodes(
            @Parameter(description = "Pagination and sorting") Pageable pageable,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting all barcodes for tenant: {} with pagination", tenantId);

        // This would need to be added to the service or use the search method with no filters
        Page<Barcode> barcodes = barcodeGenerationService.searchBarcodes(
                tenantId, null, null, null, null, null, null, pageable);

        return ResponseEntity.ok(ApiResponse.<Page<Barcode>>success(
                String.format("Retrieved %d barcodes", barcodes.getTotalElements()), barcodes));
    }

    /**
     * Get barcode by ID.
     */
    @GetMapping("/{barcodeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR', 'USER')")
    @Operation(summary = "Get barcode by ID", description = "Retrieve a specific barcode by its ID")
    public ResponseEntity<ApiResponse<Barcode>> getBarcodeById(
            @PathVariable UUID barcodeId,
            HttpServletRequest httpRequest
    ) {
        String tenantId = getTenantId(httpRequest);
        log.debug("Getting barcode by ID: {} in tenant: {}", barcodeId, tenantId);

        // This would need to be added to the service
        // For now, we'll use the search method to find by ID
        var barcodeOpt = barcodeGenerationService.getBarcodeByValue(barcodeId.toString(), tenantId);
        
        if (barcodeOpt.isPresent()) {
            return ResponseEntity.ok(ApiResponse.<Barcode>success("Barcode found", barcodeOpt.get()));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.<Barcode>error("Barcode not found"));
        }
    }

    // Helper method to extract tenant ID from request header
    private String getTenantId(HttpServletRequest request) {
        String tenantId = request.getHeader("X-Tenant-ID");
        if (tenantId == null || tenantId.trim().isEmpty()) {
            throw new IllegalArgumentException("X-Tenant-ID header is required");
        }
        return tenantId.trim();
    }
}
