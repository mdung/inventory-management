package com.inventory.masterdata.infrastructure.controller;

import com.inventory.masterdata.application.dto.CreateCustomerRequest;
import com.inventory.masterdata.application.dto.UpdateCustomerRequest;
import com.inventory.masterdata.application.dto.CustomerResponse;
import com.inventory.masterdata.application.service.CustomerManagementService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
public class CustomerController {

    private final CustomerManagementService customerManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('CUSTOMER_READ')")
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> searchCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching customers with criteria: name={}, status={} for tenant: {}", name, status, tenantId);
        
        Page<CustomerResponse> customers = customerManagementService.searchCustomers(name, status, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(customers, "Customers retrieved successfully"));
    }

    @GetMapping("/{customerId}")
    @PreAuthorize("hasAuthority('CUSTOMER_READ')")
    public ResponseEntity<ApiResponse<CustomerResponse>> getCustomerById(
            @PathVariable UUID customerId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting customer by ID: {} for tenant: {}", customerId, tenantId);
        
        CustomerResponse customer = customerManagementService.getCustomerById(customerId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(customer, "Customer retrieved successfully"));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAuthority('CUSTOMER_READ')")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> getActiveCustomers(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting active customers for tenant: {}", tenantId);
        
        List<CustomerResponse> customers = customerManagementService.getActiveCustomers(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(customers, "Active customers retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CUSTOMER_CREATE')")
    public ResponseEntity<ApiResponse<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating new customer with name: {} for tenant: {}", request.getName(), tenantId);
        
        CustomerResponse customer = customerManagementService.createCustomer(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(customer, "Customer created successfully"));
    }

    @PutMapping("/{customerId}")
    @PreAuthorize("hasAuthority('CUSTOMER_UPDATE')")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Updating customer with ID: {} for tenant: {}", customerId, tenantId);
        
        CustomerResponse customer = customerManagementService.updateCustomer(customerId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(customer, "Customer updated successfully"));
    }

    @DeleteMapping("/{customerId}")
    @PreAuthorize("hasAuthority('CUSTOMER_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(
            @PathVariable UUID customerId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting customer with ID: {} for tenant: {}", customerId, tenantId);
        
        customerManagementService.deleteCustomer(customerId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Customer deleted successfully"));
    }
}









