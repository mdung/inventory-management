package com.inventory.inventory.domain.service;

import com.inventory.common.domain.event.EventPublisher;
import com.inventory.common.domain.exception.BusinessException;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.entity.Location;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for handling inventory posting rules and atomic stock operations.
 * Ensures data consistency and proper audit trail for all stock movements.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryPostingService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CostingService costingService;
    private final EventPublisher eventPublisher;

    /**
     * Posts a stock movement and updates stock levels atomically.
     * This is the core method for all inventory transactions.
     */
    @Transactional
    public StockMovement postMovement(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            StockMovement.MovementType movementType,
            BigDecimal quantity,
            String reference,
            String referenceType,
            UUID referenceId,
            String notes,
            String tenantId
    ) {
        log.info("Posting stock movement: {} {} for product {} at warehouse {} location {}", 
                movementType, quantity, productId, warehouseId, locationId);

        // Validate input parameters
        validateMovementParameters(productId, warehouseId, locationId, quantity, movementType);

        // Find or create stock item with row-level locking
        StockItem stockItem = findOrCreateStockItemWithLock(productId, warehouseId, locationId, tenantId);

        // Calculate new quantities
        BigDecimal oldQuantity = stockItem.getQuantity();
        BigDecimal newQuantity = calculateNewQuantity(oldQuantity, quantity, movementType);

        // Validate negative stock policy
        validateNegativeStock(newQuantity, stockItem.getProduct(), movementType);

        // Update stock item
        updateStockItem(stockItem, newQuantity, movementType);

        // Create stock movement record
        StockMovement movement = createStockMovement(
                stockItem, movementType, quantity, oldQuantity, newQuantity,
                reference, referenceType, referenceId, notes, tenantId
        );

        // Save both entities
        stockItemRepository.save(stockItem);
        StockMovement savedMovement = stockMovementRepository.save(movement);

        log.info("Stock movement posted successfully: {} -> {} ({} {})", 
                oldQuantity, newQuantity, movementType, quantity);

        return savedMovement;
    }

    /**
     * Posts multiple stock movements in a single transaction.
     * Useful for operations like receiving multiple items or shipping orders.
     */
    @Transactional
    public List<StockMovement> postMultipleMovements(
            List<StockMovementRequest> requests,
            String tenantId
    ) {
        log.info("Posting {} stock movements", requests.size());

        List<StockMovement> movements = requests.stream()
                .map(request -> postMovement(
                        request.productId(),
                        request.warehouseId(),
                        request.locationId(),
                        request.movementType(),
                        request.quantity(),
                        request.reference(),
                        request.referenceType(),
                        request.referenceId(),
                        request.notes(),
                        tenantId
                ))
                .toList();

        log.info("Successfully posted {} stock movements", movements.size());
        return movements;
    }

    /**
     * Adjusts stock levels without creating a movement record.
     * Used for corrections and adjustments.
     */
    @Transactional
    public void adjustStock(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal adjustmentQuantity,
            String reason,
            String tenantId
    ) {
        log.info("Adjusting stock: {} for product {} at warehouse {} location {}", 
                adjustmentQuantity, productId, warehouseId, locationId);

        StockItem stockItem = findOrCreateStockItemWithLock(productId, warehouseId, locationId, tenantId);
        
        BigDecimal oldQuantity = stockItem.getQuantity();
        BigDecimal newQuantity = oldQuantity.add(adjustmentQuantity);

        if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Stock adjustment would result in negative quantity");
        }

        updateStockItem(stockItem, newQuantity, StockMovement.MovementType.STOCK_ADJUSTMENT_IN);
        
        // Create adjustment movement record
        StockMovement movement = createStockMovement(
                stockItem, StockMovement.MovementType.STOCK_ADJUSTMENT_IN, adjustmentQuantity, oldQuantity, newQuantity,
                "ADJUSTMENT", "ADJUSTMENT", null, reason, tenantId
        );

        stockItemRepository.save(stockItem);
        stockMovementRepository.save(movement);

        log.info("Stock adjusted: {} -> {} ({})", oldQuantity, newQuantity, adjustmentQuantity);
    }

    /**
     * Reserves stock for a specific purpose (e.g., sales order).
     * Creates a reservation record and updates available quantity.
     */
    @Transactional
    public void reserveStock(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            String reservationType,
            UUID reservationId,
            String tenantId
    ) {
        log.info("Reserving stock: {} for product {} at warehouse {} location {}", 
                quantity, productId, warehouseId, locationId);

        StockItem stockItem = findOrCreateStockItemWithLock(productId, warehouseId, locationId, tenantId);
        
        if (stockItem.getAvailableQuantity().compareTo(quantity) < 0) {
            throw new BusinessException("Insufficient available stock for reservation");
        }

        // Update reserved quantity
        BigDecimal newReservedQuantity = stockItem.getReservedQuantity().add(quantity);
        stockItem.setReservedQuantity(newReservedQuantity);

        stockItemRepository.save(stockItem);

        log.info("Stock reserved: {} for {} (reservation: {})", quantity, reservationType, reservationId);
    }

    /**
     * Releases a stock reservation.
     */
    @Transactional
    public void releaseReservation(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            String reservationType,
            UUID reservationId,
            String tenantId
    ) {
        log.info("Releasing reservation: {} for product {} at warehouse {} location {}", 
                quantity, productId, warehouseId, locationId);

        StockItem stockItem = findOrCreateStockItemWithLock(productId, warehouseId, locationId, tenantId);
        
        BigDecimal newReservedQuantity = stockItem.getReservedQuantity().subtract(quantity);
        if (newReservedQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Cannot release more than reserved quantity");
        }

        stockItem.setReservedQuantity(newReservedQuantity);
        stockItemRepository.save(stockItem);

        log.info("Reservation released: {} for {} (reservation: {})", quantity, reservationType, reservationId);
    }

    // Private helper methods

    private void validateMovementParameters(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            BigDecimal quantity,
            StockMovement.MovementType movementType
    ) {
        if (productId == null || warehouseId == null || locationId == null) {
            throw new BusinessException("Product, warehouse, and location IDs are required");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Quantity must be positive");
        }
        if (movementType == null) {
            throw new BusinessException("Movement type is required");
        }
    }

    private StockItem findOrCreateStockItemWithLock(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            String tenantId
    ) {
        // Use repository method with row-level locking
        Optional<StockItem> existingItem = stockItemRepository
                .findByProductIdAndWarehouseIdAndLocationIdAndTenantIdWithLock(
                        productId, warehouseId, locationId, tenantId);

        if (existingItem.isPresent()) {
            return existingItem.get();
        }

        // Create new stock item if it doesn't exist
        Product product = new Product();
        product.setId(productId);
        
        Warehouse warehouse = new Warehouse();
        warehouse.setId(warehouseId);
        
        Location location = new Location();
        location.setId(locationId);
        
        StockItem newItem = StockItem.builder()
                .product(product)
                .warehouse(warehouse)
                .location(location)
                .tenantId(tenantId)
                .quantity(BigDecimal.ZERO)
                .reservedQuantity(BigDecimal.ZERO)
                .availableQuantity(BigDecimal.ZERO)
                .unitCost(BigDecimal.ZERO)
                .lastMovementDate(LocalDateTime.now().toLocalDate())
                .isActive(true)
                .build();

        return newItem;
    }

    private BigDecimal calculateNewQuantity(
            BigDecimal currentQuantity,
            BigDecimal movementQuantity,
            StockMovement.MovementType movementType
    ) {
        if (movementType.isInbound()) {
            return currentQuantity.add(movementQuantity);
        } else if (movementType.isOutbound()) {
            return currentQuantity.subtract(movementQuantity);
        }
        return currentQuantity;
    }

    private void validateNegativeStock(BigDecimal newQuantity, Product product, StockMovement.MovementType movementType) {
        if (newQuantity.compareTo(BigDecimal.ZERO) < 0) {
            if (product.getTrackLots() != null && product.getTrackLots()) {
                log.warn("Negative stock allowed for product: {} (quantity: {})", product.getSku(), newQuantity);
            } else {
                throw new BusinessException("Negative stock not allowed for product: " + product.getSku());
            }
        }
    }

    private void updateStockItem(StockItem stockItem, BigDecimal newQuantity, StockMovement.MovementType movementType) {
        stockItem.setQuantity(newQuantity);
        stockItem.setAvailableQuantity(newQuantity.subtract(stockItem.getReservedQuantity()));
        stockItem.setLastMovementDate(LocalDateTime.now().toLocalDate());

        // Update average cost for receipt movements
        if (movementType.isInbound()) {
            // This will be handled by the CostingService
            costingService.updateAverageCost(stockItem);
        }
    }

    private StockMovement createStockMovement(
            StockItem stockItem,
            StockMovement.MovementType movementType,
            BigDecimal quantity,
            BigDecimal oldQuantity,
            BigDecimal newQuantity,
            String reference,
            String referenceType,
            UUID referenceId,
            String notes,
            String tenantId
    ) {
        Product product = new Product();
        product.setId(stockItem.getProduct().getId());
        
        Warehouse warehouse = new Warehouse();
        warehouse.setId(stockItem.getWarehouse().getId());
        
        Location location = new Location();
        location.setId(stockItem.getLocation().getId());
        
        return StockMovement.builder()
                .product(product)
                .warehouse(warehouse)
                .toLocation(location)
                .movementType(movementType)
                .quantity(quantity)
                .movementDate(LocalDateTime.now())
                .referenceType(referenceType)
                .referenceId(referenceId)
                .notes(notes)
                .tenantId(tenantId)
                .isPosted(true)
                .postedAt(LocalDateTime.now())
                .build();
    }

    // Record for multiple movement requests
    public record StockMovementRequest(
            UUID productId,
            UUID warehouseId,
            UUID locationId,
            StockMovement.MovementType movementType,
            BigDecimal quantity,
            String reference,
            String referenceType,
            UUID referenceId,
            String notes
    ) {}
}
