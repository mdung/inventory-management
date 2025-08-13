package com.inventory.inventory.infrastructure.controller;

import com.inventory.inventory.application.dto.*;
import com.inventory.inventory.application.service.StockCountingManagementService;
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
@RequestMapping("/api/v1/stock-counting")
@RequiredArgsConstructor
@Slf4j
public class StockCountingController {

    private final StockCountingManagementService stockCountingManagementService;

    @PostMapping("/cycle-count/initiate")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_WRITE')")
    public ResponseEntity<ApiResponse<CycleCountSessionResponse>> initiateCycleCount(
            @Valid @RequestBody InitiateCycleCountRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Initiating cycle count for warehouse: {} location: {} for tenant: {}", 
                request.getWarehouseId(), request.getLocationId(), tenantId);
        
        CycleCountSessionResponse session = stockCountingManagementService.initiateCycleCount(request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(session, "Cycle count session initiated successfully"));
    }

    @PostMapping("/cycle-count/{sessionId}/record")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_WRITE')")
    public ResponseEntity<ApiResponse<Void>> recordCount(
            @PathVariable UUID sessionId,
            @Valid @RequestBody RecordCountRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Recording count for session: {} product: {} for tenant: {}", 
                sessionId, request.getProductId(), tenantId);
        
        stockCountingManagementService.recordCount(sessionId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Count recorded successfully"));
    }

    @PostMapping("/cycle-count/{sessionId}/complete")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_WRITE')")
    public ResponseEntity<ApiResponse<CycleCountSessionResponse>> completeCycleCount(
            @PathVariable UUID sessionId,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Completing cycle count session: {} for tenant: {}", sessionId, tenantId);
        
        CycleCountSessionResponse session = stockCountingManagementService.completeCycleCount(sessionId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(session, "Cycle count session completed successfully"));
    }

    @GetMapping("/cycle-count/sessions")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_READ')")
    public ResponseEntity<ApiResponse<Page<CycleCountSessionResponse>>> searchCycleCountSessions(
            @ModelAttribute CycleCountSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching cycle count sessions with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<CycleCountSessionResponse> sessions = stockCountingManagementService.searchCycleCountSessions(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(sessions, "Cycle count sessions retrieved successfully"));
    }

    @GetMapping("/cycle-count/sessions/{sessionId}")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_READ')")
    public ResponseEntity<ApiResponse<CycleCountSessionResponse>> getCycleCountSessionById(
            @PathVariable UUID sessionId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting cycle count session by ID: {} for tenant: {}", sessionId, tenantId);
        
        CycleCountSessionResponse session = stockCountingManagementService.getCycleCountSessionById(sessionId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(session, "Cycle count session retrieved successfully"));
    }

    @GetMapping("/cycle-count/sessions/{sessionId}/variances")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_READ')")
    public ResponseEntity<ApiResponse<List<CountVarianceResponse>>> getCountVariances(
            @PathVariable UUID sessionId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting count variances for session: {} and tenant: {}", sessionId, tenantId);
        
        List<CountVarianceResponse> variances = stockCountingManagementService.getCountVariances(sessionId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(variances, "Count variances retrieved successfully"));
    }

    @GetMapping("/accuracy/trends")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_READ')")
    public ResponseEntity<ApiResponse<List<CountAccuracyResponse>>> analyzeAccuracyTrends(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Analyzing accuracy trends for tenant: {}", tenantId);
        
        List<CountAccuracyResponse> accuracyData = stockCountingManagementService.analyzeAccuracyTrends(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(accuracyData, "Accuracy trends analyzed successfully"));
    }

    @GetMapping("/schedule")
    @PreAuthorize("hasAuthority('STOCK_COUNTING_READ')")
    public ResponseEntity<ApiResponse<List<CycleCountScheduleResponse>>> generateCycleCountSchedule(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Generating cycle count schedule for tenant: {}", tenantId);
        
        List<CycleCountScheduleResponse> schedule = stockCountingManagementService.generateCycleCountSchedule(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(schedule, "Cycle count schedule generated successfully"));
    }
}
