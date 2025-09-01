package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.service.AdvancedBusinessAlgorithmsService;
import com.inventory.common.infrastructure.service.PerformanceOptimizationService;
import com.inventory.common.infrastructure.service.ComplexWorkflowService;
import com.inventory.common.infrastructure.service.ServerSentEventsService;
import com.inventory.common.infrastructure.service.CollaborativeFeaturesService;
import com.inventory.common.infrastructure.service.RealTimeDashboardService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/enhanced")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Enhanced Real-time Features", description = "APIs for advanced business algorithms, performance optimization, and complex workflows")
public class EnhancedRealTimeFeaturesController {
    
    private final AdvancedBusinessAlgorithmsService algorithmsService;
    private final PerformanceOptimizationService performanceService;
    private final ComplexWorkflowService workflowService;
    private final ServerSentEventsService sseService;
    private final CollaborativeFeaturesService collaborativeService;
    private final RealTimeDashboardService dashboardService;
    
    // ==================== ADVANCED BUSINESS ALGORITHMS ====================
    
    /**
     * Calculate optimal safety stock using advanced algorithms
     */
    @PostMapping("/algorithms/safety-stock")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Calculate optimal safety stock", description = "Calculate optimal safety stock using advanced statistical methods")
    public ResponseEntity<ApiResponse<Map<String, Object>>> calculateSafetyStock(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Safety stock calculation request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            String productId = (String) request.get("productId");
            Integer historicalPeriods = (Integer) request.get("historicalPeriods");
            Double serviceLevel = (Double) request.get("serviceLevel");
            
            if (productId == null || historicalPeriods == null || serviceLevel == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            Map<String, Object> result = algorithmsService.calculateOptimalSafetyStock(
                    tenantId, productId, historicalPeriods, serviceLevel);
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "safety-stock-calculated", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Safety stock calculated successfully"));
        } catch (Exception e) {
            log.error("Safety stock calculation failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Calculation failed: " + e.getMessage()));
        }
    }
    
    /**
     * Forecast demand using multiple algorithms
     */
    @PostMapping("/algorithms/demand-forecast")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Demand forecasting", description = "Forecast demand using multiple advanced algorithms")
    public ResponseEntity<ApiResponse<Map<String, Object>>> forecastDemand(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Demand forecasting request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            String productId = (String) request.get("productId");
            Integer forecastPeriods = (Integer) request.get("forecastPeriods");
            String algorithm = (String) request.get("algorithm");
            
            if (productId == null || forecastPeriods == null || algorithm == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            Map<String, Object> result = algorithmsService.forecastDemand(
                    tenantId, productId, forecastPeriods, algorithm);
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "demand-forecast-completed", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Demand forecast completed successfully"));
        } catch (Exception e) {
            log.error("Demand forecasting failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Forecasting failed: " + e.getMessage()));
        }
    }
    
    /**
     * Optimize costs using advanced algorithms
     */
    @PostMapping("/algorithms/cost-optimization")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Cost optimization", description = "Optimize costs using advanced algorithms")
    public ResponseEntity<ApiResponse<Map<String, Object>>> optimizeCosts(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Cost optimization request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> constraints = (Map<String, Object>) request.get("constraints");
            
            if (constraints == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing constraints"));
            }
            
            Map<String, Object> result = algorithmsService.optimizeCosts(tenantId, constraints);
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "cost-optimization-completed", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Cost optimization completed successfully"));
        } catch (Exception e) {
            log.error("Cost optimization failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Optimization failed: " + e.getMessage()));
        }
    }
    
    /**
     * Optimize supply chain using network analysis
     */
    @PostMapping("/algorithms/supply-chain-optimization")
    @PreAuthorize("hasAuthority('INVENTORY_WRITE')")
    @Operation(summary = "Supply chain optimization", description = "Optimize supply chain using network analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> optimizeSupplyChain(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Supply chain optimization request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> networkData = (Map<String, Object>) request.get("networkData");
            
            if (networkData == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing network data"));
            }
            
            Map<String, Object> result = algorithmsService.optimizeSupplyChain(tenantId, networkData);
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "supply-chain-optimization-completed", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Supply chain optimization completed successfully"));
        } catch (Exception e) {
            log.error("Supply chain optimization failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Optimization failed: " + e.getMessage()));
        }
    }
    
    // ==================== PERFORMANCE OPTIMIZATION ====================
    
    /**
     * Get performance statistics
     */
    @GetMapping("/performance/stats")
    @PreAuthorize("hasAuthority('SYSTEM_READ')")
    @Operation(summary = "Get performance statistics", description = "Get comprehensive performance statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPerformanceStats(HttpServletRequest request) {
        try {
            Map<String, Object> stats = performanceService.getPerformanceStats();
            return ResponseEntity.ok(ApiResponse.success(stats, "Performance statistics retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get performance stats: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get performance stats: " + e.getMessage()));
        }
    }
    
    /**
     * Get query performance analysis
     */
    @GetMapping("/performance/query-analysis")
    @PreAuthorize("hasAuthority('SYSTEM_READ')")
    @Operation(summary = "Get query performance analysis", description = "Get detailed query performance analysis")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getQueryPerformanceAnalysis(HttpServletRequest request) {
        try {
            Map<String, Object> analysis = performanceService.getQueryPerformanceAnalysis();
            return ResponseEntity.ok(ApiResponse.success(analysis, "Query performance analysis retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get query performance analysis: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get query performance analysis: " + e.getMessage()));
        }
    }
    
    /**
     * Analyze query performance
     */
    @PostMapping("/performance/analyze-query")
    @PreAuthorize("hasAuthority('SYSTEM_READ')")
    @Operation(summary = "Analyze query performance", description = "Analyze performance of a specific query")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analyzeQueryPerformance(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            String queryId = (String) request.get("queryId");
            Long executionTime = Long.valueOf(request.get("executionTime").toString());
            
            if (queryId == null || executionTime == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            Map<String, Object> analysis = performanceService.analyzeQueryPerformance(queryId, executionTime);
            return ResponseEntity.ok(ApiResponse.success(analysis, "Query performance analyzed successfully"));
        } catch (Exception e) {
            log.error("Query performance analysis failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Analysis failed: " + e.getMessage()));
        }
    }
    
    /**
     * Optimize connection pool
     */
    @PostMapping("/performance/optimize-connection-pool")
    @PreAuthorize("hasAuthority('SYSTEM_WRITE')")
    @Operation(summary = "Optimize connection pool", description = "Get connection pool optimization recommendations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> optimizeConnectionPool(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Integer currentConnections = (Integer) request.get("currentConnections");
            Integer maxConnections = (Integer) request.get("maxConnections");
            Double utilizationRate = (Double) request.get("utilizationRate");
            
            if (currentConnections == null || maxConnections == null || utilizationRate == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            Map<String, Object> optimization = performanceService.optimizeConnectionPool(
                    currentConnections, maxConnections, utilizationRate);
            
            return ResponseEntity.ok(ApiResponse.success(optimization, "Connection pool optimization completed successfully"));
        } catch (Exception e) {
            log.error("Connection pool optimization failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Optimization failed: " + e.getMessage()));
        }
    }
    
    /**
     * Optimize memory usage
     */
    @PostMapping("/performance/optimize-memory")
    @PreAuthorize("hasAuthority('SYSTEM_WRITE')")
    @Operation(summary = "Optimize memory usage", description = "Get memory usage optimization recommendations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> optimizeMemoryUsage(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        try {
            Long currentMemoryUsage = Long.valueOf(request.get("currentMemoryUsage").toString());
            Long maxMemory = Long.valueOf(request.get("maxMemory").toString());
            Double gcFrequency = (Double) request.get("gcFrequency");
            
            if (currentMemoryUsage == null || maxMemory == null || gcFrequency == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            Map<String, Object> optimization = performanceService.optimizeMemoryUsage(
                    currentMemoryUsage, maxMemory, gcFrequency);
            
            return ResponseEntity.ok(ApiResponse.success(optimization, "Memory usage optimization completed successfully"));
        } catch (Exception e) {
            log.error("Memory usage optimization failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Optimization failed: " + e.getMessage()));
        }
    }
    
    // ==================== COMPLEX WORKFLOWS ====================
    
    /**
     * Start a new workflow
     */
    @PostMapping("/workflows/start")
    @PreAuthorize("hasAuthority('WORKFLOW_WRITE')")
    @Operation(summary = "Start workflow", description = "Start a new workflow instance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> startWorkflow(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Workflow start request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            String templateId = (String) request.get("templateId");
            @SuppressWarnings("unchecked")
            Map<String, Object> context = (Map<String, Object>) request.get("context");
            
            if (templateId == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing template ID"));
            }
            
            ComplexWorkflowService.WorkflowInstance instance = workflowService.startWorkflow(
                    templateId, tenantId, userId, context != null ? context : new HashMap<>());
            
            // Convert to map for response
            Map<String, Object> result = new HashMap<>();
            result.put("workflowId", instance.getId());
            result.put("status", instance.getStatus());
            result.put("currentStep", instance.getCurrentStepId());
            result.put("startedAt", instance.getStartedAt());
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "workflow-started", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, "Workflow started successfully"));
        } catch (Exception e) {
            log.error("Workflow start failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Workflow start failed: " + e.getMessage()));
        }
    }
    
    /**
     * Execute a workflow step
     */
    @PostMapping("/workflows/execute-step")
    @PreAuthorize("hasAuthority('WORKFLOW_WRITE')")
    @Operation(summary = "Execute workflow step", description = "Execute a specific step in a workflow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> executeWorkflowStep(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String tenantId = httpRequest.getHeader("X-Tenant-ID");
        String userId = httpRequest.getHeader("X-User-ID");
        
        log.info("Workflow step execution request for tenant: {} by user: {}", tenantId, userId);
        
        try {
            String workflowId = (String) request.get("workflowId");
            String stepId = (String) request.get("stepId");
            @SuppressWarnings("unchecked")
            Map<String, Object> stepData = (Map<String, Object>) request.get("stepData");
            
            if (workflowId == null || stepId == null) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Missing required parameters"));
            }
            
            boolean success = workflowService.executeStep(workflowId, stepId, userId, stepData);
            
            Map<String, Object> result = new HashMap<>();
            result.put("workflowId", workflowId);
            result.put("stepId", stepId);
            result.put("success", success);
            result.put("executedBy", userId);
            result.put("executedAt", java.time.LocalDateTime.now());
            
            // Send real-time update
            sseService.sendToTenant(tenantId, "workflow-step-executed", result);
            
            return ResponseEntity.ok(ApiResponse.success(result, 
                    success ? "Workflow step executed successfully" : "Workflow step execution pending"));
        } catch (Exception e) {
            log.error("Workflow step execution failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Step execution failed: " + e.getMessage()));
        }
    }
    
    /**
     * Get workflow status
     */
    @GetMapping("/workflows/{workflowId}/status")
    @PreAuthorize("hasAuthority('WORKFLOW_READ')")
    @Operation(summary = "Get workflow status", description = "Get current status of a workflow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWorkflowStatus(
            @PathVariable String workflowId,
            HttpServletRequest request) {
        
        try {
            Map<String, Object> status = workflowService.getWorkflowStatus(workflowId);
            return ResponseEntity.ok(ApiResponse.success(status, "Workflow status retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get workflow status: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get workflow status: " + e.getMessage()));
        }
    }
    
    /**
     * Get workflow history
     */
    @GetMapping("/workflows/{workflowId}/history")
    @PreAuthorize("hasAuthority('WORKFLOW_READ')")
    @Operation(summary = "Get workflow history", description = "Get complete history of a workflow")
    public ResponseEntity<ApiResponse<List<ComplexWorkflowService.WorkflowHistory>>> getWorkflowHistory(
            @PathVariable String workflowId,
            HttpServletRequest request) {
        
        try {
            List<ComplexWorkflowService.WorkflowHistory> history = workflowService.getWorkflowHistory(workflowId);
            return ResponseEntity.ok(ApiResponse.success(history, "Workflow history retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get workflow history: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get workflow history: " + e.getMessage()));
        }
    }
    
    /**
     * Get active workflows for tenant
     */
    @GetMapping("/workflows/active")
    @PreAuthorize("hasAuthority('WORKFLOW_READ')")
    @Operation(summary = "Get active workflows", description = "Get all active workflows for the current tenant")
    public ResponseEntity<ApiResponse<List<ComplexWorkflowService.WorkflowInstance>>> getActiveWorkflows(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        
        try {
            List<ComplexWorkflowService.WorkflowInstance> workflows = workflowService.getActiveWorkflows(tenantId);
            return ResponseEntity.ok(ApiResponse.success(workflows, "Active workflows retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get active workflows: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get active workflows: " + e.getMessage()));
        }
    }
    
    /**
     * Get workflow templates
     */
    @GetMapping("/workflows/templates")
    @PreAuthorize("hasAuthority('WORKFLOW_READ')")
    @Operation(summary = "Get workflow templates", description = "Get available workflow templates for the current tenant")
    public ResponseEntity<ApiResponse<List<ComplexWorkflowService.WorkflowTemplate>>> getWorkflowTemplates(
            HttpServletRequest request) {
        
        String tenantId = request.getHeader("X-Tenant-ID");
        
        try {
            List<ComplexWorkflowService.WorkflowTemplate> templates = workflowService.getWorkflowTemplates(tenantId);
            return ResponseEntity.ok(ApiResponse.success(templates, "Workflow templates retrieved successfully"));
        } catch (Exception e) {
            log.error("Failed to get workflow templates: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to get workflow templates: " + e.getMessage()));
        }
    }
    
    // ==================== INTEGRATED REAL-TIME FEATURES ====================
    
    /**
     * Subscribe to enhanced real-time events
     */
    @GetMapping(value = "/realtime/events/{tenantId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('REALTIME_READ')")
    @Operation(summary = "Subscribe to enhanced real-time events", description = "Subscribe to comprehensive real-time events")
    public SseEmitter subscribeToEnhancedEvents(
            @PathVariable String tenantId,
            HttpServletRequest request) {
        
        log.info("Enhanced real-time subscription request for tenant: {}", tenantId);
        
        try {
            SseEmitter emitter = sseService.createTenantEmitter(tenantId);
            
            // Send initial connection confirmation
            sseService.sendToTenant(tenantId, "connection-established", Map.of(
                    "message", "Enhanced real-time connection established",
                    "timestamp", java.time.LocalDateTime.now(),
                    "features", List.of("algorithms", "performance", "workflows", "collaboration", "dashboard")
            ));
            
            return emitter;
        } catch (Exception e) {
            log.error("Failed to create enhanced real-time emitter: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create real-time connection", e);
        }
    }
    
    /**
     * Health check for enhanced features
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Health check for all enhanced real-time features")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck(HttpServletRequest request) {
        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "HEALTHY");
            health.put("timestamp", java.time.LocalDateTime.now());
            health.put("features", Map.of(
                    "algorithms", "ACTIVE",
                    "performance", "ACTIVE",
                    "workflows", "ACTIVE",
                    "realtime", "ACTIVE",
                    "collaboration", "ACTIVE"
            ));
            health.put("version", "2.0.0");
            
            return ResponseEntity.ok(ApiResponse.success(health, "Enhanced features are healthy"));
        } catch (Exception e) {
            log.error("Health check failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Health check failed: " + e.getMessage()));
        }
    }
    
    /**
     * Initialize enhanced features
     */
    @PostMapping("/initialize")
    @PreAuthorize("hasAuthority('SYSTEM_WRITE')")
    @Operation(summary = "Initialize enhanced features", description = "Initialize all enhanced features and services")
    public ResponseEntity<ApiResponse<Map<String, Object>>> initializeEnhancedFeatures(HttpServletRequest request) {
        try {
            // Initialize workflow templates
            workflowService.initializeDefaultTemplates();
            
            // Start performance monitoring
            performanceService.startPerformanceMonitoring();
            
            Map<String, Object> result = Map.of(
                    "message", "Enhanced features initialized successfully",
                    "timestamp", java.time.LocalDateTime.now(),
                    "initialized", List.of("workflow-templates", "performance-monitoring")
            );
            
            return ResponseEntity.ok(ApiResponse.success(result, "Enhanced features initialized successfully"));
        } catch (Exception e) {
            log.error("Failed to initialize enhanced features: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(ApiResponse.error("Initialization failed: " + e.getMessage()));
        }
    }
}


