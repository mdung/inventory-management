package com.inventory.common.infrastructure.controller;

import com.inventory.common.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Configuration management.
 * Provides endpoints for system configuration, settings, and preferences.
 */
@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Configuration", description = "Configuration management endpoints")
public class ConfigurationController {

    /**
     * Get system configuration for a tenant
     */
    @GetMapping("/{tenantId}")
    @PreAuthorize("hasAuthority('CONFIG_READ')")
    @Operation(summary = "Get system config", description = "Retrieve system configuration for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemConfig(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Configuration category")
            @RequestParam(required = false) String category,
            
            HttpServletRequest request) {
        
        log.info("Getting system configuration for tenant: {} category: {}", tenantId, category);
        
        // Mock configuration data - in production, this would come from a service
        Map<String, Object> config = Map.of(
                "tenantId", tenantId,
                "lastUpdated", LocalDateTime.now(),
                "categories", Map.of(
                        "general", Map.of(
                                "companyName", "Inventory Management Corp",
                                "timezone", "UTC",
                                "dateFormat", "yyyy-MM-dd",
                                "currency", "USD"
                        ),
                        "inventory", Map.of(
                            "defaultWarehouse", "Main Warehouse",
                            "lowStockThreshold", 10,
                            "reorderPointBuffer", 5,
                            "cycleCountFrequency", "weekly"
                        ),
                        "notifications", Map.of(
                            "emailEnabled", true,
                            "smsEnabled", false,
                            "pushEnabled", true,
                            "quietHours", Map.of(
                                "enabled", false,
                                "startTime", "22:00",
                                "endTime", "08:00"
                            )
                        )
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(config, "System configuration retrieved successfully"));
    }

    /**
     * Update system configuration
     */
    @PutMapping("/{tenantId}")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE')")
    @Operation(summary = "Update system config", description = "Update system configuration for a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateSystemConfig(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Configuration updates")
            @Valid @RequestBody Map<String, Object> configUpdates,
            
            HttpServletRequest request) {
        
        log.info("Updating system configuration for tenant: {} with updates: {}", tenantId, configUpdates);
        
        // Mock update - in production, this would be handled by a service
        Map<String, Object> updatedConfig = Map.of(
                "tenantId", tenantId,
                "lastUpdated", LocalDateTime.now(),
                "updatedBy", "admin@company.com",
                "changes", configUpdates,
                "status", "UPDATED"
        );
        
        return ResponseEntity.ok(ApiResponse.success(updatedConfig, "System configuration updated successfully"));
    }

    /**
     * Get configuration by category
     */
    @GetMapping("/{tenantId}/category/{category}")
    @PreAuthorize("hasAuthority('CONFIG_READ')")
    @Operation(summary = "Get config by category", description = "Retrieve configuration for a specific category")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getConfigByCategory(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Configuration category")
            @PathVariable String category,
            
            HttpServletRequest request) {
        
        log.info("Getting configuration for tenant: {} category: {}", tenantId, category);
        
        // Mock category-specific configuration - in production, this would come from a service
        Map<String, Object> categoryConfig = switch (category.toLowerCase()) {
            case "inventory" -> Map.of(
                    "defaultWarehouse", "Main Warehouse",
                    "lowStockThreshold", 10,
                    "reorderPointBuffer", 5,
                    "cycleCountFrequency", "weekly",
                    "autoReorderEnabled", true,
                    "safetyStockPercentage", 20
            );
            case "notifications" -> Map.of(
                    "emailEnabled", true,
                    "smsEnabled", false,
                    "pushEnabled", true,
                    "quietHours", Map.of(
                            "enabled", false,
                            "startTime", "22:00",
                            "endTime", "08:00"
                    ),
                    "alertThresholds", Map.of(
                            "critical", 5,
                            "warning", 15,
                            "info", 50
                    )
            );
            case "security" -> Map.of(
                    "sessionTimeout", 3600,
                    "maxLoginAttempts", 5,
                    "passwordPolicy", Map.of(
                            "minLength", 8,
                            "requireUppercase", true,
                            "requireLowercase", true,
                            "requireNumbers", true,
                            "requireSpecialChars", true
                    ),
                    "mfaEnabled", true
            );
            default -> Map.of("error", "Unknown category: " + category);
        };
        
        return ResponseEntity.ok(ApiResponse.success(categoryConfig, "Category configuration retrieved successfully"));
    }

    /**
     * Update configuration by category
     */
    @PutMapping("/{tenantId}/category/{category}")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE')")
    @Operation(summary = "Update config by category", description = "Update configuration for a specific category")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateConfigByCategory(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Configuration category")
            @PathVariable String category,
            
            @Parameter(description = "Category configuration updates")
            @Valid @RequestBody Map<String, Object> categoryUpdates,
            
            HttpServletRequest request) {
        
        log.info("Updating configuration for tenant: {} category: {} with updates: {}", 
                tenantId, category, categoryUpdates);
        
        // Mock update - in production, this would be handled by a service
        Map<String, Object> updateResult = Map.of(
                "tenantId", tenantId,
                "category", category,
                "lastUpdated", LocalDateTime.now(),
                "updatedBy", "admin@company.com",
                "changes", categoryUpdates,
                "status", "UPDATED"
        );
        
        return ResponseEntity.ok(ApiResponse.success(updateResult, "Category configuration updated successfully"));
    }

    /**
     * Get user preferences
     */
    @GetMapping("/{tenantId}/user/{userId}/preferences")
    @PreAuthorize("hasAuthority('CONFIG_READ') or #userId == authentication.principal.id")
    @Operation(summary = "Get user preferences", description = "Retrieve user-specific preferences")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserPreferences(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            HttpServletRequest request) {
        
        log.info("Getting user preferences for user: {} in tenant: {}", userId, tenantId);
        
        // Mock user preferences - in production, this would come from a service
        Map<String, Object> preferences = Map.of(
                "userId", userId.toString(),
                "tenantId", tenantId,
                "lastUpdated", LocalDateTime.now(),
                "preferences", Map.of(
                        "ui", Map.of(
                                "theme", "light",
                                "language", "en",
                                "timezone", "UTC",
                                "dateFormat", "MM/dd/yyyy"
                        ),
                        "notifications", Map.of(
                                "email", true,
                                "push", true,
                                "sms", false,
                                "frequency", "immediate"
                        ),
                        "dashboard", Map.of(
                                "defaultView", "inventory",
                                "refreshInterval", 30,
                                "showCharts", true,
                                "showAlerts", true
                        )
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(preferences, "User preferences retrieved successfully"));
    }

    /**
     * Update user preferences
     */
    @PutMapping("/{tenantId}/user/{userId}/preferences")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE') or #userId == authentication.principal.id")
    @Operation(summary = "Update user preferences", description = "Update user-specific preferences")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUserPreferences(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "User ID")
            @PathVariable UUID userId,
            
            @Parameter(description = "Updated preferences")
            @Valid @RequestBody Map<String, Object> preferenceUpdates,
            
            HttpServletRequest request) {
        
        log.info("Updating user preferences for user: {} in tenant: {}", userId, tenantId);
        
        // Mock update - in production, this would be handled by a service
        Map<String, Object> updateResult = Map.of(
                "userId", userId.toString(),
                "tenantId", tenantId,
                "lastUpdated", LocalDateTime.now(),
                "updatedBy", "user@company.com",
                "changes", preferenceUpdates,
                "status", "UPDATED"
        );
        
        return ResponseEntity.ok(ApiResponse.success(updateResult, "User preferences updated successfully"));
    }

    /**
     * Get configuration templates
     */
    @GetMapping("/templates")
    @PreAuthorize("hasAuthority('CONFIG_READ')")
    @Operation(summary = "Get config templates", description = "Retrieve available configuration templates")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getConfigTemplates(
            @Parameter(description = "Template type")
            @RequestParam(required = false) String type,
            
            @Parameter(description = "Industry")
            @RequestParam(required = false) String industry,
            
            HttpServletRequest request) {
        
        log.info("Getting configuration templates with type: {} industry: {}", type, industry);
        
        // Mock configuration templates - in production, this would come from a service
        List<Map<String, Object>> templates = List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "name", "Manufacturing Standard",
                        "type", "MANUFACTURING",
                        "industry", "MANUFACTURING",
                        "description", "Standard configuration for manufacturing companies",
                        "version", "1.0",
                        "createdAt", LocalDateTime.now().minusDays(30)
                ),
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "name", "Retail Standard",
                        "type", "RETAIL",
                        "industry", "RETAIL",
                        "description", "Standard configuration for retail companies",
                        "version", "1.0",
                        "createdAt", LocalDateTime.now().minusDays(45)
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(templates, "Configuration templates retrieved successfully"));
    }

    /**
     * Apply configuration template
     */
    @PostMapping("/{tenantId}/apply-template/{templateId}")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE')")
    @Operation(summary = "Apply config template", description = "Apply a configuration template to a tenant")
    public ResponseEntity<ApiResponse<Map<String, Object>>> applyConfigTemplate(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Template ID")
            @PathVariable String templateId,
            
            @Parameter(description = "Template application options")
            @RequestBody(required = false) Map<String, Object> options,
            
            HttpServletRequest request) {
        
        log.info("Applying configuration template: {} to tenant: {}", templateId, tenantId);
        
        // Mock template application - in production, this would be handled by a service
        Map<String, Object> applicationResult = Map.of(
                "templateId", templateId,
                "tenantId", tenantId,
                "appliedAt", LocalDateTime.now(),
                "appliedBy", "admin@company.com",
                "status", "APPLIED",
                "changesApplied", List.of(
                        "inventory settings",
                        "notification preferences",
                        "security policies"
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(applicationResult, "Configuration template applied successfully"));
    }

    /**
     * Export configuration
     */
    @GetMapping("/{tenantId}/export")
    @PreAuthorize("hasAuthority('CONFIG_EXPORT')")
    @Operation(summary = "Export configuration", description = "Export tenant configuration in various formats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exportConfiguration(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Export format")
            @RequestParam(defaultValue = "JSON") String format,
            
            @Parameter(description = "Include sensitive data")
            @RequestParam(defaultValue = "false") boolean includeSensitive,
            
            HttpServletRequest request) {
        
        log.info("Exporting configuration for tenant: {} in format: {} includeSensitive: {}", 
                tenantId, format, includeSensitive);
        
        // Mock export - in production, this would generate actual export files
        Map<String, Object> exportResult = Map.of(
                "tenantId", tenantId,
                "format", format,
                "exportedAt", LocalDateTime.now(),
                "exportedBy", "admin@company.com",
                "fileSize", "45KB",
                "downloadUrl", "/api/v1/config/downloads/" + UUID.randomUUID().toString(),
                "expiresAt", LocalDateTime.now().plusHours(24)
        );
        
        return ResponseEntity.ok(ApiResponse.success(exportResult, "Configuration exported successfully"));
    }

    /**
     * Import configuration
     */
    @PostMapping("/{tenantId}/import")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE')")
    @Operation(summary = "Import configuration", description = "Import configuration from external source")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importConfiguration(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Import options")
            @Valid @RequestBody Map<String, Object> importOptions,
            
            HttpServletRequest request) {
        
        log.info("Importing configuration for tenant: {} with options: {}", tenantId, importOptions);
        
        // Mock import - in production, this would process actual import files
        Map<String, Object> importResult = Map.of(
                "tenantId", tenantId,
                "importedAt", LocalDateTime.now(),
                "importedBy", "admin@company.com",
                "status", "IMPORTED",
            "recordsImported", 150,
            "recordsSkipped", 5,
            "errors", List.of()
        );
        
        return ResponseEntity.ok(ApiResponse.success(importResult, "Configuration imported successfully"));
    }

    /**
     * Validate configuration
     */
    @PostMapping("/{tenantId}/validate")
    @PreAuthorize("hasAuthority('CONFIG_READ')")
    @Operation(summary = "Validate configuration", description = "Validate tenant configuration for errors")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateConfiguration(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            HttpServletRequest request) {
        
        log.info("Validating configuration for tenant: {}", tenantId);
        
        // Mock validation - in production, this would perform actual validation
        Map<String, Object> validationResult = Map.of(
                "tenantId", tenantId,
                "validatedAt", LocalDateTime.now(),
                "status", "VALID",
                "errors", List.of(),
                "warnings", List.of(
                        "Low stock threshold is set below recommended value",
                        "Session timeout is longer than security best practices"
                ),
                "recommendations", List.of(
                        "Consider enabling MFA for enhanced security",
                        "Review notification frequency settings"
                )
        );
        
        return ResponseEntity.ok(ApiResponse.success(validationResult, "Configuration validation completed"));
    }

    /**
     * Reset configuration to defaults
     */
    @PostMapping("/{tenantId}/reset")
    @PreAuthorize("hasAuthority('CONFIG_UPDATE')")
    @Operation(summary = "Reset configuration", description = "Reset tenant configuration to default values")
    public ResponseEntity<ApiResponse<Map<String, Object>>> resetConfiguration(
            @Parameter(description = "Tenant ID")
            @PathVariable String tenantId,
            
            @Parameter(description = "Reset options")
            @RequestBody(required = false) Map<String, Object> resetOptions,
            
            HttpServletRequest request) {
        
        log.info("Resetting configuration for tenant: {}", tenantId);
        
        // Mock reset - in production, this would reset actual configuration
        Map<String, Object> resetResult = Map.of(
                "tenantId", tenantId,
                "resetAt", LocalDateTime.now(),
                "resetBy", "admin@company.com",
                "status", "RESET",
                "categoriesReset", List.of(
                        "inventory",
                        "notifications",
                        "security",
                        "ui"
                ),
                "backupCreated", true,
                "backupId", UUID.randomUUID().toString()
        );
        
        return ResponseEntity.ok(ApiResponse.success(resetResult, "Configuration reset to defaults successfully"));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check configuration service health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> healthStatus = Map.of(
                "status", "UP",
                "service", "Configuration Service",
                "timestamp", LocalDateTime.now(),
                "activeTenants", 25
        );
        
        return ResponseEntity.ok(ApiResponse.success(healthStatus, "Configuration service is healthy"));
    }
}


