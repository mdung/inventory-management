package com.inventory.common.infrastructure.repository;

import com.inventory.common.domain.entity.Barcode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Barcode entities.
 * Provides data access methods for barcode management.
 */
@Repository
public interface BarcodeRepository extends JpaRepository<Barcode, UUID> {

    /**
     * Find barcodes by tenant ID with pagination.
     */
    Page<Barcode> findByTenantIdOrderByCreatedAtDesc(String tenantId, Pageable pageable);

    /**
     * Find barcodes by entity type and entity ID.
     */
    List<Barcode> findByEntityTypeAndEntityIdAndTenantIdOrderByIsPrimaryDescCreatedAtDesc(
            String entityType, UUID entityId, String tenantId);

    /**
     * Find barcodes by barcode value.
     */
    Optional<Barcode> findByBarcodeValueAndTenantId(String barcodeValue, String tenantId);

    /**
     * Find barcodes by barcode type.
     */
    Page<Barcode> findByBarcodeTypeAndTenantIdOrderByCreatedAtDesc(
            Barcode.BarcodeType barcodeType, String tenantId, Pageable pageable);

    /**
     * Find barcodes by barcode format.
     */
    Page<Barcode> findByBarcodeFormatAndTenantIdOrderByCreatedAtDesc(
            Barcode.BarcodeFormat barcodeFormat, String tenantId, Pageable pageable);

    /**
     * Find active barcodes by entity.
     */
    List<Barcode> findByEntityTypeAndEntityIdAndTenantIdAndIsActiveTrue(
            String entityType, UUID entityId, String tenantId);

    /**
     * Find primary barcode for an entity.
     */
    Optional<Barcode> findByEntityTypeAndEntityIdAndTenantIdAndIsPrimaryTrue(
            String entityType, UUID entityId, String tenantId);

    /**
     * Find barcodes by generation date range.
     */
    List<Barcode> findByTenantIdAndGeneratedAtBetweenOrderByGeneratedAtDesc(
            String tenantId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find barcodes by verification status.
     */
    Page<Barcode> findByIsVerifiedAndTenantIdOrderByCreatedAtDesc(
            Boolean isVerified, String tenantId, Pageable pageable);

    /**
     * Find barcodes by quality score range.
     */
    List<Barcode> findByTenantIdAndQualityScoreBetweenOrderByQualityScoreDesc(
            String tenantId, Integer minScore, Integer maxScore);

    /**
     * Find barcodes that expire within a date range.
     */
    List<Barcode> findByTenantIdAndExpiryDateBetweenOrderByExpiryDateAsc(
            String tenantId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find barcodes by scan count range.
     */
    List<Barcode> findByTenantIdAndScanCountBetweenOrderByScanCountDesc(
            String tenantId, Long minCount, Long maxCount);

    /**
     * Search barcodes with multiple criteria.
     */
    @Query("SELECT b FROM Barcode b WHERE b.tenantId = :tenantId " +
           "AND (:entityType IS NULL OR b.entityType = :entityType) " +
           "AND (:barcodeType IS NULL OR b.barcodeType = :barcodeType) " +
           "AND (:barcodeFormat IS NULL OR b.barcodeFormat = :barcodeFormat) " +
           "AND (:isActive IS NULL OR b.isActive = :isActive) " +
           "AND (:isVerified IS NULL OR b.isVerified = :isVerified) " +
           "AND (:searchTerm IS NULL OR b.barcodeValue LIKE %:searchTerm% " +
           "OR b.description LIKE %:searchTerm%) " +
           "ORDER BY b.createdAt DESC")
    Page<Barcode> findBySearchCriteria(
            @Param("tenantId") String tenantId,
            @Param("entityType") String entityType,
            @Param("barcodeType") Barcode.BarcodeType barcodeType,
            @Param("barcodeFormat") Barcode.BarcodeFormat barcodeFormat,
            @Param("isActive") Boolean isActive,
            @Param("isVerified") Boolean isVerified,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    /**
     * Count barcodes by tenant ID.
     */
    long countByTenantId(String tenantId);

    /**
     * Count barcodes by entity type and tenant ID.
     */
    long countByEntityTypeAndTenantId(String entityType, String tenantId);

    /**
     * Count barcodes by barcode type and tenant ID.
     */
    long countByBarcodeTypeAndTenantId(Barcode.BarcodeType barcodeType, String tenantId);

    /**
     * Count active barcodes by tenant ID.
     */
    long countByTenantIdAndIsActiveTrue(String tenantId);

    /**
     * Count verified barcodes by tenant ID.
     */
    long countByTenantIdAndIsVerifiedTrue(String tenantId);

    /**
     * Check if barcode value exists for tenant.
     */
    boolean existsByBarcodeValueAndTenantId(String barcodeValue, String tenantId);

    /**
     * Find barcodes by print template.
     */
    List<Barcode> findByPrintTemplateAndTenantIdOrderByCreatedAtDesc(
            String printTemplate, String tenantId);

    /**
     * Find barcodes by dimensions.
     */
    List<Barcode> findByDimensionsAndTenantIdOrderByCreatedAtDesc(
            String dimensions, String tenantId);
}
