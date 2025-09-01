package com.inventory.inventory.domain.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.entity.StockMovement.MovementType;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service responsible for managing cycle counting and stocktake operations.
 * Handles inventory accuracy verification and discrepancy resolution.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CycleCountService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryPostingService inventoryPostingService;

    /**
     * Initiates a cycle count for a specific location.
     */
    @Transactional
    public CycleCountSession initiateCycleCount(
            UUID warehouseId,
            UUID locationId,
            String countType,
            String reason,
            String tenantId
    ) {
        log.info("Initiating cycle count for warehouse: {} location: {} type: {}", 
                warehouseId, locationId, countType);

        // Find all stock items at the location
        List<StockItem> stockItems = stockItemRepository
                .findByLocationIdAndTenantId(locationId, tenantId);

        // Create cycle count session
        CycleCountSession session = new CycleCountSession(
                UUID.randomUUID(),
                warehouseId,
                locationId,
                countType,
                reason,
                LocalDateTime.now(),
                null,
                "IN_PROGRESS",
                stockItems.size(),
                0,
                tenantId
        );

        log.info("Cycle count session initiated: {} items to count", stockItems.size());

        return session;
    }

    /**
     * Records a count for a specific stock item.
     */
    @Transactional
    public CountResult recordCount(
            UUID stockItemId,
            BigDecimal countedQuantity,
            String notes,
            String countedBy,
            String tenantId
    ) {
        log.info("Recording count for stock item: {} - counted: {}", stockItemId, countedQuantity);

        StockItem stockItem = stockItemRepository.findById(stockItemId)
                .orElseThrow(() -> new BusinessException("Stock item not found: " + stockItemId));

        // Validate tenant
        if (!stockItem.getTenantId().equals(tenantId)) {
            throw new BusinessException("Stock item does not belong to tenant: " + tenantId);
        }

        // Calculate variance
        BigDecimal expectedQuantity = stockItem.getQuantity();
        BigDecimal variance = countedQuantity.subtract(expectedQuantity);
        BigDecimal variancePercentage = expectedQuantity.compareTo(BigDecimal.ZERO) > 0 ?
                variance.divide(expectedQuantity, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO;

        // Determine variance category
        String varianceCategory = categorizeVariance(variancePercentage);

        CountResult result = new CountResult(
                stockItemId,
                expectedQuantity,
                countedQuantity,
                variance,
                variancePercentage,
                varianceCategory,
                notes,
                countedBy,
                LocalDateTime.now()
        );

        log.info("Count recorded: expected: {}, counted: {}, variance: {} ({}%)", 
                expectedQuantity, countedQuantity, variance, variancePercentage);

        return result;
    }

    /**
     * Completes a cycle count session and processes variances.
     */
    @Transactional
    public CycleCountSummary completeCycleCount(
            UUID sessionId,
            List<CountResult> countResults,
            String completedBy,
            String tenantId
    ) {
        log.info("Completing cycle count session: {} with {} results", sessionId, countResults.size());

        // Process variances and create adjustments
        List<CountResult> variances = countResults.stream()
                .filter(result -> result.variance().compareTo(BigDecimal.ZERO) != 0)
                .toList();

        for (CountResult variance : variances) {
            processVariance(variance, completedBy, tenantId);
        }

        // Calculate summary statistics
        CycleCountSummary summary = calculateSummary(countResults);

        log.info("Cycle count completed: {} variances processed, accuracy: {}%", 
                variances.size(), summary.accuracyPercentage());

        return summary;
    }

    /**
     * Processes a variance by creating an adjustment movement.
     */
    @Transactional
    public void processVariance(CountResult countResult, String processedBy, String tenantId) {
        log.info("Processing variance for stock item: {} - variance: {}", 
                countResult.stockItemId(), countResult.variance());

        StockItem stockItem = stockItemRepository.findById(countResult.stockItemId())
                .orElseThrow(() -> new BusinessException("Stock item not found: " + countResult.stockItemId()));

        // Create adjustment movement
        MovementType adjustmentType = countResult.variance().compareTo(BigDecimal.ZERO) > 0 ?
                MovementType.STOCK_ADJUSTMENT_IN : MovementType.STOCK_ADJUSTMENT_OUT;

        BigDecimal adjustmentQuantity = countResult.variance().abs();

        inventoryPostingService.postMovement(
                stockItem.getProduct().getId(),
                stockItem.getWarehouse().getId(),
                stockItem.getLocation().getId(),
                adjustmentType,
                adjustmentQuantity,
                "CYCLE_COUNT_ADJUSTMENT",
                "CYCLE_COUNT",
                countResult.stockItemId(),
                String.format("Cycle count adjustment: expected %s, counted %s, variance %s", 
                        countResult.expectedQuantity(), countResult.countedQuantity(), countResult.variance()),
                tenantId
        );

        log.info("Variance processed: {} adjustment created for quantity: {}", 
                adjustmentType, adjustmentQuantity);
    }

    /**
     * Initiates a full stocktake for a warehouse.
     */
    @Transactional
    public StocktakeSession initiateStocktake(
            UUID warehouseId,
            String reason,
            String tenantId
    ) {
        log.info("Initiating stocktake for warehouse: {}", warehouseId);

        // Find all stock items in the warehouse
        List<StockItem> stockItems = stockItemRepository
                .findByWarehouseIdAndTenantId(warehouseId, tenantId);

        // Create stocktake session
        StocktakeSession session = new StocktakeSession(
                UUID.randomUUID(),
                warehouseId,
                reason,
                LocalDateTime.now(),
                null,
                "IN_PROGRESS",
                stockItems.size(),
                0,
                tenantId
        );

        log.info("Stocktake session initiated: {} items to count", stockItems.size());

        return session;
    }

    /**
     * Generates cycle count schedule based on ABC analysis.
     */
    public List<CycleCountSchedule> generateCycleCountSchedule(String tenantId) {
        log.info("Generating cycle count schedule for tenant: {}", tenantId);

        // Get all active stock items
        List<StockItem> stockItems = stockItemRepository
                .findByStatusAndTenantId("ACTIVE", tenantId);

        // Perform ABC analysis
        List<CycleCountSchedule> schedule = stockItems.stream()
                .map(item -> createScheduleItem(item))
                .toList();

        log.info("Cycle count schedule generated: {} items scheduled", schedule.size());

        return schedule;
    }

    /**
     * Analyzes count accuracy trends over time.
     */
    public AccuracyAnalysis analyzeAccuracyTrends(
            UUID warehouseId,
            UUID locationId,
            LocalDate startDate,
            LocalDate endDate,
            String tenantId
    ) {
        log.info("Analyzing accuracy trends for warehouse: {} location: {} from {} to {}", 
                warehouseId, locationId, startDate, endDate);

        // Get historical count data
        List<StockMovement> countMovements = stockMovementRepository
                .findByProductAndLocationInDateRange(
                        null, warehouseId, locationId,
                        startDate.atStartOfDay(), endDate.atTime(23, 59, 59),
                        tenantId
                );

        // Calculate accuracy metrics
        BigDecimal totalVariance = countMovements.stream()
                .filter(m -> m.getMovementType().name().contains("ADJUSTMENT"))
                .map(StockMovement::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpected = countMovements.stream()
                .filter(m -> m.getMovementType().name().contains("ADJUSTMENT"))
                .map(m -> m.getQuantity())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal accuracyPercentage = totalExpected.compareTo(BigDecimal.ZERO) > 0 ?
                BigDecimal.valueOf(100).subtract(
                        totalVariance.divide(totalExpected, 4, BigDecimal.ROUND_HALF_UP)
                                .multiply(BigDecimal.valueOf(100))
                ) : BigDecimal.valueOf(100);

        AccuracyAnalysis analysis = new AccuracyAnalysis(
                startDate,
                endDate,
                totalExpected,
                totalVariance,
                accuracyPercentage,
                countMovements.size()
        );

        log.info("Accuracy analysis completed: {}% accuracy over {} movements", 
                accuracyPercentage, countMovements.size());

        return analysis;
    }

    // Private helper methods

    private String categorizeVariance(BigDecimal variancePercentage) {
        BigDecimal absVariance = variancePercentage.abs();
        
        if (absVariance.compareTo(BigDecimal.valueOf(5)) <= 0) {
            return "MINOR";
        } else if (absVariance.compareTo(BigDecimal.valueOf(15)) <= 0) {
            return "MODERATE";
        } else {
            return "MAJOR";
        }
    }

    private CycleCountSummary calculateSummary(List<CountResult> countResults) {
        int totalItems = countResults.size();
        int itemsWithVariance = (int) countResults.stream()
                .filter(result -> result.variance().compareTo(BigDecimal.ZERO) != 0)
                .count();

        BigDecimal totalVariance = countResults.stream()
                .map(CountResult::variance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpected = countResults.stream()
                .map(CountResult::expectedQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal accuracyPercentage = totalExpected.compareTo(BigDecimal.ZERO) > 0 ?
                BigDecimal.valueOf(100).subtract(
                        totalVariance.abs().divide(totalExpected, 4, BigDecimal.ROUND_HALF_UP)
                                .multiply(BigDecimal.valueOf(100))
                ) : BigDecimal.valueOf(100);

        return new CycleCountSummary(
                totalItems,
                itemsWithVariance,
                totalVariance,
                accuracyPercentage,
                LocalDateTime.now()
        );
    }

    private CycleCountSchedule createScheduleItem(StockItem stockItem) {
        // Simple scheduling logic - in production this would be more sophisticated
        String frequency = "MONTHLY"; // Default frequency
        
        // Could be based on:
        // - Product value (ABC analysis)
        // - Movement frequency
        // - Historical accuracy
        // - Business criticality
        
        return new CycleCountSchedule(
                stockItem.getId(),
                stockItem.getProduct().getSku(),
                stockItem.getWarehouse().getName(),
                stockItem.getLocation().getName(),
                frequency,
                LocalDate.now().plusDays(30) // Next count date
        );
    }

    // Record classes for data transfer

    public record CycleCountSession(
            UUID id,
            UUID warehouseId,
            UUID locationId,
            String countType,
            String reason,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            String status,
            int totalItems,
            int countedItems,
            String tenantId
    ) {}

    public record CountResult(
            UUID stockItemId,
            BigDecimal expectedQuantity,
            BigDecimal countedQuantity,
            BigDecimal variance,
            BigDecimal variancePercentage,
            String varianceCategory,
            String notes,
            String countedBy,
            LocalDateTime countedAt
    ) {}

    public record CycleCountSummary(
            int totalItems,
            int itemsWithVariance,
            BigDecimal totalVariance,
            BigDecimal accuracyPercentage,
            LocalDateTime completedAt
    ) {}

    public record StocktakeSession(
            UUID id,
            UUID warehouseId,
            String reason,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            String status,
            int totalItems,
            int countedItems,
            String tenantId
    ) {}

    public record CycleCountSchedule(
            UUID stockItemId,
            String productSku,
            String warehouseName,
            String locationName,
            String frequency,
            LocalDate nextCountDate
    ) {}

    public record AccuracyAnalysis(
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal totalExpected,
            BigDecimal totalVariance,
            BigDecimal accuracyPercentage,
            int movementCount
    ) {}
}
