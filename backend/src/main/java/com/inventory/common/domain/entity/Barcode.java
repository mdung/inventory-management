package com.inventory.common.domain.entity;

import com.inventory.common.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a barcode with its metadata and associations.
 * Supports various barcode types and formats for different business needs.
 */
@Entity
@Table(name = "barcodes", indexes = {
    @Index(name = "idx_barcodes_tenant_id", columnList = "tenant_id"),
    @Index(name = "idx_barcodes_value", columnList = "barcode_value"),
    @Index(name = "idx_barcodes_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_barcodes_type", columnList = "barcode_type"),
    @Index(name = "idx_barcodes_active", columnList = "is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Barcode extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, length = 50)
    private String tenantId;

    @Column(name = "barcode_value", nullable = false, length = 255, unique = true)
    private String barcodeValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "barcode_type", nullable = false, length = 50)
    private BarcodeType barcodeType;

    @Enumerated(EnumType.STRING)
    @Column(name = "barcode_format", nullable = false, length = 50)
    private BarcodeFormat barcodeFormat;

    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "generated_by", nullable = false)
    private UUID generatedBy;

    @Column(name = "scan_count", nullable = false)
    private Long scanCount;

    @Column(name = "last_scanned_at")
    private LocalDateTime lastScannedAt;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @Column(name = "print_template", length = 100)
    private String printTemplate;

    @Column(name = "dimensions", length = 100)
    private String dimensions; // Format: "widthxheight" in mm

    @Column(name = "quality_score")
    private Integer qualityScore; // 1-10 scale

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified;

    @Column(name = "verification_date")
    private LocalDateTime verificationDate;

    @Column(name = "verification_method", length = 100)
    private String verificationMethod;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Barcode types supported by the system.
     */
    public enum BarcodeType {
        PRODUCT,           // Product identification
        LOCATION,          // Warehouse location
        PACKAGE,           // Package/container
        SHIPPING,          // Shipping label
        ASSET,             // Asset tracking
        EMPLOYEE,          // Employee ID
        CUSTOMER,          // Customer loyalty
        SUPPLIER,          // Supplier identification
        INVENTORY,         // Inventory item
        TRANSFER,          // Transfer document
        COUNTING,          // Cycle count
        RECEIVING,         // Goods receipt
        SHIPPING_OUT       // Outbound shipping
    }

    /**
     * Barcode formats supported by the system.
     */
    public enum BarcodeFormat {
        CODE_128,          // Code 128 (alphanumeric)
        CODE_39,           // Code 39 (alphanumeric)
        EAN_13,            // European Article Number 13
        EAN_8,             // European Article Number 8
        UPC_A,             // Universal Product Code A
        UPC_E,             // Universal Product Code E
        QR_CODE,           // Quick Response Code
        DATA_MATRIX,       // Data Matrix
        PDF_417,           // PDF417
        AZTEC,             // Aztec Code
        CODABAR,           // Codabar
        ITF_14,            // Interleaved 2 of 5
        CODE_93,           // Code 93
        CODE_11,           // Code 11
        MSI_PLESSEY,       // MSI Plessey
        TELEPEN,           // Telepen
        PLANET,            // PLANET
        INTELLIGENT_MAIL,  // Intelligent Mail
        POSTNET,           // POSTNET
        CUSTOM             // Custom format
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
        if (isActive == null) {
            isActive = true;
        }
        if (isPrimary == null) {
            isPrimary = false;
        }
        if (scanCount == null) {
            scanCount = 0L;
        }
        if (isVerified == null) {
            isVerified = false;
        }
        if (qualityScore == null) {
            qualityScore = 8; // Default quality score
        }
    }

    @PreUpdate
    protected void onUpdate() {
        super.onUpdate();
    }
}
