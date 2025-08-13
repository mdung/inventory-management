package com.inventory.masterdata.infrastructure.controller;

import com.inventory.masterdata.application.dto.CreateWarehouseRequest;
import com.inventory.masterdata.application.dto.UpdateWarehouseRequest;
import com.inventory.masterdata.application.dto.WarehouseResponse;
import com.inventory.masterdata.application.dto.LocationResponse;
import com.inventory.masterdata.application.service.WarehouseManagementService;
import com.inventory.common.infrastructure.dto.ApiResponse;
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

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
@Slf4j
public class WarehouseController {

    private final WarehouseManagementService warehouseManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('WAREHOUSE_READ')")
    public ResponseEntity<ApiResponse<Page<WarehouseResponse>>> searchWarehouses(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching warehouses with criteria: name={}, status={} for tenant: {}", name, status, tenantId);
        
        Page<WarehouseResponse> warehouses = warehouseManagementService.searchWarehouses(name, status, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(warehouses, "Warehouses retrieved successfully"));
    }

    @GetMapping("/{warehouseId}")
    @PreAuthorize("hasAuthority('WAREHOUSE_READ')")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouseById(
            @PathVariable UUID warehouseId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting warehouse by ID: {} for tenant: {}", warehouseId, tenantId);
        
        WarehouseResponse warehouse = warehouseManagementService.getWarehouseById(warehouseId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(warehouse, "Warehouse retrieved successfully"));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('WAREHOUSE_READ')")
    public ResponseEntity<ApiResponse<WarehouseResponse>> getWarehouseByCode(
            @PathVariable String code,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting warehouse by code: {} for tenant: {}", code, tenantId);
        
        WarehouseResponse warehouse = warehouseManagementService.getWarehouseByCode(code, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(warehouse, "Warehouse retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('WAREHOUSE_CREATE')")
    public ResponseEntity<ApiResponse<WarehouseResponse>> createWarehouse(
            @Valid @RequestBody CreateWarehouseRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating new warehouse with code: {} for tenant: {}", request.getCode(), tenantId);
        
        WarehouseResponse warehouse = warehouseManagementService.createWarehouse(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(warehouse, "Warehouse created successfully"));
    }

    @PutMapping("/{warehouseId}")
    @PreAuthorize("hasAuthority('WAREHOUSE_UPDATE')")
    public ResponseEntity<ApiResponse<WarehouseResponse>> updateWarehouse(
            @PathVariable UUID warehouseId,
            @Valid @RequestBody UpdateWarehouseRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Updating warehouse with ID: {} for tenant: {}", warehouseId, tenantId);
        
        WarehouseResponse warehouse = warehouseManagementService.updateWarehouse(warehouseId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(warehouse, "Warehouse updated successfully"));
    }

    @DeleteMapping("/{warehouseId}")
    @PreAuthorize("hasAuthority('WAREHOUSE_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteWarehouse(
            @PathVariable UUID warehouseId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting warehouse with ID: {} for tenant: {}", warehouseId, tenantId);
        
        warehouseManagementService.deleteWarehouse(warehouseId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Warehouse deleted successfully"));
    }

    @PatchMapping("/{warehouseId}/status")
    @PreAuthorize("hasAuthority('WAREHOUSE_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> updateWarehouseStatus(
            @PathVariable UUID warehouseId,
            @RequestParam boolean isActive,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Updating warehouse status to: {} for warehouse ID: {} and tenant: {}", isActive, warehouseId, tenantId);
        
        warehouseManagementService.updateWarehouseStatus(warehouseId, isActive, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Warehouse status updated successfully"));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAuthority('WAREHOUSE_READ')")
    public ResponseEntity<ApiResponse<List<WarehouseResponse>>> getActiveWarehouses(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting active warehouses for tenant: {}", tenantId);
        
        List<WarehouseResponse> warehouses = warehouseManagementService.getActiveWarehouses(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(warehouses, "Active warehouses retrieved successfully"));
    }

    @GetMapping("/{warehouseId}/locations")
    @PreAuthorize("hasAuthority('WAREHOUSE_READ')")
    public ResponseEntity<ApiResponse<List<LocationResponse>>> getWarehouseLocations(
            @PathVariable UUID warehouseId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting locations for warehouse ID: {} and tenant: {}", warehouseId, tenantId);
        
        List<LocationResponse> locations = warehouseManagementService.getWarehouseLocations(warehouseId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(locations, "Warehouse locations retrieved successfully"));
    }
}
