package com.inventory.common.infrastructure.repository;

import com.inventory.common.domain.entity.FileUpload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for FileUpload entities.
 * Provides data access methods for file upload metadata.
 */
@Repository
public interface FileUploadRepository extends JpaRepository<FileUpload, UUID> {

    /**
     * Find file uploads by tenant ID with pagination.
     */
    Page<FileUpload> findByTenantIdOrderByUploadedAtDesc(String tenantId, Pageable pageable);

    /**
     * Find file uploads by entity type and entity ID.
     */
    List<FileUpload> findByEntityTypeAndEntityIdAndTenantIdOrderByUploadedAtDesc(
            String entityType, UUID entityId, String tenantId);

    /**
     * Find file uploads by file type.
     */
    List<FileUpload> findByFileTypeAndTenantIdOrderByUploadedAtDesc(String fileType, String tenantId);

    /**
     * Find file uploads by content type.
     */
    List<FileUpload> findByContentTypeAndTenantIdOrderByUploadedAtDesc(String contentType, String tenantId);

    /**
     * Find file uploads by uploaded by user.
     */
    List<FileUpload> findByUploadedByAndTenantIdOrderByUploadedAtDesc(String uploadedBy, String tenantId);

    /**
     * Find file uploads within a date range.
     */
    @Query("SELECT fu FROM FileUpload fu WHERE fu.tenantId = :tenantId " +
           "AND fu.uploadedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY fu.uploadedAt DESC")
    List<FileUpload> findByTenantIdAndUploadedAtBetween(
            @Param("tenantId") String tenantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find file uploads by multiple criteria with pagination.
     */
    @Query("SELECT fu FROM FileUpload fu WHERE " +
           "(:tenantId IS NULL OR fu.tenantId = :tenantId) AND " +
           "(:entityType IS NULL OR fu.entityType = :entityType) AND " +
           "(:entityId IS NULL OR fu.entityId = :entityId) AND " +
           "(:fileType IS NULL OR fu.fileType = :fileType) AND " +
           "(:contentType IS NULL OR fu.contentType = :contentType) AND " +
           "(:uploadedBy IS NULL OR fu.uploadedBy = :uploadedBy) AND " +
           "(:startDate IS NULL OR fu.uploadedAt >= :startDate) AND " +
           "(:endDate IS NULL OR fu.uploadedAt <= :endDate) " +
           "ORDER BY fu.uploadedAt DESC")
    Page<FileUpload> findBySearchCriteria(
            @Param("tenantId") String tenantId,
            @Param("entityType") String entityType,
            @Param("entityId") UUID entityId,
            @Param("fileType") String fileType,
            @Param("contentType") String contentType,
            @Param("uploadedBy") String uploadedBy,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    /**
     * Find active file uploads by tenant ID.
     */
    List<FileUpload> findByIsActiveAndTenantIdOrderByUploadedAtDesc(Boolean isActive, String tenantId);

    /**
     * Find public file uploads by tenant ID.
     */
    List<FileUpload> findByIsPublicAndTenantIdOrderByUploadedAtDesc(Boolean isPublic, String tenantId);

    /**
     * Count file uploads by tenant ID.
     */
    long countByTenantId(String tenantId);

    /**
     * Count file uploads by file type and tenant ID.
     */
    long countByFileTypeAndTenantId(String fileType, String tenantId);

    /**
     * Find file uploads by checksum (for duplicate detection).
     */
    List<FileUpload> findByChecksumAndTenantId(String checksum, String tenantId);
}
