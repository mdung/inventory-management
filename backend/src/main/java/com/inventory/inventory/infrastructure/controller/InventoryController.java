package com.inventory.inventory.infrastructure.controller;

import com.inventory.inventory.application.dto.*;
import com.inventory.inventory.application.service.InventoryManagementService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryManagementService inventoryManagementService;

    @GetMapping("/stock-items")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<Page<StockItemResponse>>> searchStockItems(
            @ModelAttribute StockItemSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching stock items with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<StockItemResponse> stockItems = inventoryManagementService.searchStockItems(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItems, "Stock items retrieved successfully"));
    }

    @GetMapping("/stock-items/{stockItemId}")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<StockItemResponse>> getStockItemById(
            @PathVariable UUID stockItemId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting stock item by ID: {} for tenant: {}", stockItemId, tenantId);
        
        StockItemResponse stockItem = inventoryManagementService.getStockItemById(stockItemId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItem, "Stock item retrieved successfully"));
    }

    @GetMapping("/stock-items/product/{productId}/warehouse/{warehouseId}/location/{locationId}")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<StockItemResponse>> getStockItemByProductAndLocation(
            @PathVariable UUID productId,
            @PathVariable UUID warehouseId,
            @PathVariable UUID locationId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting stock item for product: {}, warehouse: {}, location: {} for tenant: {}", 
                productId, warehouseId, locationId, tenantId);
        
        StockItemResponse stockItem = inventoryManagementService.getStockItemByProductAndLocation(
                productId, warehouseId, locationId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItem, "Stock item retrieved successfully"));
    }

    @PostMapping("/movements")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    public ResponseEntity<ApiResponse<StockMovementResponse>> postStockMovement(
            @Valid @RequestBody CreateStockMovementRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Posting stock movement: {} {} for product {} at warehouse {} location {}",
                request.getMovementType(), request.getQuantity(), request.getProductId(), 
                request.getWarehouseId(), request.getLocationId());
        
        StockMovementResponse movement = inventoryManagementService.postStockMovement(request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(movement, "Stock movement posted successfully"));
    }

    @PostMapping("/adjustments")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    public ResponseEntity<ApiResponse<StockMovementResponse>> adjustStock(
            @Valid @RequestBody AdjustStockRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Adjusting stock: {} for product {} at warehouse {} location {}",
                request.getQuantity(), request.getProductId(), request.getWarehouseId(), request.getLocationId());
        
        StockMovementResponse movement = inventoryManagementService.adjustStock(request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(movement, "Stock adjusted successfully"));
    }

    @PostMapping("/reservations")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    public ResponseEntity<ApiResponse<StockReservationResponse>> reserveStock(
            @Valid @RequestBody CreateStockReservationRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating stock reservation: {} for product {} at warehouse {} location {}",
                request.getQuantity(), request.getProductId(), request.getWarehouseId(), request.getLocationId());
        
        StockReservationResponse reservation = inventoryManagementService.reserveStock(request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(reservation, "Stock reserved successfully"));
    }

    @DeleteMapping("/reservations/{reservationId}")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    public ResponseEntity<ApiResponse<Void>> releaseStockReservation(
            @PathVariable UUID reservationId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Releasing stock reservation: {} for tenant: {}", reservationId, tenantId);
        
        inventoryManagementService.releaseStockReservation(reservationId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Stock reservation released successfully"));
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<Page<StockMovementResponse>>> getStockMovements(
            @ModelAttribute StockMovementSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching stock movements with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<StockMovementResponse> movements = inventoryManagementService.getStockMovements(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(movements, "Stock movements retrieved successfully"));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<InventorySummaryResponse>> getInventorySummary(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting inventory summary for tenant: {}", tenantId);
        
        InventorySummaryResponse summary = inventoryManagementService.getInventorySummary(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(summary, "Inventory summary retrieved successfully"));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<List<StockItemResponse>>> getLowStockItems(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting low stock items for tenant: {}", tenantId);
        
        List<StockItemResponse> stockItems = inventoryManagementService.getLowStockItems(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItems, "Low stock items retrieved successfully"));
    }

    @GetMapping("/products/{productId}/stock")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<List<StockItemResponse>>> getStockItemsByProduct(
            @PathVariable UUID productId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting stock items for product: {} and tenant: {}", productId, tenantId);
        
        List<StockItemResponse> stockItems = inventoryManagementService.getStockItemsByProduct(productId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItems, "Stock items retrieved successfully"));
    }

    @GetMapping("/warehouses/{warehouseId}/stock")
    @PreAuthorize("hasAuthority('INVENTORY_READ')")
    public ResponseEntity<ApiResponse<List<StockItemResponse>>> getStockItemsByWarehouse(
            @PathVariable UUID warehouseId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting stock items for warehouse: {} and tenant: {}", warehouseId, tenantId);
        
        List<StockItemResponse> stockItems = inventoryManagementService.getStockItemsByWarehouse(warehouseId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(stockItems, "Stock items retrieved successfully"));
    }
}
