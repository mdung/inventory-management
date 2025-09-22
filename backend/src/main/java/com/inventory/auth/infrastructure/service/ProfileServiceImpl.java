package com.inventory.auth.infrastructure.service;

import com.inventory.auth.application.service.ProfileService;
import com.inventory.auth.domain.entity.User;
import com.inventory.auth.domain.exception.UserNotFoundException;
import com.inventory.auth.infrastructure.repository.UserRepository;
import com.inventory.auth.infrastructure.dto.UpdatePasswordRequest;
import com.inventory.auth.infrastructure.dto.UpdateProfileRequest;
import com.inventory.auth.infrastructure.dto.UserResponse;
import com.inventory.common.infrastructure.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        String username = SecurityUtils.getCurrentUserLogin()
                .orElseThrow(() -> new IllegalStateException("Current user not found"));
        
        // Parse tenantId and username from the security context
        String[] parts = username.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalStateException("Invalid username format in security context");
        }
        
        String tenantId = parts[0];
        String actualUsername = parts[1];
        
        return userRepository.findByTenantIdAndUsername(tenantId, actualUsername)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + actualUsername));
    }

    @Override
    @Transactional
    public UserResponse updateCurrentUserProfile(UpdateProfileRequest request) {
        String username = SecurityUtils.getCurrentUserLogin()
                .orElseThrow(() -> new IllegalStateException("Current user not found"));
        
        // Parse tenantId and username from the security context
        String[] parts = username.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalStateException("Invalid username format in security context");
        }
        
        String tenantId = parts[0];
        String actualUsername = parts[1];
        
        User user = userRepository.findByTenantIdAndUsername(tenantId, actualUsername)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + actualUsername));
        
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        // Note: User entity doesn't have phone field, so we skip it
        
        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    @Override
    @Transactional
    public void updateCurrentUserPassword(UpdatePasswordRequest request) {
        String username = SecurityUtils.getCurrentUserLogin()
                .orElseThrow(() -> new IllegalStateException("Current user not found"));
        
        // Parse tenantId and username from the security context
        String[] parts = username.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalStateException("Invalid username format in security context");
        }
        
        String tenantId = parts[0];
        String actualUsername = parts[1];
        
        User user = userRepository.findByTenantIdAndUsername(tenantId, actualUsername)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + actualUsername));
        
        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        // Verify new password and confirm password match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }
        
        // Update password
        user.changePassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
    
    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId().toString())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .phone(null) // User entity doesn't have phone field
            .active(user.getStatus() == com.inventory.auth.domain.entity.UserStatus.ACTIVE)
            .roles(user.getRoles().stream()
                .map(role -> role.getCode())
                .collect(java.util.stream.Collectors.toSet()))
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}
