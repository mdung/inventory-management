package com.inventory.purchasing.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.purchasing.domain.entity.PurchaseOrder;
import com.inventory.purchasing.domain.entity.PurchaseOrderLine;
import com.inventory.purchasing.domain.repository.PurchaseOrderRepository;
import com.inventory.purchasing.domain.repository.PurchaseOrderLineRepository;
import com.inventory.purchasing.application.dto.*;
import com.inventory.masterdata.domain.entity.Supplier;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.repository.SupplierRepository;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.inventory.domain.service.InventoryPostingService;
import com.inventory.inventory.domain.enums.MovementType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseOrderManagementService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderLineRepository purchaseOrderLineRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryPostingService inventoryPostingService;

    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponse> searchPurchaseOrders(PurchaseOrderSearchRequest searchRequest, Pageable pageable, String tenantId) {
        log.debug("Searching purchase orders with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        // Normalize inputs
        var supplierId = searchRequest.getSupplierId();
        var statusEnum = toEnumOrNull(searchRequest.getStatus());
        var dateFromLdt = startOfDayOrNull(searchRequest.getDateFrom());
        var dateToLdt = endOfDayOrNull(searchRequest.getDateTo());
        var poLike = likeOrNull(searchRequest.getSearch() != null ? searchRequest.getSearch() : searchRequest.getPoNumber());
        
        Page<PurchaseOrder> purchaseOrders;
        if (statusEnum == null) {
            purchaseOrders = purchaseOrderRepository.findByCriteriaNoStatus(
                    supplierId, dateFromLdt, dateToLdt, poLike, tenantId, pageable);
        } else {
            purchaseOrders = purchaseOrderRepository.findByCriteriaWithStatus(
                    supplierId, statusEnum, dateFromLdt, dateToLdt, poLike, tenantId, pageable);
        }
        
        return purchaseOrders.map(this::mapToPurchaseOrderResponse);
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderById(UUID purchaseOrderId, String tenantId) {
        log.debug("Getting purchase order by ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdAndTenantId(purchaseOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + purchaseOrderId));
        
        return mapToPurchaseOrderResponse(purchaseOrder);
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrderByPoNumber(String poNumber, String tenantId) {
        log.debug("Getting purchase order by PO number: {} for tenant: {}", poNumber, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByPoNumberAndTenantId(poNumber, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with PO number: " + poNumber));
        
        return mapToPurchaseOrderResponse(purchaseOrder);
    }

    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest request, String tenantId) {
        log.info("Creating new purchase order for supplier: {} for tenant: {}", request.getSupplierId(), tenantId);
        
        validateCreatePurchaseOrderRequest(request);
        
        // Check if PO number already exists
        if (purchaseOrderRepository.existsByPoNumberAndTenantId(request.getPoNumber(), tenantId)) {
            throw new BusinessException("Purchase order with PO number '" + request.getPoNumber() + "' already exists");
        }
        
        // Validate supplier exists
        Supplier supplier = supplierRepository.findByIdAndTenantId(request.getSupplierId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + request.getSupplierId()));
        
        // Validate warehouse exists
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        // Create purchase order with proper date handling
        LocalDateTime orderDateTime = request.getOrderDate() != null ? 
            request.getOrderDate().atStartOfDay() : LocalDateTime.now();
        
        PurchaseOrder purchaseOrder = PurchaseOrder.builder()
                .poNumber(request.getPoNumber())
                .supplier(supplier)
                .deliveryWarehouse(warehouse)
                .orderDate(orderDateTime)
                .expectedDeliveryDate(request.getExpectedDeliveryDate() != null ? 
                    request.getExpectedDeliveryDate().atStartOfDay() : null)
                .status(PurchaseOrder.PurchaseOrderStatus.DRAFT)
                .notes(request.getNotes())
                .tenantId(tenantId)
                .build();
        
        PurchaseOrder savedPurchaseOrder = purchaseOrderRepository.save(purchaseOrder);
        
        // Create purchase order lines
        List<PurchaseOrderLine> lines = request.getLines().stream()
                .map(lineRequest -> createPurchaseOrderLine(lineRequest, savedPurchaseOrder, tenantId))
                .collect(Collectors.toList());
        
        purchaseOrderLineRepository.saveAll(lines);
        
        // Update total amounts
        savedPurchaseOrder.setTotalAmount(calculateTotalAmount(lines));
        savedPurchaseOrder.setTotalQuantity(calculateTotalQuantity(lines));
        
        PurchaseOrder finalPurchaseOrder = purchaseOrderRepository.save(savedPurchaseOrder);
        
        log.info("Purchase order created successfully with ID: {}", finalPurchaseOrder.getId());
        
        return mapToPurchaseOrderResponse(finalPurchaseOrder);
    }

    @Transactional
    public PurchaseOrderResponse updatePurchaseOrder(UUID purchaseOrderId, UpdatePurchaseOrderRequest request, String tenantId) {
        log.info("Updating purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdAndTenantId(purchaseOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + purchaseOrderId));
        
        // Check if order can be updated
        if (!canUpdatePurchaseOrder(purchaseOrder)) {
            throw new BusinessException("Purchase order cannot be updated in current status: " + purchaseOrder.getStatus());
        }
        
        validateUpdatePurchaseOrderRequest(request);
        
        // Update fields
        // FIX 1: Convert LocalDate to LocalDateTime for expectedDeliveryDate
        LocalDateTime expectedDeliveryDateTime = request.getExpectedDeliveryDate() != null ? 
            request.getExpectedDeliveryDate().atStartOfDay() : null;
        purchaseOrder.setExpectedDeliveryDate(expectedDeliveryDateTime);
        purchaseOrder.setNotes(request.getNotes());
        
        // Update lines if provided
        if (request.getLines() != null && !request.getLines().isEmpty()) {
            // Remove existing lines
            purchaseOrderLineRepository.deleteByPurchaseOrderId(purchaseOrderId);
            
            // Create new lines
            List<PurchaseOrderLine> lines = request.getLines().stream()
                    .map(lineRequest -> createPurchaseOrderLine(lineRequest, purchaseOrder, tenantId))
                    .collect(Collectors.toList());
            
            purchaseOrderLineRepository.saveAll(lines);
            
            // Update total amounts
            purchaseOrder.setTotalAmount(calculateTotalAmount(lines));
            purchaseOrder.setTotalQuantity(calculateTotalQuantity(lines));
        }
        
        PurchaseOrder updatedPurchaseOrder = purchaseOrderRepository.save(purchaseOrder);
        log.info("Purchase order updated successfully with ID: {}", updatedPurchaseOrder.getId());
        
        return mapToPurchaseOrderResponse(updatedPurchaseOrder);
    }

    @Transactional
    public void deletePurchaseOrder(UUID purchaseOrderId, String tenantId) {
        log.info("Deleting purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdAndTenantId(purchaseOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + purchaseOrderId));
        
        // Check if order can be deleted
        if (!canDeletePurchaseOrder(purchaseOrder)) {
            throw new BusinessException("Purchase order cannot be deleted in current status: " + purchaseOrder.getStatus());
        }
        
        // Delete lines first
        purchaseOrderLineRepository.deleteByPurchaseOrderId(purchaseOrderId);
        
        // Delete purchase order
        purchaseOrderRepository.delete(purchaseOrder);
        log.info("Purchase order deleted successfully with ID: {}", purchaseOrderId);
    }

    @Transactional
    public void updatePurchaseOrderStatus(UUID purchaseOrderId, PurchaseOrder.PurchaseOrderStatus status, String tenantId) {
        log.info("Updating purchase order status to: {} for purchase order ID: {} and tenant: {}", status, purchaseOrderId, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdAndTenantId(purchaseOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + purchaseOrderId));
        
        // Validate status transition
        if (!isValidStatusTransition(purchaseOrder.getStatus(), status)) {
            throw new BusinessException("Invalid status transition from " + purchaseOrder.getStatus() + " to " + status);
        }
        
        purchaseOrder.setStatus(status);
        purchaseOrderRepository.save(purchaseOrder);
        log.info("Purchase order status updated successfully to: {}", status);
    }

    @Transactional
    public void receivePurchaseOrder(UUID purchaseOrderId, ReceivePurchaseOrderRequest request, String tenantId) {
        log.info("Receiving purchase order with ID: {} for tenant: {}", purchaseOrderId, tenantId);
        
        PurchaseOrder purchaseOrder = purchaseOrderRepository.findByIdAndTenantId(purchaseOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with ID: " + purchaseOrderId));
        
        // Check if order can be received
        if (!PurchaseOrder.PurchaseOrderStatus.APPROVED.equals(purchaseOrder.getStatus())) {
            throw new BusinessException("Purchase order must be approved before receiving");
        }
        
        // Process each received line - FIX 4: use nested type consistently
        for (ReceivePurchaseOrderRequest.ReceiveLineRequest lineRequest : request.getLines()) {
            PurchaseOrderLine line = purchaseOrderLineRepository.findByIdAndTenantId(lineRequest.getLineId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase order line not found with ID: " + lineRequest.getLineId()));
            
        // Post inventory movement - FIX 5: map MovementType enum
        inventoryPostingService.postMovement(
                line.getProduct().getId(),
                purchaseOrder.getDeliveryWarehouse().getId(),
                lineRequest.getLocationId(),
                mapMovementType(MovementType.RECEIPT),
                lineRequest.getQuantityReceived(),
                purchaseOrder.getOrderNumber(),
                "PURCHASE_ORDER",
                purchaseOrderId,
                lineRequest.getNotes(),
                tenantId
        );
            
            // Update received quantity
            line.setQuantityReceived(line.getQuantityReceived().add(lineRequest.getQuantityReceived()));
        }
        
        // Update order status
        if (isFullyReceived(purchaseOrder)) {
            purchaseOrder.setStatus(PurchaseOrder.PurchaseOrderStatus.FULLY_RECEIVED);
        } else {
            purchaseOrder.setStatus(PurchaseOrder.PurchaseOrderStatus.PARTIALLY_RECEIVED);
        }
        
        purchaseOrderRepository.save(purchaseOrder);
        log.info("Purchase order received successfully with ID: {}", purchaseOrderId);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getPurchaseOrdersBySupplier(UUID supplierId, String tenantId) {
        log.debug("Getting purchase orders for supplier: {} and tenant: {}", supplierId, tenantId);
        
        List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findBySupplierIdAndTenantId(supplierId, tenantId);
        return purchaseOrders.stream()
                .map(this::mapToPurchaseOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> getPurchaseOrdersByStatus(PurchaseOrder.PurchaseOrderStatus status, String tenantId) {
        log.debug("Getting purchase orders with status: {} for tenant: {}", status, tenantId);
        
        List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findByStatusAndTenantId(status, tenantId);
        return purchaseOrders.stream()
                .map(this::mapToPurchaseOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PurchaseOrderSummaryResponse getPurchaseOrderSummary(String tenantId) {
        log.debug("Getting purchase order summary for tenant: {}", tenantId);
        
        // Use the no-status method since we want all orders for summary
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findByCriteriaNoStatus(
                null, null, null, null, tenantId, Pageable.unpaged()).getContent();
        
        long totalPurchaseOrders = allOrders.size();
        long pendingApprovalCount = allOrders.stream()
                .filter(po -> PurchaseOrder.PurchaseOrderStatus.DRAFT.equals(po.getStatus()))
                .count();
        long orderedCount = allOrders.stream()
                .filter(po -> PurchaseOrder.PurchaseOrderStatus.ORDERED.equals(po.getStatus()))
                .count();
        long receivedCount = allOrders.stream()
                .filter(po -> PurchaseOrder.PurchaseOrderStatus.FULLY_RECEIVED.equals(po.getStatus()))
                .count();
        
        BigDecimal totalValue = allOrders.stream()
                .map(PurchaseOrder::getTotalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal averageOrderValue = totalPurchaseOrders > 0 ? 
                totalValue.divide(BigDecimal.valueOf(totalPurchaseOrders), 2, java.math.RoundingMode.HALF_UP) : 
                BigDecimal.ZERO;
        
        return PurchaseOrderSummaryResponse.builder()
                .totalPurchaseOrders(totalPurchaseOrders)
                .pendingApprovalCount(pendingApprovalCount)
                .orderedCount(orderedCount)
                .receivedCount(receivedCount)
                .totalValue(totalValue)
                .averageOrderValue(averageOrderValue)
                .build();
    }

    private PurchaseOrderLine createPurchaseOrderLine(CreatePurchaseOrderLineRequest lineRequest, PurchaseOrder purchaseOrder, String tenantId) {
        // Validate product exists
        Product product = productRepository.findByIdAndTenantId(lineRequest.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + lineRequest.getProductId()));
        
        return PurchaseOrderLine.builder()
                .purchaseOrder(purchaseOrder)
                .product(product)
                .quantity(lineRequest.getQuantity())
                .unitPrice(lineRequest.getUnitPrice())
                .notes(lineRequest.getNotes())
                .tenantId(tenantId)
                .build();
    }

    private BigDecimal calculateTotalAmount(List<PurchaseOrderLine> lines) {
        return lines.stream()
                .map(line -> line.getUnitPrice().multiply(line.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalQuantity(List<PurchaseOrderLine> lines) {
        return lines.stream()
                .map(PurchaseOrderLine::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean canUpdatePurchaseOrder(PurchaseOrder purchaseOrder) {
        return PurchaseOrder.PurchaseOrderStatus.DRAFT.equals(purchaseOrder.getStatus()) || 
               PurchaseOrder.PurchaseOrderStatus.APPROVED.equals(purchaseOrder.getStatus());
    }

    private boolean canDeletePurchaseOrder(PurchaseOrder purchaseOrder) {
        return PurchaseOrder.PurchaseOrderStatus.DRAFT.equals(purchaseOrder.getStatus());
    }

    private boolean isValidStatusTransition(PurchaseOrder.PurchaseOrderStatus currentStatus, PurchaseOrder.PurchaseOrderStatus newStatus) {
        // Define valid status transitions
        if (PurchaseOrder.PurchaseOrderStatus.DRAFT.equals(currentStatus)) {
            return PurchaseOrder.PurchaseOrderStatus.APPROVED.equals(newStatus) || PurchaseOrder.PurchaseOrderStatus.CANCELLED.equals(newStatus);
        } else if (PurchaseOrder.PurchaseOrderStatus.APPROVED.equals(currentStatus)) {
            return PurchaseOrder.PurchaseOrderStatus.ORDERED.equals(newStatus) || PurchaseOrder.PurchaseOrderStatus.CANCELLED.equals(newStatus);
        } else if (PurchaseOrder.PurchaseOrderStatus.ORDERED.equals(currentStatus)) {
            return PurchaseOrder.PurchaseOrderStatus.PARTIALLY_RECEIVED.equals(newStatus) || PurchaseOrder.PurchaseOrderStatus.FULLY_RECEIVED.equals(newStatus) || PurchaseOrder.PurchaseOrderStatus.CANCELLED.equals(newStatus);
        } else if (PurchaseOrder.PurchaseOrderStatus.PARTIALLY_RECEIVED.equals(currentStatus)) {
            return PurchaseOrder.PurchaseOrderStatus.FULLY_RECEIVED.equals(newStatus);
        }
        return false;
    }

    private boolean isFullyReceived(PurchaseOrder purchaseOrder) {
        List<PurchaseOrderLine> lines = purchaseOrderLineRepository.findByPurchaseOrderId(purchaseOrder.getId());
        return lines.stream().allMatch(line -> 
                line.getQuantityReceived().compareTo(line.getQuantity()) >= 0);
    }

    private void validateCreatePurchaseOrderRequest(CreatePurchaseOrderRequest request) {
        if (request.getPoNumber() == null || request.getPoNumber().trim().isEmpty()) {
            throw new BusinessException("PO number is required");
        }
        if (request.getSupplierId() == null) {
            throw new BusinessException("Supplier ID is required");
        }
        if (request.getWarehouseId() == null) {
            throw new BusinessException("Warehouse ID is required");
        }
        if (request.getLines() == null || request.getLines().isEmpty()) {
            throw new BusinessException("At least one line item is required");
        }
    }

    private void validateUpdatePurchaseOrderRequest(UpdatePurchaseOrderRequest request) {
        if (request.getLines() != null && request.getLines().isEmpty()) {
            throw new BusinessException("Lines cannot be empty");
        }
    }

    PurchaseOrderResponse mapToPurchaseOrderResponse(PurchaseOrder purchaseOrder) {
        List<PurchaseOrderLineResponse> lines = purchaseOrderLineRepository.findByPurchaseOrderId(purchaseOrder.getId())
                .stream()
                .map(this::mapToPurchaseOrderLineResponse)
                .collect(Collectors.toList());
        
        PurchaseOrderResponse.PurchaseOrderResponseBuilder b = PurchaseOrderResponse.builder()
                .id(purchaseOrder.getId())
                .poNumber(purchaseOrder.getPoNumber())
                .orderDate(purchaseOrder.getOrderDate() != null ? 
                    purchaseOrder.getOrderDate().toLocalDate() : null)
                .expectedDeliveryDate(purchaseOrder.getExpectedDeliveryDate() != null ? 
                    purchaseOrder.getExpectedDeliveryDate().toLocalDate() : null)
                .status(purchaseOrder.getStatus() != null ? purchaseOrder.getStatus().name() : null)
                .totalAmount(purchaseOrder.getTotalAmount())
                .totalQuantity(purchaseOrder.getTotalQuantity())
                .notes(purchaseOrder.getNotes())
                .lines(lines)
                .createdAt(purchaseOrder.getCreatedAt())
                .updatedAt(purchaseOrder.getUpdatedAt());

        // --- Null-safe supplier mapping ---
        UUID supplierId = purchaseOrder.getSupplier() != null ? purchaseOrder.getSupplier().getId() : null;
        String supplierName = purchaseOrder.getSupplier() != null ? purchaseOrder.getSupplier().getName() : null;
        b.supplierId(supplierId);
        b.supplierName(supplierName);

        // --- Null-safe warehouse mapping ---
        UUID warehouseId = purchaseOrder.getDeliveryWarehouseId();
        String warehouseName = null;

        if (purchaseOrder.getDeliveryWarehouse() != null) {
            if (warehouseId == null) {
                warehouseId = purchaseOrder.getDeliveryWarehouse().getId();
            }
            try {
                warehouseName = purchaseOrder.getDeliveryWarehouse().getName();
            } catch (Exception ignored) { /* remain null-safe */ }
        }

        b.warehouseId(warehouseId);
        b.warehouseName(warehouseName);

        return b.build();
    }

    private PurchaseOrderLineResponse mapToPurchaseOrderLineResponse(PurchaseOrderLine line) {
        return PurchaseOrderLineResponse.builder()
                .id(line.getId())
                .productId(line.getProduct().getId())
                .productName(line.getProduct().getName())
                .productSku(line.getProduct().getSku())
                .quantity(line.getQuantity())
                .quantityReceived(line.getQuantityReceived())
                .unitPrice(line.getUnitPrice())
                .totalPrice(line.getUnitPrice().multiply(line.getQuantity()))
                .notes(line.getNotes())
                .build();
    }


    // FIX 5: Map MovementType enum
    private com.inventory.inventory.domain.entity.StockMovement.MovementType mapMovementType(MovementType movementType) {
        return com.inventory.inventory.domain.entity.StockMovement.MovementType.valueOf(movementType.name());
    }

    /**
     * Helper method to convert search parameters to LIKE patterns.
     * Returns null if input is null or empty, otherwise returns lowercase string wrapped with % wildcards.
     */
    private static String likeOrNull(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return "%" + s.trim().toLowerCase() + "%";
    }

    // Normalization helper methods
    private PurchaseOrder.PurchaseOrderStatus toEnumOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try {
            return PurchaseOrder.PurchaseOrderStatus.valueOf(t.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid purchase order status: {}", s);
            return null;
        }
    }

    private LocalDateTime startOfDayOrNull(LocalDate d) {
        return d == null ? null : d.atStartOfDay();
    }

    private LocalDateTime endOfDayOrNull(LocalDate d) {
        return d == null ? null : d.atTime(LocalTime.of(23, 59, 59));
    }
}
