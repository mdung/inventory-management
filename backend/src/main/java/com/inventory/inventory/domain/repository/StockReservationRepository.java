package com.inventory.inventory.domain.repository;

import com.inventory.inventory.domain.entity.StockReservation;
import com.inventory.inventory.domain.enums.ReservationStatus;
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

/**
 * Repository interface for StockReservation entity.
 * Provides data access methods for stock reservations.
 */
@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, UUID> {

    /**
     * Find reservation by ID and tenant.
     */
    Optional<StockReservation> findByIdAndTenantId(UUID id, String tenantId);

    /**
     * Find reservations by product ID.
     */
    List<StockReservation> findByProductIdAndTenantIdOrderByReservedAtDesc(
            UUID productId, String tenantId);

    /**
     * Find reservations by warehouse ID.
     */
    List<StockReservation> findByWarehouseIdAndTenantIdOrderByReservedAtDesc(
            UUID warehouseId, String tenantId);

    /**
     * Find reservations by location ID.
     */
    List<StockReservation> findByLocationIdAndTenantIdOrderByReservedAtDesc(
            UUID locationId, String tenantId);

    /**
     * Find reservations by status.
     */
    List<StockReservation> findByStatusAndTenantIdOrderByReservedAtDesc(
            ReservationStatus status, String tenantId);

    /**
     * Find reservations by type.
     */
    List<StockReservation> findByReservationTypeAndTenantIdOrderByReservedAtDesc(
            ReservationType reservationType, String tenantId);

    /**
     * Find active reservations for a specific product and location.
     */
    List<StockReservation> findByProductIdAndWarehouseIdAndLocationIdAndStatusAndTenantId(
            UUID productId, UUID warehouseId, UUID locationId, ReservationStatus status, String tenantId);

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
    List<StockReservation> findByStatusAndExpiryDateBeforeAndTenantId(
            ReservationStatus status, LocalDateTime expiryDate, String tenantId);

    /**
     * Find reservations by user who created them.
     */
    List<StockReservation> findByCreatedByAndTenantIdOrderByReservedAtDesc(String createdBy, String tenantId);

    /**
     * Find reservations with pagination for a specific tenant.
     */
    Page<StockReservation> findByTenantIdOrderByReservedAtDesc(String tenantId, Pageable pageable);

    /**
     * Find reservations by multiple criteria with pagination.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE (:productId IS NULL OR sr.productId = :productId) " +
           "AND (:warehouseId IS NULL OR sr.warehouseId = :warehouseId) " +
           "AND (:locationId IS NULL OR sr.locationId = :locationId) " +
           "AND (:status IS NULL OR sr.status = :status) " +
           "AND (:reservationType IS NULL OR sr.reservationType = :reservationType) " +
           "AND (:startDate IS NULL OR sr.reservedAt >= :startDate) " +
           "AND (:endDate IS NULL OR sr.reservedAt <= :endDate) " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.reservedAt DESC")
    Page<StockReservation> findReservationsByCriteria(
            @Param("productId") UUID productId,
            @Param("warehouseId") UUID warehouseId,
            @Param("locationId") UUID locationId,
            @Param("status") ReservationStatus status,
            @Param("reservationType") ReservationType reservationType,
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
     * Count reservations by type for a tenant.
     */
    long countByReservationTypeAndTenantId(ReservationType reservationType, String tenantId);

    /**
     * Count total reservations for a tenant.
     */
    long countByTenantId(String tenantId);

    /**
     * Find reservations that are expiring soon (within specified days).
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'ACTIVE' " +
           "AND sr.expiryDate BETWEEN :startDate AND :endDate " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.expiryDate ASC")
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
     * Find reservations that have been active for a long time.
     */
    @Query("SELECT sr FROM StockReservation sr " +
           "WHERE sr.status = 'ACTIVE' " +
           "AND sr.reservedAt < :cutoffDate " +
           "AND sr.tenantId = :tenantId " +
           "ORDER BY sr.reservedAt ASC")
    List<StockReservation> findLongRunningReservations(
            @Param("cutoffDate") LocalDateTime cutoffDate,
            @Param("tenantId") String tenantId
    );
}
