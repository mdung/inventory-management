package com.inventory.auth.infrastructure.repository;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.domain.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions p WHERE u.tenantId = :tenantId AND u.username = :username AND u.deletedAt IS NULL")
    Optional<User> findByTenantIdAndUsername(@Param("tenantId") String tenantId, @Param("username") String username);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.email = :email AND u.deletedAt IS NULL")
    Optional<User> findByTenantIdAndEmail(@Param("tenantId") String tenantId, @Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.deletedAt IS NULL")
    Page<User> findByTenantId(@Param("tenantId") String tenantId, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.status = :status AND u.deletedAt IS NULL")
    List<User> findByTenantIdAndStatus(@Param("tenantId") String tenantId, @Param("status") UserStatus status);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.lockedUntil IS NOT NULL AND u.lockedUntil > :now AND u.deletedAt IS NULL")
    List<User> findLockedUsers(@Param("tenantId") String tenantId, @Param("now") LocalDateTime now);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.failedLoginAttempts >= :maxAttempts AND u.deletedAt IS NULL")
    List<User> findUsersWithExcessiveFailedLogins(@Param("tenantId") String tenantId, @Param("maxAttempts") Integer maxAttempts);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.mustChangePassword = true AND u.deletedAt IS NULL")
    List<User> findUsersWithExpiredPasswords(@Param("tenantId") String tenantId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.tenantId = :tenantId AND u.deletedAt IS NULL")
    long countByTenantId(@Param("tenantId") String tenantId);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND (u.username LIKE :searchLike OR u.email LIKE :searchLike OR u.firstName LIKE :searchLike OR u.lastName LIKE :searchLike) AND u.deletedAt IS NULL")
    Page<User> searchUsers(@Param("tenantId") String tenantId, @Param("searchLike") String searchLike, Pageable pageable);

    boolean existsByTenantIdAndUsername(String tenantId, String username);

    boolean existsByTenantIdAndEmail(String tenantId, String email);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE User u SET u.lastLoginAt = :now, u.failedLoginAttempts = 0 WHERE u.tenantId = :tenantId AND u.username = :username AND u.deletedAt IS NULL")
    int updateLastLogin(@Param("tenantId") String tenantId,
                        @Param("username") String username,
                        @Param("now") LocalDateTime now);
}
