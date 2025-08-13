package com.inventory.inventory.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.inventory.domain.entity.StockItem;
import com.inventory.inventory.domain.entity.StockMovement;
import com.inventory.inventory.domain.repository.StockItemRepository;
import com.inventory.inventory.domain.repository.StockMovementRepository;
import com.inventory.inventory.domain.service.InventoryPostingService;
import com.inventory.inventory.domain.service.CycleCountService;
import com.inventory.inventory.application.dto.*;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.entity.Location;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.masterdata.domain.repository.LocationRepository;
import com.inventory.inventory.domain.enums.MovementType;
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
public class StockCountingManagementService {

    private final StockItemRepository stockItemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final LocationRepository locationRepository;
    private final InventoryPostingService inventoryPostingService;
    private final CycleCountService cycleCountService;

    @Transactional
    public CycleCountSessionResponse initiateCycleCount(InitiateCycleCountRequest request, String tenantId) {
        log.info("Initiating cycle count for warehouse: {} location: {} for tenant: {}", 
                request.getWarehouseId(), request.getLocationId(), tenantId);
        
        // Validate entities exist
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        Location location = locationRepository.findByIdAndTenantId(request.getLocationId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with ID: " + request.getLocationId()));
        
        // Initiate cycle count
        CycleCountSession session = cycleCountService.initiateCycleCount(
                request.getWarehouseId(),
                request.getLocationId(),
                request.getCountType(),
                request.getReason(),
                tenantId
        );
        
        return mapToCycleCountSessionResponse(session);
    }

    @Transactional
    public void recordCount(UUID sessionId, RecordCountRequest request, String tenantId) {
        log.info("Recording count for session: {} product: {} for tenant: {}", 
                sessionId, request.getProductId(), tenantId);
        
        // Validate product exists
        productRepository.findByIdAndTenantId(request.getProductId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + request.getProductId()));
        
        // Record the count
        cycleCountService.recordCount(
                sessionId,
                request.getProductId(),
                request.getCountedQuantity(),
                request.getNotes(),
                tenantId
        );
    }

    @Transactional
    public CycleCountSessionResponse completeCycleCount(UUID sessionId, String tenantId) {
        log.info("Completing cycle count session: {} for tenant: {}", sessionId, tenantId);
        
        // Complete the cycle count
        CycleCountSession session = cycleCountService.completeCycleCount(sessionId, tenantId);
        
        // Process variances and create adjustments
        processVariances(session, tenantId);
        
        return mapToCycleCountSessionResponse(session);
    }

    @Transactional
    public StocktakeSessionResponse initiateStocktake(InitiateStocktakeRequest request, String tenantId) {
        log.info("Initiating stocktake for warehouse: {} for tenant: {}", request.getWarehouseId(), tenantId);
        
        // Validate warehouse exists
        warehouseRepository.findByIdAndTenantId(request.getWarehouseId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + request.getWarehouseId()));
        
        // Initiate stocktake
        StocktakeSession session = cycleCountService.initiateStocktake(
                request.getWarehouseId(),
                request.getReason(),
                tenantId
        );
        
