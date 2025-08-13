package com.inventory.auth.infrastructure.repository;

import com.inventory.auth.domain.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    @Query("SELECT p FROM Permission p WHERE p.tenantId = :tenantId AND p.code = :code AND p.deletedAt IS NULL")
    Optional<Permission> findByTenantIdAndCode(@Param("tenantId") String tenantId, @Param("code") String code);

    @Query("SELECT p FROM Permission p WHERE p.tenantId = :tenantId AND p.deletedAt IS NULL")
    List<Permission> findByTenantId(@Param("tenantId") String tenantId);

    @Query("SELECT p FROM Permission p WHERE p.tenantId = :tenantId AND p.module = :module AND p.deletedAt IS NULL")
    List<Permission> findByTenantIdAndModule(@Param("tenantId") String tenantId, @Param("module") String module);

    @Query("SELECT p FROM Permission p WHERE p.tenantId = :tenantId AND p.isSystemPermission = :isSystemPermission AND p.deletedAt IS NULL")
    List<Permission> findByTenantIdAndSystemPermission(@Param("tenantId") String tenantId, @Param("isSystemPermission") Boolean isSystemPermission);

    @Query("SELECT p FROM Permission p WHERE p.tenantId = :tenantId AND p.code IN :codes AND p.deletedAt IS NULL")
    List<Permission> findByTenantIdAndCodesIn(@Param("tenantId") String tenantId, @Param("codes") List<String> codes);

    @Query("SELECT DISTINCT p.module FROM Permission p WHERE p.tenantId = :tenantId AND p.deletedAt IS NULL")
    List<String> findDistinctModulesByTenantId(@Param("tenantId") String tenantId);

    boolean existsByTenantIdAndCode(String tenantId, String code);
}
