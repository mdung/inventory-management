package com.inventory.auth.application.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record LoginResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    Long expiresIn,
    UUID userId,
    String username,
    String fullName,
    String tenantId
) {}
