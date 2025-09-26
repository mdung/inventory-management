package com.inventory.common.infrastructure.service;

import com.inventory.common.domain.entity.Barcode;
import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.infrastructure.repository.BarcodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for generating, managing, and validating barcodes.
 * Supports various barcode formats and business use cases.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BarcodeGenerationService {

    private final BarcodeRepository barcodeRepository;

    @Value("${app.barcode.default-format:CODE_128}")
    private String defaultBarcodeFormat;

    @Value("${app.barcode.default-dimensions:50x30}")
    private String defaultDimensions;

    @Value("${app.barcode.default-quality:8}")
    private Integer defaultQualityScore;

    @Value("${app.barcode.auto-verify:false}")
    private Boolean autoVerify;

    /**
     * Generate a new barcode for an entity.
     */
    @Transactional
    public Barcode generateBarcode(
            String tenantId,
            String entityType,
            UUID entityId,
            Barcode.BarcodeType barcodeType,
            String description,
            UUID generatedBy,
            String customValue
    ) {
        log.info("Generating barcode for entity {} {} in tenant: {}", entityType, entityId, tenantId);

        // Generate unique barcode value if not provided
        String barcodeValue = customValue != null ? customValue : generateUniqueBarcodeValue(tenantId, barcodeType);

        // Validate barcode value
        validateBarcodeValue(barcodeValue, barcodeType);

        // Check for duplicates
        if (barcodeRepository.existsByBarcodeValueAndTenantId(barcodeValue, tenantId)) {
            throw new BusinessException("Barcode value already exists: " + barcodeValue);
        }

        // Determine barcode format based on type
        Barcode.BarcodeFormat barcodeFormat = determineBarcodeFormat(barcodeType, barcodeValue);

        // Create barcode entity
        Barcode barcode = Barcode.builder()
                .tenantId(tenantId)
                .barcodeValue(barcodeValue)
                .barcodeType(barcodeType)
                .barcodeFormat(barcodeFormat)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .isActive(true)
                .isPrimary(false) // Will be set to true if this is the first barcode for the entity
                .generatedAt(LocalDateTime.now())
                .generatedBy(generatedBy)
                .scanCount(0L)
                .isVerified(autoVerify)
                .verificationDate(autoVerify ? LocalDateTime.now() : null)
                .verificationMethod(autoVerify ? "AUTO" : null)
                .qualityScore(defaultQualityScore)
                .dimensions(defaultDimensions)
                .build();

        // Set as primary if this is the first barcode for the entity
        List<Barcode> existingBarcodes = barcodeRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByIsPrimaryDescCreatedAtDesc(
                entityType, entityId, tenantId);
        if (existingBarcodes.isEmpty()) {
            barcode.setIsPrimary(true);
        }

        Barcode savedBarcode = barcodeRepository.save(barcode);
        log.info("Barcode generated successfully: {} for entity {} {}", barcodeValue, entityType, entityId);

        return savedBarcode;
    }

    /**
     * Generate a barcode with specific format and dimensions.
     */
    @Transactional
    public Barcode generateBarcodeWithFormat(
            String tenantId,
            String entityType,
            UUID entityId,
            Barcode.BarcodeType barcodeType,
            Barcode.BarcodeFormat barcodeFormat,
            String description,
            UUID generatedBy,
            String customValue,
            String dimensions,
            Integer qualityScore
    ) {
        log.info("Generating barcode with format {} for entity {} {} in tenant: {}", 
                barcodeFormat, entityType, entityId, tenantId);

        // Generate unique barcode value if not provided
        String barcodeValue = customValue != null ? customValue : generateUniqueBarcodeValue(tenantId, barcodeType);

        // Validate barcode value for the specified format
        validateBarcodeValueForFormat(barcodeValue, barcodeFormat);

        // Check for duplicates
        if (barcodeRepository.existsByBarcodeValueAndTenantId(barcodeValue, tenantId)) {
            throw new BusinessException("Barcode value already exists: " + barcodeValue);
        }

        // Create barcode entity
        Barcode barcode = Barcode.builder()
                .tenantId(tenantId)
                .barcodeValue(barcodeValue)
                .barcodeType(barcodeType)
                .barcodeFormat(barcodeFormat)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .isActive(true)
                .isPrimary(false)
                .generatedAt(LocalDateTime.now())
                .generatedBy(generatedBy)
                .scanCount(0L)
                .isVerified(autoVerify)
                .verificationDate(autoVerify ? LocalDateTime.now() : null)
                .verificationMethod(autoVerify ? "AUTO" : null)
                .qualityScore(qualityScore != null ? qualityScore : defaultQualityScore)
                .dimensions(dimensions != null ? dimensions : defaultDimensions)
                .build();

        // Set as primary if this is the first barcode for the entity
        List<Barcode> existingBarcodes = barcodeRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByIsPrimaryDescCreatedAtDesc(
                entityType, entityId, tenantId);
        if (existingBarcodes.isEmpty()) {
            barcode.setIsPrimary(true);
        }

        Barcode savedBarcode = barcodeRepository.save(barcode);
        log.info("Barcode generated successfully: {} with format {} for entity {} {}", 
                barcodeValue, barcodeFormat, entityType, entityId);

        return savedBarcode;
    }

    /**
     * Record a barcode scan event.
     */
    @Transactional
    public void recordBarcodeScan(String barcodeValue, String tenantId, String scanLocation, String scannedBy) {
        log.debug("Recording barcode scan: {} in tenant: {}", barcodeValue, tenantId);

        Optional<Barcode> barcodeOpt = barcodeRepository.findByBarcodeValueAndTenantId(barcodeValue, tenantId);
        if (barcodeOpt.isPresent()) {
            Barcode barcode = barcodeOpt.get();
            barcode.setScanCount(barcode.getScanCount() + 1);
            barcode.setLastScannedAt(LocalDateTime.now());
            barcodeRepository.save(barcode);
            log.debug("Barcode scan recorded: {} (total scans: {})", barcodeValue, barcode.getScanCount());
        } else {
            log.warn("Barcode not found for scan: {} in tenant: {}", barcodeValue, tenantId);
        }
    }

    /**
     * Validate a barcode value.
     */
    public boolean validateBarcode(String barcodeValue, String tenantId) {
        Optional<Barcode> barcodeOpt = barcodeRepository.findByBarcodeValueAndTenantId(barcodeValue, tenantId);
        if (barcodeOpt.isPresent()) {
            Barcode barcode = barcodeOpt.get();
            return barcode.getIsActive() && (barcode.getExpiryDate() == null || 
                    barcode.getExpiryDate().isAfter(LocalDateTime.now()));
        }
        return false;
    }

    /**
     * Get barcode information by value.
     */
    public Optional<Barcode> getBarcodeByValue(String barcodeValue, String tenantId) {
        return barcodeRepository.findByBarcodeValueAndTenantId(barcodeValue, tenantId);
    }

    /**
     * Get all barcodes for an entity.
     */
    public List<Barcode> getBarcodesForEntity(String tenantId, String entityType, UUID entityId) {
        return barcodeRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByIsPrimaryDescCreatedAtDesc(
                entityType, entityId, tenantId);
    }

    /**
     * Get primary barcode for an entity.
     */
    public Optional<Barcode> getPrimaryBarcodeForEntity(String tenantId, String entityType, UUID entityId) {
        return barcodeRepository.findByEntityTypeAndEntityIdAndTenantIdAndIsPrimaryTrue(
                entityType, entityId, tenantId);
    }

    /**
     * Set a barcode as primary for an entity.
     */
    @Transactional
    public void setPrimaryBarcode(UUID barcodeId, String tenantId) {
        Barcode barcode = barcodeRepository.findById(barcodeId)
                .orElseThrow(() -> new BusinessException("Barcode not found: " + barcodeId));

        if (!barcode.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to barcode: " + barcodeId);
        }

        // Remove primary status from other barcodes of the same entity
        List<Barcode> entityBarcodes = barcodeRepository.findByEntityTypeAndEntityIdAndTenantIdOrderByIsPrimaryDescCreatedAtDesc(
                barcode.getEntityType(), barcode.getEntityId(), tenantId);
        
        for (Barcode existingBarcode : entityBarcodes) {
            if (existingBarcode.getIsPrimary()) {
                existingBarcode.setIsPrimary(false);
                barcodeRepository.save(existingBarcode);
            }
        }

        // Set this barcode as primary
        barcode.setIsPrimary(true);
        barcodeRepository.save(barcode);
        log.info("Barcode {} set as primary for entity {} {}", barcodeId, barcode.getEntityType(), barcode.getEntityId());
    }

    /**
     * Deactivate a barcode.
     */
    @Transactional
    public void deactivateBarcode(UUID barcodeId, String tenantId) {
        Barcode barcode = barcodeRepository.findById(barcodeId)
                .orElseThrow(() -> new BusinessException("Barcode not found: " + barcodeId));

        if (!barcode.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to barcode: " + barcodeId);
        }

        barcode.setIsActive(false);
        barcodeRepository.save(barcode);
        log.info("Barcode {} deactivated", barcodeId);
    }

    /**
     * Verify a barcode.
     */
    @Transactional
    public void verifyBarcode(UUID barcodeId, String tenantId, String verificationMethod, String notes) {
        Barcode barcode = barcodeRepository.findById(barcodeId)
                .orElseThrow(() -> new BusinessException("Barcode not found: " + barcodeId));

        if (!barcode.getTenantId().equals(tenantId)) {
            throw new BusinessException("Access denied to barcode: " + barcodeId);
        }

        barcode.setIsVerified(true);
        barcode.setVerificationDate(LocalDateTime.now());
        barcode.setVerificationMethod(verificationMethod);
        if (notes != null) {
            barcode.setNotes(notes);
        }

        barcodeRepository.save(barcode);
        log.info("Barcode {} verified using method: {}", barcodeId, verificationMethod);
    }

    /**
     * Search barcodes with criteria.
     */
    public Page<Barcode> searchBarcodes(
            String tenantId,
            String entityType,
            Barcode.BarcodeType barcodeType,
            Barcode.BarcodeFormat barcodeFormat,
            Boolean isActive,
            Boolean isVerified,
            String searchTerm,
            Pageable pageable
    ) {
        return barcodeRepository.findBySearchCriteria(
                tenantId, entityType, barcodeType, barcodeFormat, isActive, isVerified, likeOrNull(searchTerm), pageable);
    }

    /**
     * Get barcode statistics for a tenant.
     */
    public BarcodeStatistics getBarcodeStatistics(String tenantId) {
        long totalBarcodes = barcodeRepository.countByTenantId(tenantId);
        long activeBarcodes = barcodeRepository.countByTenantIdAndIsActiveTrue(tenantId);
        long verifiedBarcodes = barcodeRepository.countByTenantIdAndIsVerifiedTrue(tenantId);
        long productBarcodes = barcodeRepository.countByEntityTypeAndTenantId("PRODUCT", tenantId);
        long locationBarcodes = barcodeRepository.countByEntityTypeAndTenantId("LOCATION", tenantId);

        return new BarcodeStatistics(totalBarcodes, activeBarcodes, verifiedBarcodes, productBarcodes, locationBarcodes);
    }

    // Private helper methods

    private String generateUniqueBarcodeValue(String tenantId, Barcode.BarcodeType barcodeType) {
        String prefix = getBarcodePrefix(barcodeType);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.valueOf((int) (Math.random() * 1000));
        
        return prefix + timestamp + random;
    }

    private String getBarcodePrefix(Barcode.BarcodeType barcodeType) {
        return switch (barcodeType) {
            case PRODUCT -> "P";
            case LOCATION -> "L";
            case PACKAGE -> "PK";
            case SHIPPING -> "S";
            case ASSET -> "A";
            case EMPLOYEE -> "E";
            case CUSTOMER -> "C";
            case SUPPLIER -> "SP";
            case INVENTORY -> "INV";
            case TRANSFER -> "T";
            case COUNTING -> "CT";
            case RECEIVING -> "R";
            case SHIPPING_OUT -> "SO";
        };
    }

    private Barcode.BarcodeFormat determineBarcodeFormat(Barcode.BarcodeType barcodeType, String barcodeValue) {
        // Determine format based on barcode type and value characteristics
        if (barcodeType == Barcode.BarcodeType.PRODUCT) {
            if (barcodeValue.length() == 13) return Barcode.BarcodeFormat.EAN_13;
            if (barcodeValue.length() == 8) return Barcode.BarcodeFormat.EAN_8;
            if (barcodeValue.length() == 12) return Barcode.BarcodeFormat.UPC_A;
        }
        
        // Default to CODE_128 for most cases
        return Barcode.BarcodeFormat.valueOf(defaultBarcodeFormat);
    }

    private void validateBarcodeValue(String barcodeValue, Barcode.BarcodeType barcodeType) {
        if (barcodeValue == null || barcodeValue.trim().isEmpty()) {
            throw new BusinessException("Barcode value cannot be empty");
        }

        if (barcodeValue.length() > 255) {
            throw new BusinessException("Barcode value too long (max 255 characters)");
        }

        // Type-specific validation
        switch (barcodeType) {
            case PRODUCT -> validateProductBarcode(barcodeValue);
            case LOCATION -> validateLocationBarcode(barcodeValue);
            case EMPLOYEE -> validateEmployeeBarcode(barcodeValue);
            default -> validateGenericBarcode(barcodeValue);
        }
    }

    private void validateBarcodeValueForFormat(String barcodeValue, Barcode.BarcodeFormat barcodeFormat) {
        if (barcodeValue == null || barcodeValue.trim().isEmpty()) {
            throw new BusinessException("Barcode value cannot be empty");
        }

        // Format-specific validation
        switch (barcodeFormat) {
            case EAN_13 -> validateEAN13(barcodeValue);
            case EAN_8 -> validateEAN8(barcodeValue);
            case UPC_A -> validateUPCA(barcodeValue);
            case UPC_E -> validateUPCE(barcodeValue);
            case CODE_128, CODE_39 -> validateAlphanumericBarcode(barcodeValue);
            case QR_CODE -> validateQRCode(barcodeValue);
            default -> validateGenericBarcode(barcodeValue);
        }
    }

    private void validateProductBarcode(String barcodeValue) {
        // Product barcodes should be alphanumeric and reasonable length
        if (!barcodeValue.matches("^[A-Za-z0-9\\-\\_]+$")) {
            throw new BusinessException("Product barcode can only contain alphanumeric characters, hyphens, and underscores");
        }
        if (barcodeValue.length() < 3 || barcodeValue.length() > 50) {
            throw new BusinessException("Product barcode length must be between 3 and 50 characters");
        }
    }

    private void validateLocationBarcode(String barcodeValue) {
        // Location barcodes should be alphanumeric and reasonable length
        if (!barcodeValue.matches("^[A-Za-z0-9\\-\\_]+$")) {
            throw new BusinessException("Location barcode can only contain alphanumeric characters, hyphens, and underscores");
        }
        if (barcodeValue.length() < 2 || barcodeValue.length() > 30) {
            throw new BusinessException("Location barcode length must be between 2 and 30 characters");
        }
    }

    private void validateEmployeeBarcode(String barcodeValue) {
        // Employee barcodes should be numeric and reasonable length
        if (!barcodeValue.matches("^[0-9]+$")) {
            throw new BusinessException("Employee barcode can only contain numeric characters");
        }
        if (barcodeValue.length() < 4 || barcodeValue.length() > 10) {
            throw new BusinessException("Employee barcode length must be between 4 and 10 characters");
        }
    }

    private void validateEAN13(String barcodeValue) {
        if (!barcodeValue.matches("^[0-9]{13}$")) {
            throw new BusinessException("EAN-13 barcode must be exactly 13 numeric digits");
        }
        // TODO: Add checksum validation
    }

    private void validateEAN8(String barcodeValue) {
        if (!barcodeValue.matches("^[0-9]{8}$")) {
            throw new BusinessException("EAN-8 barcode must be exactly 8 numeric digits");
        }
        // TODO: Add checksum validation
    }

    private void validateUPCA(String barcodeValue) {
        if (!barcodeValue.matches("^[0-9]{12}$")) {
            throw new BusinessException("UPC-A barcode must be exactly 12 numeric digits");
        }
        // TODO: Add checksum validation
    }

    private void validateUPCE(String barcodeValue) {
        if (!barcodeValue.matches("^[0-9]{8}$")) {
            throw new BusinessException("UPC-E barcode must be exactly 8 numeric digits");
        }
        // TODO: Add checksum validation
    }

    private void validateAlphanumericBarcode(String barcodeValue) {
        if (!barcodeValue.matches("^[A-Za-z0-9\\-\\_\\s]+$")) {
            throw new BusinessException("Alphanumeric barcode can only contain letters, numbers, hyphens, underscores, and spaces");
        }
        if (barcodeValue.length() < 1 || barcodeValue.length() > 100) {
            throw new BusinessException("Alphanumeric barcode length must be between 1 and 100 characters");
        }
    }

    private void validateQRCode(String barcodeValue) {
        // QR codes can contain any characters
        if (barcodeValue.length() < 1 || barcodeValue.length() > 2000) {
            throw new BusinessException("QR code content length must be between 1 and 2000 characters");
        }
    }

    private void validateGenericBarcode(String barcodeValue) {
        if (barcodeValue.length() < 1 || barcodeValue.length() > 255) {
            throw new BusinessException("Barcode value length must be between 1 and 255 characters");
        }
    }

    /**
     * Record class for barcode statistics.
     */
    public record BarcodeStatistics(
            long totalBarcodes,
            long activeBarcodes,
            long verifiedBarcodes,
            long productBarcodes,
            long locationBarcodes
    ) {}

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
