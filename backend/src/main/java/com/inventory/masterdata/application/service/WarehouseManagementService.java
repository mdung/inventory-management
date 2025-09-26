package com.inventory.masterdata.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.entity.Location;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.masterdata.domain.repository.LocationRepository;
import com.inventory.masterdata.application.dto.CreateWarehouseRequest;
import com.inventory.masterdata.application.dto.UpdateWarehouseRequest;
import com.inventory.masterdata.application.dto.WarehouseResponse;
import com.inventory.masterdata.application.dto.LocationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseManagementService {

    private final WarehouseRepository warehouseRepository;
    private final LocationRepository locationRepository;

    @Transactional(readOnly = true)
    public Page<WarehouseResponse> searchWarehouses(String name, String status, Pageable pageable, String tenantId) {
        log.debug("Searching warehouses with criteria: name={}, status={} for tenant: {}", name, status, tenantId);
        
        Boolean activeOnly = status != null ? "ACTIVE".equals(status) : null;
        Page<Warehouse> warehouses = warehouseRepository.findBySearchCriteria(
                likeOrNull(name), 
                likeOrNull(name), 
                activeOnly, 
                tenantId, 
                pageable
        );
        
        return warehouses.map(this::mapToWarehouseResponse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouseById(UUID warehouseId, String tenantId) {
        log.debug("Getting warehouse by ID: {} for tenant: {}", warehouseId, tenantId);
        
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(warehouseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
        
        return mapToWarehouseResponse(warehouse);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getWarehouseByCode(String code, String tenantId) {
        log.debug("Getting warehouse by code: {} for tenant: {}", code, tenantId);
        
        Warehouse warehouse = warehouseRepository.findByCodeAndTenantId(code, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with code: " + code));
        
        return mapToWarehouseResponse(warehouse);
    }

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request, String tenantId) {
        log.info("Creating new warehouse with code: {} for tenant: {}", request.getCode(), tenantId);
        
        validateCreateWarehouseRequest(request);
        
        // Check if warehouse code already exists
        if (warehouseRepository.existsByCodeAndTenantId(request.getCode(), tenantId)) {
            throw new BusinessException("Warehouse with code '" + request.getCode() + "' already exists");
        }
        
        Warehouse warehouse = Warehouse.builder()
                .code(request.getCode())
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .contactPhone(request.getPhone())
                .contactEmail(request.getEmail())
                .contactPerson(request.getContactPerson())
                .isActive(request.getIsActive())
                .tenantId(tenantId)
                .build();
        
        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse created successfully with ID: {}", savedWarehouse.getId());
        
        return mapToWarehouseResponse(savedWarehouse);
    }

    @Transactional
    public WarehouseResponse updateWarehouse(UUID warehouseId, UpdateWarehouseRequest request, String tenantId) {
        log.info("Updating warehouse with ID: {} for tenant: {}", warehouseId, tenantId);
        
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(warehouseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
        
        validateUpdateWarehouseRequest(request);
        
        // Check if code is being changed and if new code already exists
        if (!warehouse.getCode().equals(request.getCode()) && 
            warehouseRepository.existsByCodeAndTenantId(request.getCode(), tenantId)) {
            throw new BusinessException("Warehouse with code '" + request.getCode() + "' already exists");
        }
        
        // Update fields
        warehouse.setCode(request.getCode());
        warehouse.setName(request.getName());
        warehouse.setDescription(request.getDescription());
        warehouse.setAddress(request.getAddress());
        warehouse.setCity(request.getCity());
        warehouse.setState(request.getState());
        warehouse.setCountry(request.getCountry());
        warehouse.setPostalCode(request.getPostalCode());
        warehouse.setContactPhone(request.getPhone());
        warehouse.setContactEmail(request.getEmail());
        warehouse.setContactPerson(request.getContactPerson());
        warehouse.setIsActive(request.getIsActive());
        
        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        log.info("Warehouse updated successfully with ID: {}", updatedWarehouse.getId());
        
        return mapToWarehouseResponse(updatedWarehouse);
    }

    @Transactional
    public void deleteWarehouse(UUID warehouseId, String tenantId) {
        log.info("Deleting warehouse with ID: {} for tenant: {}", warehouseId, tenantId);
        
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(warehouseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
        
        // Check if warehouse can be deleted (no active stock, orders, etc.)
        if (warehouseRepository.hasActiveStock(warehouseId, tenantId)) {
            throw new BusinessException("Cannot delete warehouse with active stock");
        }
        
        if (warehouseRepository.hasActiveOrders(warehouseId, tenantId)) {
            throw new BusinessException("Cannot delete warehouse with active orders");
        }
        
        // Delete all locations first
        List<Location> locations = locationRepository.findByWarehouseIdAndTenantId(warehouseId, tenantId);
        locationRepository.deleteAll(locations);
        
        warehouseRepository.delete(warehouse);
        log.info("Warehouse deleted successfully with ID: {}", warehouseId);
    }

    @Transactional
    public void updateWarehouseStatus(UUID warehouseId, boolean isActive, String tenantId) {
        log.info("Updating warehouse status to: {} for warehouse ID: {} and tenant: {}", isActive, warehouseId, tenantId);
        
        Warehouse warehouse = warehouseRepository.findByIdAndTenantId(warehouseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
        
        warehouse.setIsActive(isActive);
        warehouseRepository.save(warehouse);
        log.info("Warehouse status updated successfully to: {}", isActive);
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> getActiveWarehouses(String tenantId) {
        log.debug("Getting active warehouses for tenant: {}", tenantId);
        
        List<Warehouse> warehouses = warehouseRepository.findByIsActiveTrueAndTenantId(tenantId);
        return warehouses.stream()
                .map(this::mapToWarehouseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> getWarehouseLocations(UUID warehouseId, String tenantId) {
        log.debug("Getting locations for warehouse ID: {} and tenant: {}", warehouseId, tenantId);
        
        // Verify warehouse exists
        warehouseRepository.findByIdAndTenantId(warehouseId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with ID: " + warehouseId));
        
        List<Location> locations = locationRepository.findByWarehouseIdAndTenantId(warehouseId, tenantId);
        return locations.stream()
                .map(this::mapToLocationResponse)
                .collect(Collectors.toList());
    }

    private void validateCreateWarehouseRequest(CreateWarehouseRequest request) {
        if (request.getCode() == null || request.getCode().trim().isEmpty()) {
            throw new BusinessException("Warehouse code is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BusinessException("Warehouse name is required");
        }
        if (request.getAddress() == null || request.getAddress().trim().isEmpty()) {
            throw new BusinessException("Warehouse address is required");
        }
        if (request.getCity() == null || request.getCity().trim().isEmpty()) {
            throw new BusinessException("Warehouse city is required");
        }
        if (request.getCountry() == null || request.getCountry().trim().isEmpty()) {
            throw new BusinessException("Warehouse country is required");
        }
    }

    private void validateUpdateWarehouseRequest(UpdateWarehouseRequest request) {
        if (request.getCode() == null || request.getCode().trim().isEmpty()) {
            throw new BusinessException("Warehouse code is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BusinessException("Warehouse name is required");
        }
        if (request.getAddress() == null || request.getAddress().trim().isEmpty()) {
            throw new BusinessException("Warehouse address is required");
        }
        if (request.getCity() == null || request.getCity().trim().isEmpty()) {
            throw new BusinessException("Warehouse city is required");
        }
        if (request.getCountry() == null || request.getCountry().trim().isEmpty()) {
            throw new BusinessException("Warehouse country is required");
        }
    }

    private WarehouseResponse mapToWarehouseResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .code(warehouse.getCode())
                .name(warehouse.getName())
                .description(warehouse.getDescription())
                .address(warehouse.getAddress())
                .city(warehouse.getCity())
                .state(warehouse.getState())
                .country(warehouse.getCountry())
                .postalCode(warehouse.getPostalCode())
                .phone(warehouse.getContactPhone())
                .email(warehouse.getContactEmail())
                .contactPerson(warehouse.getContactPerson())
                .isActive(warehouse.getIsActive())
                .createdAt(warehouse.getCreatedAt())
                .updatedAt(warehouse.getUpdatedAt())
                .build();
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

    private LocationResponse mapToLocationResponse(Location location) {
        return LocationResponse.builder()
                .id(location.getId())
                .warehouseId(location.getWarehouse().getId())
                .warehouseName(location.getWarehouse().getName())
                .code(location.getCode())
                .name(location.getName())
                .description(location.getDescription())
                .locationType(location.getLocationType())
                .isActive(location.getIsActive())
                .createdAt(location.getCreatedAt())
                .updatedAt(location.getUpdatedAt())
                .build();
    }
}