        return mapToStocktakeSessionResponse(session);
    }

    @Transactional(readOnly = true)
    public Page<CycleCountSessionResponse> searchCycleCountSessions(CycleCountSearchRequest searchRequest, Pageable pageable, String tenantId) {
        log.debug("Searching cycle count sessions with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<CycleCountSession> sessions = cycleCountService.searchSessions(
                searchRequest.getWarehouseId(),
                searchRequest.getLocationId(),
                searchRequest.getStatus(),
                searchRequest.getDateFrom(),
                searchRequest.getDateTo(),
                tenantId,
                pageable
        );
        
        return sessions.map(this::mapToCycleCountSessionResponse);
    }

    @Transactional(readOnly = true)
    public CycleCountSessionResponse getCycleCountSessionById(UUID sessionId, String tenantId) {
        log.debug("Getting cycle count session by ID: {} for tenant: {}", sessionId, tenantId);
        
        CycleCountSession session = cycleCountService.getSessionById(sessionId, tenantId);
        
        return mapToCycleCountSessionResponse(session);
    }

    @Transactional(readOnly = true)
    public List<CountVarianceResponse> getCountVariances(UUID sessionId, String tenantId) {
        log.debug("Getting count variances for session: {} and tenant: {}", sessionId, tenantId);
        
        List<CountVariance> variances = cycleCountService.getVariances(sessionId, tenantId);
        
        return variances.stream()
                .map(this::mapToCountVarianceResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CountAccuracyResponse> analyzeAccuracyTrends(String tenantId) {
        log.debug("Analyzing accuracy trends for tenant: {}", tenantId);
        
        List<CountAccuracy> accuracyData = cycleCountService.analyzeAccuracyTrends(tenantId);
        
        return accuracyData.stream()
                .map(this::mapToCountAccuracyResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CycleCountScheduleResponse> generateCycleCountSchedule(String tenantId) {
        log.debug("Generating cycle count schedule for tenant: {}", tenantId);
        
        List<CycleCountSchedule> schedule = cycleCountService.generateCycleCountSchedule(tenantId);
        
        return schedule.stream()
                .map(this::mapToCycleCountScheduleResponse)
                .collect(Collectors.toList());
    }

    private void processVariances(CycleCountSession session, String tenantId) {
        List<CountVariance> variances = cycleCountService.getVariances(session.getId(), tenantId);
        
        for (CountVariance variance : variances) {
            if (variance.getVarianceQuantity().compareTo(BigDecimal.ZERO) != 0) {
                // Create stock adjustment
                inventoryPostingService.postMovement(
                        variance.getProductId(),
                        session.getWarehouseId(),
                        session.getLocationId(),
                        variance.getVarianceQuantity().compareTo(BigDecimal.ZERO) > 0 ? 
                                MovementType.ADJUSTMENT_POSITIVE : MovementType.ADJUSTMENT_NEGATIVE,
                        variance.getVarianceQuantity().abs(),
                        "CYCLE_COUNT",
                        "CYCLE_COUNT",
                        session.getId(),
                        "Cycle count variance adjustment",
                        tenantId
                );
            }
        }
    }

    private CycleCountSessionResponse mapToCycleCountSessionResponse(CycleCountSession session) {
        return CycleCountSessionResponse.builder()
                .id(session.getId())
                .warehouseId(session.getWarehouseId())
                .locationId(session.getLocationId())
                .countType(session.getCountType())
                .reason(session.getReason())
                .status(session.getStatus())
                .startDate(session.getStartDate())
                .completedDate(session.getCompletedDate())
                .totalItems(session.getTotalItems())
                .countedItems(session.getCountedItems())
                .createdAt(session.getCreatedAt())
                .build();
    }

    private StocktakeSessionResponse mapToStocktakeSessionResponse(StocktakeSession session) {
        return StocktakeSessionResponse.builder()
                .id(session.getId())
                .warehouseId(session.getWarehouseId())
                .reason(session.getReason())
                .status(session.getStatus())
                .startDate(session.getStartDate())
                .completedDate(session.getCompletedDate())
                .totalItems(session.getTotalItems())
                .countedItems(session.getCountedItems())
                .createdAt(session.getCreatedAt())
                .build();
    }

    private CountVarianceResponse mapToCountVarianceResponse(CountVariance variance) {
        return CountVarianceResponse.builder()
                .id(variance.getId())
                .productId(variance.getProductId())
                .productName(variance.getProductName())
                .productSku(variance.getProductSku())
                .expectedQuantity(variance.getExpectedQuantity())
                .countedQuantity(variance.getCountedQuantity())
                .varianceQuantity(variance.getVarianceQuantity())
                .variancePercentage(variance.getVariancePercentage())
                .notes(variance.getNotes())
                .build();
    }

    private CountAccuracyResponse mapToCountAccuracyResponse(CountAccuracy accuracy) {
        return CountAccuracyResponse.builder()
                .warehouseId(accuracy.getWarehouseId())
                .warehouseName(accuracy.getWarehouseName())
                .locationId(accuracy.getLocationId())
                .locationName(accuracy.getLocationName())
                .accuracyPercentage(accuracy.getAccuracyPercentage())
                .totalCounts(accuracy.getTotalCounts())
                .accurateCounts(accuracy.getAccurateCounts())
                .period(accuracy.getPeriod())
                .build();
    }

    private CycleCountScheduleResponse mapToCycleCountScheduleResponse(CycleCountSchedule schedule) {
        return CycleCountScheduleResponse.builder()
                .warehouseId(schedule.getWarehouseId())
                .warehouseName(schedule.getWarehouseName())
                .locationId(schedule.getLocationId())
                .locationName(schedule.getLocationName())
                .frequency(schedule.getFrequency())
                .lastCountDate(schedule.getLastCountDate())
                .nextCountDate(schedule.getNextCountDate())
                .priority(schedule.getPriority())
                .build();
    }
}
