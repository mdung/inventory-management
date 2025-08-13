package com.inventory.sales.infrastructure.controller;

import com.inventory.sales.application.dto.*;
import com.inventory.sales.application.service.SalesOrderManagementService;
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
@RequestMapping("/api/v1/sales-orders")
@RequiredArgsConstructor
@Slf4j
public class SalesOrderController {

    private final SalesOrderManagementService salesOrderManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('SALES_ORDER_READ')")
    public ResponseEntity<ApiResponse<Page<SalesOrderResponse>>> searchSalesOrders(
            @ModelAttribute SalesOrderSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching sales orders with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<SalesOrderResponse> salesOrders = salesOrderManagementService.searchSalesOrders(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrders, "Sales orders retrieved successfully"));
    }

    @GetMapping("/{salesOrderId}")
    @PreAuthorize("hasAuthority('SALES_ORDER_READ')")
    public ResponseEntity<ApiResponse<SalesOrderResponse>> getSalesOrderById(
            @PathVariable UUID salesOrderId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting sales order by ID: {} for tenant: {}", salesOrderId, tenantId);
        
        SalesOrderResponse salesOrder = salesOrderManagementService.getSalesOrderById(salesOrderId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrder, "Sales order retrieved successfully"));
    }

    @GetMapping("/order-number/{orderNumber}")
    @PreAuthorize("hasAuthority('SALES_ORDER_READ')")
    public ResponseEntity<ApiResponse<SalesOrderResponse>> getSalesOrderByOrderNumber(
            @PathVariable String orderNumber,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting sales order by order number: {} for tenant: {}", orderNumber, tenantId);
        
        SalesOrderResponse salesOrder = salesOrderManagementService.getSalesOrderByOrderNumber(orderNumber, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrder, "Sales order retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SALES_ORDER_CREATE')")
    public ResponseEntity<ApiResponse<SalesOrderResponse>> createSalesOrder(
            @Valid @RequestBody CreateSalesOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating new sales order for customer: {} for tenant: {}", request.getCustomerId(), tenantId);
        
        SalesOrderResponse salesOrder = salesOrderManagementService.createSalesOrder(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(salesOrder, "Sales order created successfully"));
    }

    @PutMapping("/{salesOrderId}")
    @PreAuthorize("hasAuthority('SALES_ORDER_UPDATE')")
    public ResponseEntity<ApiResponse<SalesOrderResponse>> updateSalesOrder(
            @PathVariable UUID salesOrderId,
            @Valid @RequestBody UpdateSalesOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Updating sales order with ID: {} for tenant: {}", salesOrderId, tenantId);
        
        SalesOrderResponse salesOrder = salesOrderManagementService.updateSalesOrder(salesOrderId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrder, "Sales order updated successfully"));
    }

    @DeleteMapping("/{salesOrderId}")
    @PreAuthorize("hasAuthority('SALES_ORDER_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteSalesOrder(
            @PathVariable UUID salesOrderId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting sales order with ID: {} for tenant: {}", salesOrderId, tenantId);
        
        salesOrderManagementService.deleteSalesOrder(salesOrderId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Sales order deleted successfully"));
    }

    @PatchMapping("/{salesOrderId}/status")
    @PreAuthorize("hasAuthority('SALES_ORDER_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> updateSalesOrderStatus(
            @PathVariable UUID salesOrderId,
            @RequestParam String status,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Updating sales order status to: {} for sales order ID: {} and tenant: {}", status, salesOrderId, tenantId);
        
        salesOrderManagementService.updateSalesOrderStatus(salesOrderId, status, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Sales order status updated successfully"));
    }

    @PostMapping("/{salesOrderId}/ship")
    @PreAuthorize("hasAuthority('SALES_ORDER_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> shipSalesOrder(
            @PathVariable UUID salesOrderId,
            @Valid @RequestBody ShipSalesOrderRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Shipping sales order with ID: {} for tenant: {}", salesOrderId, tenantId);
        
        salesOrderManagementService.shipSalesOrder(salesOrderId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Sales order shipped successfully"));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAuthority('SALES_ORDER_READ')")
    public ResponseEntity<ApiResponse<List<SalesOrderResponse>>> getSalesOrdersByCustomer(
            @PathVariable UUID customerId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting sales orders for customer: {} and tenant: {}", customerId, tenantId);
        
        List<SalesOrderResponse> salesOrders = salesOrderManagementService.getSalesOrdersByCustomer(customerId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrders, "Sales orders retrieved successfully"));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('SALES_ORDER_READ')")
    public ResponseEntity<ApiResponse<List<SalesOrderResponse>>> getSalesOrdersByStatus(
            @PathVariable String status,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting sales orders with status: {} for tenant: {}", status, tenantId);
        
        List<SalesOrderResponse> salesOrders = salesOrderManagementService.getSalesOrdersByStatus(status, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(salesOrders, "Sales orders retrieved successfully"));
    }
}
