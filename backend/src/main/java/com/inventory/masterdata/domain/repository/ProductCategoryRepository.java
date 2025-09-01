package com.inventory.masterdata.domain.repository;

import com.inventory.masterdata.domain.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategory, UUID> {

    Optional<ProductCategory> findByIdAndTenantId(UUID id, String tenantId);

    boolean existsByNameAndTenantId(String name, String tenantId);

    List<ProductCategory> findByParentCategoryIdAndTenantId(UUID parentCategoryId, String tenantId);

    List<ProductCategory> findByParentCategoryIsNullAndTenantId(String tenantId);
}
