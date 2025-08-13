package com.inventory.auth.infrastructure.repository;

import com.inventory.auth.domain.entity.Role;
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
public interface RoleRepository extends JpaRepository<Role, UUID> {

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.code = :code AND r.deletedAt IS NULL")
    Optional<Role> findByTenantIdAndCode(@Param("tenantId") String tenantId, @Param("code") String code);

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.deletedAt IS NULL")
    Page<Role> findByTenantId(@Param("tenantId") String tenantId, Pageable pageable);

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.isSystemRole = :isSystemRole AND r.deletedAt IS NULL")
    List<Role> findByTenantIdAndSystemRole(@Param("tenantId") String tenantId, @Param("isSystemRole") Boolean isSystemRole);

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.deletedAt IS NULL")
    List<Role> findAllByTenantId(@Param("tenantId") String tenantId);

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.code IN :codes AND r.deletedAt IS NULL")
    List<Role> findByTenantIdAndCodesIn(@Param("tenantId") String tenantId, @Param("codes") List<String> codes);

    @Query("SELECT r FROM Role r WHERE r.tenantId = :tenantId AND r.name LIKE %:searchTerm% OR r.description LIKE %:searchTerm% AND r.deletedAt IS NULL")
    Page<Role> searchRoles(@Param("tenantId") String tenantId, @Param("searchTerm") String searchTerm, Pageable pageable);

    boolean existsByTenantIdAndCode(String tenantId, String code);
}
