package com.inventory.masterdata.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.masterdata.domain.entity.Customer;
import com.inventory.masterdata.domain.repository.CustomerRepository;
import com.inventory.masterdata.application.dto.CreateCustomerRequest;
import com.inventory.masterdata.application.dto.UpdateCustomerRequest;
import com.inventory.masterdata.application.dto.CustomerResponse;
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
public class CustomerManagementService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchCustomers(String name, String status, Pageable pageable, String tenantId) {
        log.debug("Searching customers with criteria: name={}, status={} for tenant: {}", name, status, tenantId);
        
        Boolean activeOnly = status != null ? "ACTIVE".equals(status) : null;
        Page<Customer> customers = customerRepository.findBySearchCriteria(
                likeOrNull(name), 
                likeOrNull(name), 
                activeOnly, 
                tenantId, 
                pageable
        );
        
        return customers.map(this::mapToCustomerResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(UUID customerId, String tenantId) {
        log.debug("Getting customer by ID: {} for tenant: {}", customerId, tenantId);
        
        Customer customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        
        return mapToCustomerResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getActiveCustomers(String tenantId) {
        log.debug("Getting active customers for tenant: {}", tenantId);
        
        List<Customer> customers = customerRepository.findByIsActiveTrueAndTenantId(tenantId);
        return customers.stream()
                .map(this::mapToCustomerResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request, String tenantId) {
        log.info("Creating new customer with code: {} for tenant: {}", request.getCode(), tenantId);
        
        // Check if customer code already exists
        if (customerRepository.existsByCodeAndTenantId(request.getCode(), tenantId)) {
            throw new BusinessException("Customer with code '" + request.getCode() + "' already exists");
        }
        
        Customer customer = Customer.builder()
                .code(request.getCode())
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .contactPerson(request.getContactPerson())
                .status(request.getStatus())
                .isActive(request.getIsActive())
                .tenantId(tenantId)
                .build();
        
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with ID: {}", savedCustomer.getId());
        
        return mapToCustomerResponse(savedCustomer);
    }

    @Transactional
    public CustomerResponse updateCustomer(UUID customerId, UpdateCustomerRequest request, String tenantId) {
        log.info("Updating customer with ID: {} for tenant: {}", customerId, tenantId);
        
        Customer customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        
        // Check if new code conflicts with existing customer
        if (!customer.getCode().equals(request.getCode()) && 
            customerRepository.existsByCodeAndTenantId(request.getCode(), tenantId)) {
            throw new BusinessException("Customer with code '" + request.getCode() + "' already exists");
        }
        
        customer.setCode(request.getCode());
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setCountry(request.getCountry());
        customer.setPostalCode(request.getPostalCode());
        customer.setContactPerson(request.getContactPerson());
        customer.setStatus(request.getStatus());
        customer.setIsActive(request.getIsActive());
        
        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer updated successfully with ID: {}", updatedCustomer.getId());
        
        return mapToCustomerResponse(updatedCustomer);
    }

    @Transactional
    public void deleteCustomer(UUID customerId, String tenantId) {
        log.info("Deleting customer with ID: {} for tenant: {}", customerId, tenantId);
        
        Customer customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        
        customerRepository.delete(customer);
        log.info("Customer deleted successfully with ID: {}", customerId);
    }

    private CustomerResponse mapToCustomerResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .code(customer.getCode())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .city(customer.getCity())
                .state(customer.getState())
                .country(customer.getCountry())
                .postalCode(customer.getPostalCode())
                .contactPerson(customer.getContactPerson())
                .status(customer.getStatus())
                .isActive(customer.getIsActive())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    private static String likeOrNull(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return "%" + s.trim().toLowerCase() + "%";
    }
}









