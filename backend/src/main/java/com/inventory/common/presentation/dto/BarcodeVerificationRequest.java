package com.inventory.common.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for barcode verification requests.
 */
public record BarcodeVerificationRequest(
    @NotNull(message = "Verification method is required")
    @Size(min = 1, max = 100, message = "Verification method must be between 1 and 100 characters")
    String verificationMethod,

    @Size(max = 1000, message = "Notes must be 1000 characters or less")
    String notes
) {}
