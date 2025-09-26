package com.inventory.auth.application.service;

import com.inventory.auth.domain.entity.User;
import com.inventory.auth.domain.entity.UserStatus;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.infrastructure.repository.RoleRepository;
import com.inventory.auth.application.dto.CreateUserRequest;
import com.inventory.auth.application.dto.UpdateUserRequest;
import com.inventory.auth.application.dto.UserResponse;
import com.inventory.common.domain.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse createUser(CreateUserRequest request, String tenantId) {
        // Validate unique constraints
        if (userRepository.existsByTenantIdAndUsername(tenantId, request.username())) {
            throw new BusinessException("Username already exists in this tenant");
        }
        if (userRepository.existsByTenantIdAndEmail(tenantId, request.email())) {
            throw new BusinessException("Email already exists in this tenant");
        }

        // Create user
        User user = User.builder()
            .tenantId(tenantId)
            .username(request.username())
            .email(request.email())
            .firstName(request.firstName())
            .lastName(request.lastName())
            .passwordHash(passwordEncoder.encode(request.password()))
            .status(UserStatus.ACTIVE)
            .mustChangePassword(request.mustChangePassword())
            .twoFactorEnabled(false)
            .build();

        // Assign roles if specified
        if (request.roleIds() != null && !request.roleIds().isEmpty()) {
            var roles = roleRepository.findAllById(request.roleIds());
            user.setRoles(roles.stream().collect(Collectors.toSet()));
        }

        User savedUser = userRepository.save(user);
        log.info("User created: {} in tenant: {}", savedUser.getUsername(), tenantId);

        return mapToUserResponse(savedUser);
    }

    public UserResponse updateUser(UUID userId, UpdateUserRequest request, String tenantId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getTenantId().equals(tenantId)) {
            throw new BusinessException("User not found in this tenant");
        }

        // Update fields
        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
        }
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByTenantIdAndEmail(tenantId, request.email())) {
                throw new BusinessException("Email already exists in this tenant");
            }
            user.setEmail(request.email());
        }
        if (request.status() != null) {
            user.setStatus(UserStatus.valueOf(request.status()));
        }

        // Update roles if specified
        if (request.roleIds() != null) {
            var roles = roleRepository.findAllById(request.roleIds());
            user.setRoles(roles.stream().collect(Collectors.toSet()));
        }

        User savedUser = userRepository.save(user);
        log.info("User updated: {} in tenant: {}", savedUser.getUsername(), tenantId);

        return mapToUserResponse(savedUser);
    }

    public void deleteUser(UUID userId, String tenantId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getTenantId().equals(tenantId)) {
            throw new BusinessException("User not found in this tenant");
        }

        userRepository.delete(user);
        log.info("User deleted: {} in tenant: {}", user.getUsername(), tenantId);
    }

    public UserResponse getUser(UUID userId, String tenantId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getTenantId().equals(tenantId)) {
            throw new BusinessException("User not found in this tenant");
        }

        return mapToUserResponse(user);
    }

    public Page<UserResponse> getUsers(String tenantId, Pageable pageable) {
        Page<User> users = userRepository.findByTenantId(tenantId, pageable);
        return users.map(this::mapToUserResponse);
    }

    public Page<UserResponse> searchUsers(String tenantId, String searchTerm, Pageable pageable) {
        Page<User> users = userRepository.searchUsers(tenantId, likeOrNull(searchTerm), pageable);
        return users.map(this::mapToUserResponse);
    }

    public void changePassword(UUID userId, String currentPassword, String newPassword, String tenantId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getTenantId().equals(tenantId)) {
            throw new BusinessException("User not found in this tenant");
        }

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("Current password is incorrect");
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("Password changed for user: {} in tenant: {}", user.getUsername(), tenantId);
    }

    public void resetPassword(UUID userId, String newPassword, String tenantId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("User not found"));

        if (!user.getTenantId().equals(tenantId)) {
            throw new BusinessException("User not found in this tenant");
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(true);
        userRepository.save(user);

        log.info("Password reset for user: {} in tenant: {}", user.getUsername(), tenantId);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .status(user.getStatus().name())
            .lastLoginAt(user.getLastLoginAt())
            .mustChangePassword(user.getMustChangePassword())
            .twoFactorEnabled(user.getTwoFactorEnabled())
            .roleIds(user.getRoles().stream().map(role -> role.getId()).collect(Collectors.toSet()))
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
}
