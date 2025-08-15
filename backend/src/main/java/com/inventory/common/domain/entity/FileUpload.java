package com.inventory.common.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity for storing file upload metadata and references.
 * Tracks uploaded files for products, documents, and other assets.
 */
@Entity
@Table(name = "file_uploads", indexes = {
    @Index(name = "idx_file_uploads_tenant_id", columnList = "tenant_id"),
    @Index(name = "idx_file_uploads_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_file_uploads_file_type", columnList = "file_type"),
    @Index(name = "idx_file_uploads_uploaded_at", columnList = "uploaded_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FileUpload extends BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, length = 255)
    private String storedFilename;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_extension", length = 20)
    private String fileExtension;

    @Column(name = "file_type", length = 50)
    private String fileType; // PRODUCT_IMAGE, DOCUMENT, INVOICE, etc.

    @Column(name = "entity_type", length = 100)
    private String entityType; // Product, PurchaseOrder, SalesOrder, etc.

    @Column(name = "entity_id")
    private UUID entityId;

    @Column(name = "uploaded_by", nullable = false)
    private String uploadedBy;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "tags", length = 500)
    private String tags; // Comma-separated tags

    @Column(name = "checksum", length = 64)
    private String checksum; // SHA-256 hash for integrity

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        if (uploadedAt == null) {
            uploadedAt = LocalDateTime.now();
        }
        if (isPublic == null) {
            isPublic = false;
        }
        if (isActive == null) {
            isActive = true;
        }
    }
}
