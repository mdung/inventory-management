package com.inventory.purchasing.infrastructure.controller;

import com.inventory.purchasing.application.dto.*;
import com.inventory.purchasing.application.service.PurchaseOrderManagementService;
import com.inventory.purchasing.domain.entity.PurchaseOrder;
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
@RequestMapping("/api/v1/purchase-orders")
@RequiredArgsConstructor
@Slf4j
public class PurchaseOrderController {

    private final PurchaseOrderManagementService purchaseOrderManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<Page<PurchaseOrderResponse>>> searchPurchaseOrders(
            @ModelAttribute PurchaseOrderSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching purchase orders with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<PurchaseOrderResponse> purchaseOrders = purchaseOrderManagementService.searchPurchaseOrders(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrders, "Purchase orders retrieved successfully"));
    }

    @GetMapping("/{purchaseOrderId}")
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> getPurchaseOrderById(
            @PathVariable UUID purchaseOrderId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting purchase order by ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrderResponse purchaseOrder = purchaseOrderManagementService.getPurchaseOrderById(purchaseOrderId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrder, "Purchase order retrieved successfully"));
    }

    @GetMapping("/po-number/{poNumber}")
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> getPurchaseOrderByPoNumber(
            @PathVariable String poNumber,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting purchase order by PO number: {} for tenant: {}", poNumber, tenantId);
        
        PurchaseOrderResponse purchaseOrder = purchaseOrderManagementService.getPurchaseOrderByPoNumber(poNumber, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrder, "Purchase order retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PURCHASING_CREATE')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> createPurchaseOrder(
            @Valid @RequestBody CreatePurchaseOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating new purchase order for supplier: {} for tenant: {}", request.getSupplierId(), tenantId);
        
        PurchaseOrderResponse purchaseOrder = purchaseOrderManagementService.createPurchaseOrder(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(purchaseOrder, "Purchase order created successfully"));
    }

    @PutMapping("/{purchaseOrderId}")
    @PreAuthorize("hasAuthority('PURCHASING_UPDATE')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> updatePurchaseOrder(
            @PathVariable UUID purchaseOrderId,
            @Valid @RequestBody UpdatePurchaseOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Updating purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrderResponse purchaseOrder = purchaseOrderManagementService.updatePurchaseOrder(purchaseOrderId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrder, "Purchase order updated successfully"));
    }

    @DeleteMapping("/{purchaseOrderId}")
    @PreAuthorize("hasAuthority('PURCHASING_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deletePurchaseOrder(
            @PathVariable UUID purchaseOrderId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        purchaseOrderManagementService.deletePurchaseOrder(purchaseOrderId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Purchase order deleted successfully"));
    }

    @PatchMapping("/{purchaseOrderId}/status")
    @PreAuthorize("hasAuthority('PURCHASING_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> updatePurchaseOrderStatus(
            @PathVariable UUID purchaseOrderId,
            @RequestParam PurchaseOrder.PurchaseOrderStatus status,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Updating purchase order status to: {} for purchase order ID: {} and tenant: {}", status, purchaseOrderId, tenantId);
        
        purchaseOrderManagementService.updatePurchaseOrderStatus(purchaseOrderId, status, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Purchase order status updated successfully"));
    }

    @PostMapping("/{purchaseOrderId}/receive")
    @PreAuthorize("hasAuthority('PURCHASING_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> receivePurchaseOrder(
            @PathVariable UUID purchaseOrderId,
            @Valid @RequestBody ReceivePurchaseOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Receiving purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        purchaseOrderManagementService.receivePurchaseOrder(purchaseOrderId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Purchase order received successfully"));
    }

    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> getPurchaseOrdersBySupplier(
            @PathVariable UUID supplierId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting purchase orders for supplier: {} and tenant: {}", supplierId, tenantId);
        
        List<PurchaseOrderResponse> purchaseOrders = purchaseOrderManagementService.getPurchaseOrdersBySupplier(supplierId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrders, "Purchase orders retrieved successfully"));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> getPurchaseOrdersByStatus(
            @PathVariable PurchaseOrder.PurchaseOrderStatus status,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting purchase orders with status: {} for tenant: {}", status, tenantId);
        
        List<PurchaseOrderResponse> purchaseOrders = purchaseOrderManagementService.getPurchaseOrdersByStatus(status, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(purchaseOrders, "Purchase orders retrieved successfully"));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('PURCHASING_READ')")
    public ResponseEntity<ApiResponse<PurchaseOrderSummaryResponse>> getPurchaseOrderSummary(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting purchase order summary for tenant: {}", tenantId);
        
        PurchaseOrderSummaryResponse summary = purchaseOrderManagementService.getPurchaseOrderSummary(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(summary, "Purchase order summary retrieved successfully"));
    }
}
