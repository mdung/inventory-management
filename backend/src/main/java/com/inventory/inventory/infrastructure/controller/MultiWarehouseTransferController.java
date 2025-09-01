package com.inventory.inventory.infrastructure.controller;

import com.inventory.common.domain.dto.ApiResponse;
import com.inventory.inventory.domain.service.MultiWarehouseTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Multi-Warehouse Transfer", description = "APIs for managing inventory transfers between warehouses")
public class MultiWarehouseTransferController {
    
    private final MultiWarehouseTransferService transferService;
    
    @PostMapping("/requests")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Create transfer request", description = "Create a new transfer request between warehouses")
    public ResponseEntity<ApiResponse<MultiWarehouseTransferService.TransferRequest>> createTransferRequest(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @RequestParam String sourceWarehouseId,
            @RequestParam String destinationWarehouseId,
            @RequestParam String productId,
            @RequestParam int quantity,
            @RequestParam MultiWarehouseTransferService.TransferPriority priority,
            @RequestParam MultiWarehouseTransferService.TransferReason reason) {
        
        try {
            MultiWarehouseTransferService.TransferRequest request = transferService.createTransferRequest(
                    tenantId, sourceWarehouseId, destinationWarehouseId, productId, quantity, priority, reason);
            
            return ResponseEntity.ok(ApiResponse.success(request, "Transfer request created successfully"));
        } catch (Exception e) {
            log.error("Error creating transfer request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to create transfer request: " + e.getMessage()));
        }
    }
    
    @PostMapping("/requests/{requestId}/approve")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Approve transfer request", description = "Approve a pending transfer request")
    public ResponseEntity<ApiResponse<Boolean>> approveTransferRequest(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @PathVariable String requestId,
            @RequestParam String approvedBy) {
        
        try {
            boolean approved = transferService.approveTransferRequest(requestId, approvedBy);
            if (approved) {
                return ResponseEntity.ok(ApiResponse.success(true, "Transfer request approved successfully"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Failed to approve transfer request"));
            }
        } catch (Exception e) {
            log.error("Error approving transfer request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to approve transfer request: " + e.getMessage()));
        }
    }
    
    @PostMapping("/requests/{requestId}/execute")
    @PreAuthorize("hasRole('WAREHOUSE_OPERATOR') or hasRole('WAREHOUSE_MANAGER')")
    @Operation(summary = "Execute transfer", description = "Execute an approved transfer request")
    public ResponseEntity<ApiResponse<MultiWarehouseTransferService.TransferExecution>> executeTransfer(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @PathVariable String requestId,
            @RequestParam String executedBy,
            @RequestParam String vehicleId,
            @RequestParam String routeId) {
        
        try {
            MultiWarehouseTransferService.TransferExecution execution = transferService.executeTransfer(
                    requestId, executedBy, vehicleId, routeId);
            
            if (execution != null) {
                return ResponseEntity.ok(ApiResponse.success(execution, "Transfer execution started successfully"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Failed to start transfer execution"));
            }
        } catch (Exception e) {
            log.error("Error executing transfer: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to execute transfer: " + e.getMessage()));
        }
    }
    
    @PostMapping("/executions/{executionId}/complete")
    @PreAuthorize("hasRole('WAREHOUSE_OPERATOR') or hasRole('WAREHOUSE_MANAGER')")
    @Operation(summary = "Complete transfer", description = "Complete a transfer execution")
    public ResponseEntity<ApiResponse<Boolean>> completeTransfer(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @PathVariable String executionId,
            @RequestParam int actualQuantity,
            @RequestParam BigDecimal unitCost,
            @RequestParam LocalDateTime actualArrival) {
        
        try {
            boolean completed = transferService.completeTransfer(executionId, actualQuantity, unitCost, actualArrival);
            if (completed) {
                return ResponseEntity.ok(ApiResponse.success(true, "Transfer completed successfully"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Failed to complete transfer"));
            }
        } catch (Exception e) {
            log.error("Error completing transfer: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to complete transfer: " + e.getMessage()));
        }
    }
    
    @PostMapping("/optimize")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Optimize transfer", description = "Optimize transfer routes, timing, and costs")
    public ResponseEntity<ApiResponse<MultiWarehouseTransferService.TransferOptimization>> optimizeTransfer(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @RequestParam String sourceWarehouseId,
            @RequestParam String destinationWarehouseId,
            @RequestBody(required = false) Map<String, Object> constraints) {
        
        try {
            if (constraints == null) {
                constraints = new HashMap<>();
            }
            
            MultiWarehouseTransferService.TransferOptimization optimization = transferService.optimizeTransfer(
                    tenantId, sourceWarehouseId, destinationWarehouseId, constraints);
            
            return ResponseEntity.ok(ApiResponse.success(optimization, "Transfer optimization completed successfully"));
        } catch (Exception e) {
            log.error("Error optimizing transfer: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to optimize transfer: " + e.getMessage()));
        }
    }
    
    @GetMapping("/requests/status/{status}")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Get transfer requests by status", description = "Retrieve transfer requests filtered by status")
    public ResponseEntity<ApiResponse<List<MultiWarehouseTransferService.TransferRequest>>> getTransferRequestsByStatus(
            @RequestHeader("X-Tenant-ID") String tenantId,
            @PathVariable MultiWarehouseTransferService.TransferStatus status) {
        
        try {
            List<MultiWarehouseTransferService.TransferRequest> requests = 
                    transferService.getTransferRequestsByStatus(tenantId, status);
            
            return ResponseEntity.ok(ApiResponse.success(requests, 
                    String.format("Retrieved %d transfer requests with status: %s", requests.size(), status)));
        } catch (Exception e) {
            log.error("Error retrieving transfer requests: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve transfer requests: " + e.getMessage()));
        }
    }
    
    @GetMapping("/executions/active")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Get active transfer executions", description = "Retrieve all active transfer executions")
    public ResponseEntity<ApiResponse<List<MultiWarehouseTransferService.TransferExecution>>> getActiveTransferExecutions(
            @RequestHeader("X-Tenant-ID") String tenantId) {
        
        try {
            List<MultiWarehouseTransferService.TransferExecution> executions = 
                    transferService.getActiveTransferExecutions(tenantId);
            
            return ResponseEntity.ok(ApiResponse.success(executions, 
                    String.format("Retrieved %d active transfer executions", executions.size())));
        } catch (Exception e) {
            log.error("Error retrieving active transfer executions: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve active transfer executions: " + e.getMessage()));
        }
    }
    
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('WAREHOUSE_MANAGER') or hasRole('INVENTORY_MANAGER')")
    @Operation(summary = "Get transfer statistics", description = "Retrieve comprehensive transfer statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransferStatistics(
            @RequestHeader("X-Tenant-ID") String tenantId) {
        
        try {
            Map<String, Object> statistics = transferService.getTransferStatistics(tenantId);
            
            return ResponseEntity.ok(ApiResponse.success(statistics, "Transfer statistics retrieved successfully"));
        } catch (Exception e) {
            log.error("Error retrieving transfer statistics: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to retrieve transfer statistics: " + e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check the health of the transfer service")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = Map.of(
                "status", "HEALTHY",
                "service", "MultiWarehouseTransferService",
                "timestamp", LocalDateTime.now(),
                "version", "1.0.0"
        );
        
        return ResponseEntity.ok(ApiResponse.success(health, "Transfer service is healthy"));
    }
}
