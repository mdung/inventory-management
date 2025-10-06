package com.inventory.masterdata.domain.repository;

import com.inventory.masterdata.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA Repository for the Product entity.
 * Provides CRUD and search capabilities for products.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    /**
     * Find product by ID and tenant.
     */
    Optional<Product> findByIdAndTenantId(UUID id, String tenantId);

    /**
     * Find product by SKU and tenant.
     */
    Optional<Product> findBySkuAndTenantId(String sku, String tenantId);

    /**
     * Check if product exists by SKU and tenant.
     */
    boolean existsBySkuAndTenantId(String sku, String tenantId);

    /**
     * Find products by category ID and tenant.
     */
    List<Product> findByCategoryIdAndTenantId(UUID categoryId, String tenantId);

    /**
     * Find products by brand ID and tenant.
     */
    List<Product> findByBrandIdAndTenantId(UUID brandId, String tenantId);

    /**
     * Find products by active status for a tenant.
     */
    List<Product> findByIsActiveAndTenantId(Boolean isActive, String tenantId);

    /**
     * Convenience finder for active products for a tenant.
     */
    List<Product> findByIsActiveTrueAndTenantId(String tenantId);

    /**
     * Find low stock products for a tenant.
     */
    @Query("SELECT p FROM Product p " +
           "JOIN StockItem si ON p.id = si.product.id " +
           "WHERE si.quantity <= p.reorderPoint " +
           "AND p.tenantId = :tenantId " +
           "AND p.isActive = true")
    List<Product> findLowStockProducts(@Param("tenantId") String tenantId);

    /**
     * Check if product has active stock.
     */
    @Query("SELECT COUNT(si) > 0 FROM StockItem si " +
           "WHERE si.product.id = :productId " +
           "AND si.tenantId = :tenantId " +
           "AND si.quantity > 0")
    boolean hasActiveStock(@Param("productId") UUID productId, @Param("tenantId") String tenantId);

    /**
     * Check if product has active orders.
     */
    @Query("SELECT COUNT(so) > 0 FROM SalesOrder so " +
           "JOIN SalesOrderLine sol ON so.id = sol.salesOrder.id " +
           "WHERE sol.product.id = :productId " +
           "AND so.tenantId = :tenantId " +
           "AND so.status IN ('PENDING', 'CONFIRMED', 'IN_PROGRESS')")
    boolean hasActiveOrders(@Param("productId") UUID productId, @Param("tenantId") String tenantId);

    @Query("""
SELECT p FROM Product p
WHERE
  (:nameLike IS NULL OR LOWER(p.name) LIKE :nameLike)
  AND (:skuLike IS NULL OR LOWER(p.sku) LIKE :skuLike)
  AND (:categoryIdNull IS NULL OR p.category.id = :categoryIdEq)
  AND (:brandIdNull IS NULL OR p.brand.id = :brandIdEq)
  AND (
       :status IS NULL
       OR (:status = 'ACTIVE'   AND p.isActive = true)
       OR (:status = 'INACTIVE' AND p.isActive = false)
  )
  AND (:activeOnly IS NULL OR (:activeOnly = true AND p.isActive = true))
  AND p.tenantId = :tenantId
""")
    Page<Product> findBySearchCriteria(
            @Param("nameLike") String nameLike,
            @Param("skuLike") String skuLike,
            @Param("categoryIdNull") UUID categoryIdNull,
            @Param("categoryIdEq")   UUID categoryIdEq,
            @Param("brandIdNull") UUID brandIdNull,
            @Param("brandIdEq")   UUID brandIdEq,
            @Param("status") String status,
            @Param("activeOnly") Boolean activeOnly,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );


    /**
     * Count products by tenant.
     */
    long countByTenantId(String tenantId);

    /**
     * Count products by active status and tenant.
     */
    long countByIsActiveAndTenantId(Boolean isActive, String tenantId);
}
