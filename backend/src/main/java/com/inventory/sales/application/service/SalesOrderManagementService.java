package com.inventory.sales.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.sales.domain.entity.SalesOrder;
import com.inventory.sales.domain.entity.SalesOrderLine;
import com.inventory.sales.domain.repository.SalesOrderRepository;
import com.inventory.sales.domain.repository.SalesOrderLineRepository;
import com.inventory.sales.application.dto.*;
import com.inventory.masterdata.domain.entity.Customer;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.repository.CustomerRepository;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.inventory.domain.service.InventoryPostingService;
import com.inventory.inventory.domain.service.StockReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalesOrderManagementService {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderLineRepository salesOrderLineRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryPostingService inventoryPostingService;
    private final StockReservationService stockReservationService;

    @Transactional(readOnly = true)
    public Page<SalesOrderResponse> searchSalesOrders(
            SalesOrderSearchRequest searchRequest,
            Pageable pageable,
            String tenantId) {

        LocalDate dateFrom = searchRequest.getDateFrom(); // LocalDate (may be null)
        LocalDate dateTo   = searchRequest.getDateTo();   // LocalDate (may be null)

        LocalDateTime fromTs = (dateFrom == null) ? null : dateFrom.atStartOfDay();
        LocalDateTime toTs   = (dateTo   == null) ? null : dateTo.atTime(LocalTime.MAX);

        Page<SalesOrder> salesOrders = salesOrderRepository.findBySearchCriteria(
                searchRequest.getCustomerId(),
                parseStatusOrNull(searchRequest.getStatus()),   // <-- enum
                fromTs,
                toTs,
                likeOrNull(searchRequest.getOrderNumber()),
                tenantId,
                pageable
        );

        return salesOrders.map(this::mapToSalesOrderResponse);
    }

    @Transactional(readOnly = true)
    public List<SalesOrderResponse> getSalesOrdersByStatus(String status, String tenantId) {
        SalesOrder.SalesOrderStatus enumStatus = parseStatusOrNull(status);
        List<SalesOrder> salesOrders = (enumStatus == null)
                ? List.of()
                : salesOrderRepository.findByStatusAndTenantId(enumStatus, tenantId);

        return salesOrders.stream()
                .map(this::mapToSalesOrderResponse)
                .collect(Collectors.toList());
    }

    private static SalesOrder.SalesOrderStatus parseStatusOrNull(String s) {
        if (s == null || s.isBlank()) return null;
        return SalesOrder.SalesOrderStatus.valueOf(s.trim().toUpperCase());
    }

    // --- helpers ---

    @Transactional(readOnly = true)
    public SalesOrderResponse getSalesOrderById(UUID salesOrderId, String tenantId) {
        log.debug("Getting sales order by ID: {} for tenant: {}", salesOrderId, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findByIdAndTenantId(salesOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with ID: " + salesOrderId));

        return mapToSalesOrderResponse(salesOrder);
    }

    @Transactional(readOnly = true)
    public SalesOrderResponse getSalesOrderByOrderNumber(String soNumber, String tenantId) {
        log.debug("Getting sales order by SO number: {} for tenant: {}", soNumber, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findBySoNumberAndTenantId(soNumber, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with SO number: " + soNumber));

        return mapToSalesOrderResponse(salesOrder);
    }

    @Transactional
    public SalesOrderResponse createSalesOrder(CreateSalesOrderRequest request, String tenantId) {
        log.info("Creating new sales order for customer: {} for tenant: {}", request.getCustomerId(), tenantId);

        validateCreateSalesOrderRequest(request);

        // Check if SO number already exists
        if (salesOrderRepository.existsBySoNumberAndTenantId(request.getSoNumber(), tenantId)) {
            throw new BusinessException("Sales order with SO number '" + request.getSoNumber() + "' already exists");
        }

        // Validate customer exists
        Customer customer = customerRepository.findByIdAndTenantId(request.getCustomerId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        // Validate warehouse exists
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));

        // Create sales order
        SalesOrder salesOrder = SalesOrder.builder()
                .soNumber(request.getSoNumber())
                .customer(customer)
                .warehouseId(request.getWarehouseId())
                .orderDate(request.getOrderDate().atStartOfDay())
                .expectedShipDate(request.getExpectedShipDate().atStartOfDay())
                .status(SalesOrder.SalesOrderStatus.DRAFT)
                .notes(request.getNotes())
                .tenantId(tenantId)
                .build();

        SalesOrder savedSalesOrder = salesOrderRepository.save(salesOrder);

        // Create sales order lines
        List<SalesOrderLine> lines = request.getLines().stream()
                .map(lineRequest -> createSalesOrderLine(lineRequest, savedSalesOrder, tenantId))
                .collect(Collectors.toList());

        salesOrderLineRepository.saveAll(lines);

        // Update total amounts
        savedSalesOrder.setTotalAmount(calculateTotalAmount(lines));
        savedSalesOrder.setTotalQuantity(calculateTotalQuantity(lines));

        SalesOrder finalSalesOrder = salesOrderRepository.save(savedSalesOrder);

        log.info("Sales order created successfully with ID: {}", finalSalesOrder.getId());

        return mapToSalesOrderResponse(finalSalesOrder);
    }

    @Transactional
    public SalesOrderResponse updateSalesOrder(UUID salesOrderId, UpdateSalesOrderRequest request, String tenantId) {
        log.info("Updating sales order with ID: {} for tenant: {}", salesOrderId, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findByIdAndTenantId(salesOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with ID: " + salesOrderId));

        // Check if order can be updated
        if (!canUpdateSalesOrder(salesOrder)) {
            throw new BusinessException("Sales order cannot be updated in current status: " + salesOrder.getStatus());
        }

        validateUpdateSalesOrderRequest(request);

        // Update fields
        salesOrder.setExpectedShipDate(request.getExpectedShipDate().atStartOfDay());
        salesOrder.setNotes(request.getNotes());

        // Update lines if provided
        if (request.getLines() != null && !request.getLines().isEmpty()) {
            // Remove existing lines
            salesOrderLineRepository.deleteBySalesOrderId(salesOrderId);

            // Create new lines
            List<SalesOrderLine> lines = request.getLines().stream()
                    .map(lineRequest -> createSalesOrderLine(lineRequest, salesOrder, tenantId))
                    .collect(Collectors.toList());

            salesOrderLineRepository.saveAll(lines);

            // Update total amounts
            salesOrder.setTotalAmount(calculateTotalAmount(lines));
            salesOrder.setTotalQuantity(calculateTotalQuantity(lines));
        }

        SalesOrder updatedSalesOrder = salesOrderRepository.save(salesOrder);
        log.info("Sales order updated successfully with ID: {}", updatedSalesOrder.getId());

        return mapToSalesOrderResponse(updatedSalesOrder);
    }

    @Transactional
    public void deleteSalesOrder(UUID salesOrderId, String tenantId) {
        log.info("Deleting sales order with ID: {} for tenant: {}", salesOrderId, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findByIdAndTenantId(salesOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with ID: " + salesOrderId));

        // Check if order can be deleted
        if (!canDeleteSalesOrder(salesOrder)) {
            throw new BusinessException("Sales order cannot be deleted in current status: " + salesOrder.getStatus());
        }

        // Delete lines first
        salesOrderLineRepository.deleteBySalesOrderId(salesOrderId);

        // Delete sales order
        salesOrderRepository.delete(salesOrder);
        log.info("Sales order deleted successfully with ID: {}", salesOrderId);
    }

    @Transactional
    public void updateSalesOrderStatus(UUID salesOrderId, String status, String tenantId) {
        log.info("Updating sales order status to: {} for sales order ID: {} and tenant: {}", status, salesOrderId, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findByIdAndTenantId(salesOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with ID: " + salesOrderId));

        // Validate status transition
        if (!isValidStatusTransition(salesOrder.getStatus().name(), status)) {
            throw new BusinessException("Invalid status transition from " + salesOrder.getStatus() + " to " + status);
        }

        salesOrder.setStatus(SalesOrder.SalesOrderStatus.valueOf(status.trim().toUpperCase()));

        salesOrderRepository.save(salesOrder);
        log.info("Sales order status updated successfully to: {}", status);
    }

    @Transactional
    public void shipSalesOrder(UUID salesOrderId, ShipSalesOrderRequest request, String tenantId) {
        log.info("Shipping sales order with ID: {} for tenant: {}", salesOrderId, tenantId);

        SalesOrder salesOrder = salesOrderRepository.findByIdAndTenantId(salesOrderId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found with ID: " + salesOrderId));

        // Check if order can be shipped
        if (!SalesOrder.SalesOrderStatus.CONFIRMED.equals(salesOrder.getStatus())) {
            throw new BusinessException("Sales order must be confirmed before shipping");
        }

        // Process each shipped line
        for (ShipSalesOrderRequest.ShipLineRequest lineRequest : request.getLines()) {
            SalesOrderLine line = salesOrderLineRepository.findByIdAndTenantId(lineRequest.getLineId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sales order line not found with ID: " + lineRequest.getLineId()));

            // Post inventory movement
            inventoryPostingService.postMovement(
                    line.getProduct().getId(),
                    salesOrder.getWarehouse().getId(),
                    lineRequest.getLocationId(),
                                         com.inventory.inventory.domain.entity.StockMovement.MovementType.SALES_ORDER,
                    lineRequest.getQuantityShipped(),
                    salesOrder.getOrderNumber(),
                    "SALES_ORDER",
                    salesOrderId,
                    lineRequest.getNotes(),
                    tenantId
            );

            // Update shipped quantity
            line.setQuantityShipped(line.getQuantityShipped().add(lineRequest.getQuantityShipped()));
        }

        // Update order status
        if (isFullyShipped(salesOrder)) {
            salesOrder.setStatus(SalesOrder.SalesOrderStatus.SHIPPED);
        } else {
            salesOrder.setStatus(SalesOrder.SalesOrderStatus.PACKED);
        }

        salesOrderRepository.save(salesOrder);
        log.info("Sales order shipped successfully with ID: {}", salesOrderId);
    }

    @Transactional(readOnly = true)
    public List<SalesOrderResponse> getSalesOrdersByCustomer(UUID customerId, String tenantId) {
        log.debug("Getting sales orders for customer: {} and tenant: {}", customerId, tenantId);

        List<SalesOrder> salesOrders = salesOrderRepository.findByCustomerIdAndTenantId(customerId, tenantId);
        return salesOrders.stream()
                .map(this::mapToSalesOrderResponse)
                .collect(Collectors.toList());
    }


    private SalesOrderLine createSalesOrderLine(CreateSalesOrderLineRequest lineRequest, SalesOrder salesOrder, String tenantId) {
        // Validate product exists
        Product product = productRepository.findByIdAndTenantId(lineRequest.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + lineRequest.getProductId()));

        return SalesOrderLine.builder()
                .salesOrder(salesOrder)
                .product(product)
                .quantity(lineRequest.getQuantity())
                .unitPrice(lineRequest.getUnitPrice())
                .notes(lineRequest.getNotes())
                .tenantId(tenantId)
                .build();
    }

    private BigDecimal calculateTotalAmount(List<SalesOrderLine> lines) {
        return lines.stream()
                .map(line -> line.getUnitPrice().multiply(line.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalQuantity(List<SalesOrderLine> lines) {
        return lines.stream()
                .map(SalesOrderLine::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean canUpdateSalesOrder(SalesOrder salesOrder) {
        return SalesOrder.SalesOrderStatus.DRAFT.equals(salesOrder.getStatus()) ||
               SalesOrder.SalesOrderStatus.CONFIRMED.equals(salesOrder.getStatus());
    }

    private boolean canDeleteSalesOrder(SalesOrder salesOrder) {
        return SalesOrder.SalesOrderStatus.DRAFT.equals(salesOrder.getStatus());
    }

    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // Define valid status transitions
        if ("DRAFT".equals(currentStatus)) {
            return "CONFIRMED".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("CONFIRMED".equals(currentStatus)) {
            return "ALLOCATED".equals(newStatus) || "PICKING".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("ALLOCATED".equals(currentStatus)) {
            return "PICKING".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("PICKING".equals(currentStatus)) {
            return "PICKED".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("PICKED".equals(currentStatus)) {
            return "PACKING".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("PACKING".equals(currentStatus)) {
            return "PACKED".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("PACKED".equals(currentStatus)) {
            return "SHIPPED".equals(newStatus) || "CANCELLED".equals(newStatus);
        } else if ("SHIPPED".equals(currentStatus)) {
            return "DELIVERED".equals(newStatus) || "CANCELLED".equals(newStatus);
        }
        return false;
    }

    private boolean isFullyShipped(SalesOrder salesOrder) {
        List<SalesOrderLine> lines = salesOrderLineRepository.findBySalesOrderId(salesOrder.getId());
        return lines.stream().allMatch(line ->
                line.getQuantityShipped().compareTo(line.getQuantity()) >= 0);
    }

    private void validateCreateSalesOrderRequest(CreateSalesOrderRequest request) {
        if (request.getSoNumber() == null || request.getSoNumber().trim().isEmpty()) {
            throw new BusinessException("SO number is required");
        }
        if (request.getCustomerId() == null) {
            throw new BusinessException("Customer ID is required");
        }
        if (request.getWarehouseId() == null) {
            throw new BusinessException("Warehouse ID is required");
        }
        if (request.getLines() == null || request.getLines().isEmpty()) {
            throw new BusinessException("At least one line item is required");
        }
    }

    private void validateUpdateSalesOrderRequest(UpdateSalesOrderRequest request) {
        if (request.getLines() != null && request.getLines().isEmpty()) {
            throw new BusinessException("Lines cannot be empty");
        }
    }

    private SalesOrderResponse mapToSalesOrderResponse(SalesOrder salesOrder) {
        List<SalesOrderLineResponse> lines = salesOrderLineRepository.findBySalesOrderId(salesOrder.getId())
                .stream()
                .map(this::mapToSalesOrderLineResponse)
                .collect(Collectors.toList());

        // Warehouse in entity is represented by warehouseId (no relation). Guard against nulls elsewhere as well.
        UUID warehouseId = salesOrder.getWarehouseId();
        String warehouseName = null; // Not directly available without join; keep null or enrich upstream

        return SalesOrderResponse.builder()
                .id(salesOrder.getId())
                .orderNumber(salesOrder.getOrderNumber())
                .customerId(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getId() : null)
                .customerName(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getName() : null)
                .warehouseId(warehouseId)
                .warehouseName(warehouseName)
                .orderDate(salesOrder.getOrderDate() != null ? salesOrder.getOrderDate().toLocalDate() : null)
                .expectedShipDate(salesOrder.getExpectedShipDate() != null ? salesOrder.getExpectedShipDate().toLocalDate() : null)
                .status(salesOrder.getStatus() != null ? salesOrder.getStatus().name() : null)
                .totalAmount(salesOrder.getTotalAmount())
                .totalQuantity(salesOrder.getTotalQuantity())
                .notes(salesOrder.getNotes())
                .lines(lines)
                .createdAt(salesOrder.getCreatedAt())
                .updatedAt(salesOrder.getUpdatedAt())
                .build();
    }

    private SalesOrderLineResponse mapToSalesOrderLineResponse(SalesOrderLine line) {
        return SalesOrderLineResponse.builder()
                .id(line.getId())
                .productId(line.getProduct().getId())
                .productName(line.getProduct().getName())
                .productSku(line.getProduct().getSku())
                .quantity(line.getQuantity())
                .quantityShipped(line.getQuantityShipped())
                .unitPrice(line.getUnitPrice())
                .totalPrice(line.getUnitPrice().multiply(line.getQuantity()))
                .notes(line.getNotes())
                .build();
    }

    /**
     * Helper method to convert search parameters to LIKE patterns.
     * Returns null if input is null or empty, otherwise returns lowercase string wrapped with % wildcards.
     */
    private String likeOrNull(String s) {
        return (s == null || s.isBlank()) ? null : "%" + s + "%";
    }
}
