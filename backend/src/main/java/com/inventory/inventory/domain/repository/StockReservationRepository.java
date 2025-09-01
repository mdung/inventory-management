package com.inventory.inventory.domain.repository;

import com.inventory.inventory.domain.entity.StockReservation;
import com.inventory.inventory.domain.entity.StockReservation.ReservationStatus;
import com.inventory.inventory.domain.enums.ReservationType;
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

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, UUID> {

    /**
     * Find reservation by ID and tenant.
     */
    Optional<StockReservation> findByIdAndTenantId(UUID id, String tenantId);

    /**
     * Find reservations by product.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.product.id = :productId AND sr.tenantId = :tenantId ORDER BY sr.reservedAt DESC")
    List<StockReservation> findByProductIdAndTenantIdOrderByReservedAtDesc(
            @Param("productId") UUID productId, @Param("tenantId") String tenantId);

    /**
     * Find reservations by warehouse.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.warehouse.id = :warehouseId AND sr.tenantId = :tenantId ORDER BY sr.reservedAt DESC")
    List<StockReservation> findByWarehouseIdAndTenantIdOrderByReservedAtDesc(
            @Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Find reservations by location.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.location.id = :locationId AND sr.tenantId = :tenantId ORDER BY sr.reservedAt DESC")
    List<StockReservation> findByLocationIdAndTenantIdOrderByReservedAtDesc(
            @Param("locationId") UUID locationId, @Param("tenantId") String tenantId);

    /**
     * Find reservations by status.
     */
    List<StockReservation> findByStatusAndTenantIdOrderByReservedAtDesc(
            ReservationStatus status, String tenantId);

    /**
     * Find reservations by reference type.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.referenceType = :referenceType AND sr.tenantId = :tenantId ORDER BY sr.reservedAt DESC")
    List<StockReservation> findByReferenceTypeAndTenantIdOrderByReservedAtDesc(
            @Param("referenceType") String referenceType, @Param("tenantId") String tenantId);

    /**
     * Find active reservations for a specific product and location.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.product.id = :productId AND sr.warehouse.id = :warehouseId AND sr.location.id = :locationId AND sr.status = :status AND sr.tenantId = :tenantId")
    List<StockReservation> findByProductIdAndWarehouseIdAndLocationIdAndStatusAndTenantId(
            @Param("productId") UUID productId, @Param("warehouseId") UUID warehouseId, @Param("locationId") UUID locationId, @Param("status") ReservationStatus status, @Param("tenantId") String tenantId);

    /**
     * Find reservations by reference type and reference ID.
     */
    List<StockReservation> findByReferenceTypeAndReferenceIdAndTenantId(
            String referenceType, UUID referenceId, String tenantId);

    /**
     * Find reservations within a date range.
     */
    List<StockReservation> findByReservedAtBetweenAndTenantIdOrderByReservedAtDesc(
            LocalDateTime startDate, LocalDateTime endDate, String tenantId);

    /**
     * Find expired reservations (active reservations past expiry date).
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.status = :status AND sr.expiresAt < :expiryDate AND sr.tenantId = :tenantId")
    List<StockReservation> findByStatusAndExpiryDateBeforeAndTenantId(
            @Param("status") ReservationStatus status, @Param("expiryDate") LocalDateTime expiryDate, @Param("tenantId") String tenantId);

    /**
     * Find reservations by user who created them.
     */
    @Query("""
        select sr
        from StockReservation sr
        where sr.createdBy = :createdBy
          and sr.tenantId = :tenantId
        order by sr.reservedAt desc
      """)
    List<StockReservation> findByCreatedByAndTenantIdOrderByReservedAtDesc(
        @Param("createdBy") String createdBy,
        @Param("tenantId") String tenantId);

    /**
     * Find reservations with pagination for a specific tenant.
     */
    Page<StockReservation> findByTenantIdOrderByReservedAtDesc(String tenantId, Pageable pageable);

    /**
     * Find reservations by multiple criteria with pagination.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE (:productId IS NULL OR sr.product.id = :productId) " +
           "AND (:warehouseId IS NULL OR sr.warehouse.id = :warehouseId) " +
           "AND (:locationId IS NULL OR sr.location.id = :locationId) " +
           "AND (:status IS NULL OR sr.status = :status) " +
           "AND (:referenceType IS NULL OR sr.referenceType = :referenceType) " +
           "AND (:startDate IS NULL OR sr.reservedAt >= :startDate) " +
           "AND (:endDate IS NULL OR sr.reservedAt <= :endDate) " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.reservedAt DESC")
    Page<StockReservation> findReservationsByCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("status") ReservationStatus status,
            @Param("referenceType") String referenceType,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    /**
     * Count reservations by status for a tenant.
     */
    long countByStatusAndTenantId(ReservationStatus status, String tenantId);

    /**
     * Count reservations by reference type for a tenant.
     */
    @Query("SELECT COUNT(sr) FROM StockReservation sr WHERE sr.referenceType = :referenceType AND sr.tenantId = :tenantId")
    long countByReferenceTypeAndTenantId(@Param("referenceType") String referenceType, @Param("tenantId") String tenantId);

    /**
     * Count total reservations for a tenant.
     */
    long countByTenantId(String tenantId);

    /**
     * Find reservations that are expiring soon (within specified days).
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'ACTIVE' " +
           "AND sr.expiresAt BETWEEN :startDate AND :endDate " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.expiresAt ASC")
    List<StockReservation> findReservationsExpiringSoon(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId
    );

    /**
     * Find reservations with specific notes or reference information.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.tenantId = :tenantId " +
           "AND (LOWER(sr.notes) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(sr.referenceType) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY sr.reservedAt DESC")
    List<StockReservation> findBySearchTerm(
            @Param("searchTerm") String searchTerm,
            @Param("tenantId") String tenantId
    );

    /**
     * Find active reservations for a specific product.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.product.id = :productId AND sr.status = 'ACTIVE' AND sr.tenantId = :tenantId")
    List<StockReservation> findActiveReservationsByProduct(
            @Param("productId") UUID productId, @Param("tenantId") String tenantId);

    /**
     * Find active reservations for a specific warehouse.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.warehouse.id = :warehouseId AND sr.status = 'ACTIVE' AND sr.tenantId = :tenantId")
    List<StockReservation> findActiveReservationsByWarehouse(
            @Param("warehouseId") UUID warehouseId, @Param("tenantId") String tenantId);

    /**
     * Find active reservations for a specific location.
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.location.id = :locationId AND sr.status = 'ACTIVE' AND sr.tenantId = :tenantId")
    List<StockReservation> findActiveReservationsByLocation(
            @Param("locationId") UUID locationId, @Param("tenantId") String tenantId);

    /**
     * Find reservations by lot number.
     */
    List<StockReservation> findByLotNumberAndTenantId(String lotNumber, String tenantId);

    /**
     * Find reservations by serial number.
     */
    List<StockReservation> findBySerialNumberAndTenantId(String serialNumber, String tenantId);

    /**
     * Find reservations that need renewal (expiring within 24 hours).
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'ACTIVE' " +
           "AND sr.expiresAt IS NOT NULL " +
           "AND sr.expiresAt BETWEEN :now AND :renewalThreshold " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.expiresAt ASC")
    List<StockReservation> findReservationsNeedingRenewal(
            @Param("now") LocalDateTime now,
            @Param("renewalThreshold") LocalDateTime renewalThreshold,
            @Param("tenantId") String tenantId
    );

    /**
     * Find released reservations within a date range.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'RELEASED' " +
           "AND sr.releasedAt BETWEEN :startDate AND :endDate " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.releasedAt DESC")
    List<StockReservation> findReleasedReservationsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId
    );

    /**
     * Find cancelled reservations within a date range.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'CANCELLED' " +
           "AND sr.releasedAt BETWEEN :startDate AND :endDate " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.releasedAt DESC")
    List<StockReservation> findCancelledReservationsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tenantId") String tenantId
    );
}
