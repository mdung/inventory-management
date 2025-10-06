package com.inventory.masterdata.domain.repository;

import com.inventory.masterdata.domain.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByIdAndTenantId(UUID id, String tenantId);

    boolean existsByNameAndTenantId(String name, String tenantId);
    
    boolean existsByCodeAndTenantId(String code, String tenantId);
    
    List<Customer> findByIsActiveTrueAndTenantId(String tenantId);
    
    @Query("""
           SELECT c FROM Customer c
           WHERE (:name IS NULL OR LOWER(c.name) LIKE LOWER(:name) OR LOWER(c.code) LIKE LOWER(:name))
             AND (:isActive IS NULL OR c.isActive = :isActive)
             AND c.tenantId = :tenantId
           """)
    Page<Customer> findBySearchCriteria(
            @Param("name") String name,
            @Param("name") String name2, // Duplicate parameter for OR condition
            @Param("isActive") Boolean isActive,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );
}
