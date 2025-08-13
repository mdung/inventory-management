package com.inventory.auth.application.dto;

import lombok.Builder;

@Builder
public record RefreshTokenResponse(
    String accessToken,
    String tokenType,
    Long expiresIn
) {}
