package com.inventory.auth.infrastructure.controller;

import com.inventory.auth.application.dto.CreateUserRequest;
import com.inventory.auth.application.dto.UpdateUserRequest;
import com.inventory.auth.application.dto.UserResponse;
import com.inventory.auth.application.service.UserManagementService;
import com.inventory.common.domain.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "User management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserManagementController {

    private final UserManagementService userManagementService;

    @PostMapping
    @Operation(summary = "Create user", description = "Create a new user")
    @PreAuthorize("hasAuthority('admin:user:create')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        UserResponse user = userManagementService.createUser(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(user, "User created successfully"));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user", description = "Get user by ID")
    @PreAuthorize("hasAuthority('admin:user:read')")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(
            @PathVariable UUID userId,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        UserResponse user = userManagementService.getUser(userId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping("/{userId}")
    @Operation(summary = "Update user", description = "Update user by ID")
    @PreAuthorize("hasAuthority('admin:user:update')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        UserResponse user = userManagementService.updateUser(userId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(user, "User updated successfully"));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete user", description = "Delete user by ID")
    @PreAuthorize("hasAuthority('admin:user:delete')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable UUID userId,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        userManagementService.deleteUser(userId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }

    @GetMapping
    @Operation(summary = "Get users", description = "Get paginated list of users")
    @PreAuthorize("hasAuthority('admin:user:read')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            Pageable pageable,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        Page<UserResponse> users = userManagementService.getUsers(tenantId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Search users by term")
    @PreAuthorize("hasAuthority('admin:user:read')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> searchUsers(
            @RequestParam String searchTerm,
            Pageable pageable,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        Page<UserResponse> users = userManagementService.searchUsers(tenantId, searchTerm, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PostMapping("/{userId}/change-password")
    @Operation(summary = "Change password", description = "Change user password")
    @PreAuthorize("hasAuthority('admin:user:update') or #userId == authentication.principal.id")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable UUID userId,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        userManagementService.changePassword(userId, currentPassword, newPassword, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }

    @PostMapping("/{userId}/reset-password")
    @Operation(summary = "Reset password", description = "Reset user password (admin only)")
    @PreAuthorize("hasAuthority('admin:user:update')")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable UUID userId,
            @RequestParam String newPassword,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        userManagementService.resetPassword(userId, newPassword, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Password reset successfully"));
    }
}
