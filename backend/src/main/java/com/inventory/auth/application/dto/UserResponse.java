package com.inventory.auth.application.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Builder
public record UserResponse(
    UUID id,
    String username,
    String email,
    String firstName,
    String lastName,
    String status,
    LocalDateTime lastLoginAt,
    Boolean mustChangePassword,
    Boolean twoFactorEnabled,
    Set<UUID> roleIds
) {}
