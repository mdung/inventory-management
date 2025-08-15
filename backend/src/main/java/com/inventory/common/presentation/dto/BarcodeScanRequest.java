package com.inventory.common.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for barcode scanning requests.
 */
public record BarcodeScanRequest(
    @NotNull(message = "Barcode value is required")
    @Size(min = 1, max = 255, message = "Barcode value must be between 1 and 255 characters")
    String barcodeValue,

    @Size(max = 100, message = "Scan location must be 100 characters or less")
    String scanLocation,

    @Size(max = 100, message = "Scanned by must be 100 characters or less")
    String scannedBy
) {}
