package com.inventory.inventory.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.entity.StockReservation;
import com.inventory.inventory.domain.entity.StockMovement.MovementType;
import com.inventory.inventory.domain.enums.StockStatus;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.inventory.domain.repository.StockReservationRepository;
import com.inventory.inventory.domain.service.InventoryPostingService;
import com.inventory.inventory.domain.service.StockReservationService;
import com.inventory.inventory.application.dto.*;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.entity.Location;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.masterdata.domain.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryManagementService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockReservationRepository stockReservationRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final LocationRepository locationRepository;
    private final InventoryPostingService inventoryPostingService;
    private final StockReservationService stockReservationService;

    @Transactional(readOnly = true)
    public Page<StockItemResponse> searchStockItems(StockItemSearchRequest searchRequest, Pageable pageable, String tenantId) {
        log.debug("Searching stock items with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<StockItem> stockItems = stockItemRepository.findBySearchCriteria(
                searchRequest.getProductId(),
                searchRequest.getWarehouseId(),
                searchRequest.getLocationId(),
                searchRequest.getStatus(),
                searchRequest.getLowStock(),
                tenantId,
                pageable
        );
        
        return stockItems.map(this::mapToStockItemResponse);
    }

    @Transactional(readOnly = true)
    public StockItemResponse getStockItemById(UUID stockItemId, String tenantId) {
        log.debug("Getting stock item by ID: {} for tenant: {}", stockItemId, tenantId);
        
        StockItem stockItem = stockItemRepository.findByIdAndTenantId(stockItemId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock item not found with ID: " + stockItemId));
        
        return mapToStockItemResponse(stockItem);
    }

    @Transactional(readOnly = true)
    public StockItemResponse getStockItemByProductAndLocation(UUID productId, UUID warehouseId, UUID locationId, String tenantId) {
        log.debug("Getting stock item for product: {}, warehouse: {}, location: {} for tenant: {}", 
                productId, warehouseId, locationId, tenantId);
        
        StockItem stockItem = stockItemRepository.findByProductIdAndWarehouseIdAndLocationIdAndTenantId(
                productId, warehouseId, locationId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock item not found"));
        
        return mapToStockItemResponse(stockItem);
    }

    @Transactional
    public StockMovementResponse postStockMovement(CreateStockMovementRequest request, String tenantId) {
        log.info("Posting stock movement: {} {} for product {} at warehouse {} location {}",
                request.getMovementType(), request.getQuantity(), request.getProductId(), 
                request.getWarehouseId(), request.getLocationId());
        
        // Validate entities exist
        Product product = productRepository.findByIdAndTenantId(request.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));
        
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        Location location = locationRepository.findByIdAndTenantId(request.getLocationId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with ID: " + request.getLocationId()));
        
        // Post the movement
        StockMovement movement = inventoryPostingService.postMovement(
                request.getProductId(),
                request.getWarehouseId(),
                request.getLocationId(),
                request.getMovementType(),
                request.getQuantity(),
                request.getReference(),
                request.getReferenceType(),
                request.getReferenceId(),
                request.getNotes(),
                tenantId
        );
        
        return mapToStockMovementResponse(movement);
    }

    @Transactional
    public StockMovementResponse adjustStock(AdjustStockRequest request, String tenantId) {
        log.info("Adjusting stock: {} for product {} at warehouse {} location {}",
                request.getQuantity(), request.getProductId(), request.getWarehouseId(), request.getLocationId());
        
        // Validate entities exist
        productRepository.findByIdAndTenantId(request.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));
        
        warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        locationRepository.findByIdAndTenantId(request.getLocationId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with ID: " + request.getLocationId()));
        
        // Determine movement type based on quantity
        MovementType movementType = request.getQuantity().compareTo(BigDecimal.ZERO) > 0 ? 
                MovementType.STOCK_ADJUSTMENT_IN : MovementType.STOCK_ADJUSTMENT_OUT;
        
        // Post the adjustment
        StockMovement movement = inventoryPostingService.postMovement(
                request.getProductId(),
                request.getWarehouseId(),
                request.getLocationId(),
                movementType,
                request.getQuantity().abs(),
                "STOCK_ADJUSTMENT",
                "ADJUSTMENT",
                null,
                request.getReason(),
                tenantId
        );
        
        return mapToStockMovementResponse(movement);
    }

    @Transactional
    public StockReservationResponse reserveStock(CreateStockReservationRequest request, String tenantId) {
        log.info("Creating stock reservation: {} for product {} at warehouse {} location {}",
                request.getQuantity(), request.getProductId(), request.getWarehouseId(), request.getLocationId());
        
        // Validate entities exist
        productRepository.findByIdAndTenantId(request.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));
        
        warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        locationRepository.findByIdAndTenantId(request.getLocationId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with ID: " + request.getLocationId()));
        
        // Create the reservation
        StockReservation reservation = stockReservationService.createReservation(
                request.getProductId(),
                request.getWarehouseId(),
                request.getLocationId(),
                request.getQuantity(),
                request.getReservationType(),
                request.getReferenceId(),
                request.getReferenceType(),
                request.getExpiryDate(),
                request.getNotes(),
                tenantId
        );
        
        return mapToStockReservationResponse(reservation);
    }

    @Transactional
    public void releaseStockReservation(UUID reservationId, String tenantId) {
        log.info("Releasing stock reservation: {} for tenant: {}", reservationId, tenantId);
        
        stockReservationService.releaseReservation(reservationId, tenantId);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> getStockMovements(StockMovementSearchRequest searchRequest, Pageable pageable, String tenantId) {
        log.debug("Searching stock movements with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<StockMovement> movements = stockMovementRepository.findBySearchCriteria(
                searchRequest.getProductId(),
                searchRequest.getWarehouseId(),
                searchRequest.getLocationId(),
                searchRequest.getMovementType() != null ? com.inventory.inventory.domain.enums.MovementType.valueOf(searchRequest.getMovementType()) : null,
                searchRequest.getDateFrom(),
                searchRequest.getDateTo(),
                searchRequest.getReferenceType(),
                searchRequest.getReferenceId(),
                tenantId,
                pageable
        );
        
        return movements.map(this::mapToStockMovementResponse);
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse getInventorySummary(String tenantId) {
        log.debug("Getting inventory summary for tenant: {}", tenantId);
        
        long totalProducts = stockItemRepository.countByTenantId(tenantId);
        long activeProducts = stockItemRepository.countByIsActiveAndTenantId(true, tenantId);
        long lowStockProducts = stockItemRepository.countLowStockProducts(tenantId);
        
        BigDecimal totalValue = stockItemRepository.calculateTotalInventoryValue(tenantId);
        
        return InventorySummaryResponse.builder()
                .totalProducts(totalProducts)
                .activeProducts(activeProducts)
                .lowStockProducts(lowStockProducts)
                .totalInventoryValue(totalValue)
                .build();
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> getLowStockItems(String tenantId) {
        log.debug("Getting low stock items for tenant: {}", tenantId);
        
        List<StockItem> stockItems = stockItemRepository.findLowStockItems(tenantId);
        return stockItems.stream()
                .map(this::mapToStockItemResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> getStockItemsByProduct(UUID productId, String tenantId) {
        log.debug("Getting stock items for product: {} and tenant: {}", productId, tenantId);
        
        List<StockItem> stockItems = stockItemRepository.findByProductIdAndTenantId(productId, tenantId);
        return stockItems.stream()
                .map(this::mapToStockItemResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> getStockItemsByWarehouse(UUID warehouseId, String tenantId) {
        log.debug("Getting stock items for warehouse: {} and tenant: {}", warehouseId, tenantId);
        
        List<StockItem> stockItems = stockItemRepository.findByWarehouseIdAndTenantId(warehouseId, tenantId);
        return stockItems.stream()
                .map(this::mapToStockItemResponse)
                .collect(Collectors.toList());
    }

    private StockItemResponse mapToStockItemResponse(StockItem stockItem) {
        return StockItemResponse.builder()
                .id(stockItem.getId())
                .productId(stockItem.getProduct().getId())
                .productName(stockItem.getProduct() != null ? stockItem.getProduct().getName() : null)
                .productSku(stockItem.getProduct() != null ? stockItem.getProduct().getSku() : null)
                .warehouseId(stockItem.getWarehouse().getId())
                .warehouseName(stockItem.getWarehouse() != null ? stockItem.getWarehouse().getName() : null)
                .locationId(stockItem.getLocation() != null ? stockItem.getLocation().getId() : null)
                .locationName(stockItem.getLocation() != null ? stockItem.getLocation().getName() : null)
                .quantityOnHand(stockItem.getQuantity())
                .quantityReserved(stockItem.getReservedQuantity())
                .availableQuantity(stockItem.getAvailableQuantity())
                .status(stockItem.isActive() ? "ACTIVE" : "INACTIVE")
                .lastMovementDate(stockItem.getLastMovementDate() != null ? stockItem.getLastMovementDate().atStartOfDay() : null)
                .createdAt(stockItem.getCreatedAt())
                .updatedAt(stockItem.getUpdatedAt())
                .build();
    }

    private StockMovementResponse mapToStockMovementResponse(StockMovement movement) {
        return StockMovementResponse.builder()
                .id(movement.getId())
                .productId(movement.getProductId())
                .warehouseId(movement.getWarehouseId())
                .locationId(movement.getLocationId())
                .movementType(com.inventory.inventory.domain.enums.MovementType.valueOf(movement.getMovementType().name()))
                .quantity(movement.getQuantity())
                .quantityBefore(movement.getQuantityBefore())
                .quantityAfter(movement.getQuantityAfter())
                .reference(movement.getReference())
                .referenceType(movement.getReferenceType())
                .referenceId(movement.getReferenceId())
                .notes(movement.getNotes())
                .movementDate(movement.getMovementDate())
                .createdAt(movement.getCreatedAt())
                .build();
    }

    private StockReservationResponse mapToStockReservationResponse(StockReservation reservation) {
        return StockReservationResponse.builder()
                .id(reservation.getId())
                .productId(reservation.getProduct().getId())
                .warehouseId(reservation.getWarehouse().getId())
                .locationId(reservation.getLocation().getId())
                .quantity(reservation.getQuantity())
                .reservationType(com.inventory.inventory.domain.enums.ReservationType.valueOf(reservation.getReservationType()))
                .referenceId(reservation.getReferenceId())
                .referenceType(reservation.getReferenceType())
                .expiryDate(reservation.getExpiryDate())
                .status(com.inventory.inventory.domain.enums.ReservationStatus.valueOf(reservation.getStatus().name()))
                .notes(reservation.getNotes())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
