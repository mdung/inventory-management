package com.inventory.inventory.domain.repository;

import com.inventory.inventory.domain.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for InventoryItem entity
 */
@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {
    
    /**
     * Find inventory items by tenant ID
     */
    List<InventoryItem> findByTenantId(UUID tenantId);
    
    /**
     * Find inventory items by product ID
     */
    List<InventoryItem> findByProductId(UUID productId);
    
    /**
     * Find inventory items by warehouse ID
     */
    List<InventoryItem> findByWarehouseId(UUID warehouseId);
    
    /**
     * Find inventory items by location ID
     */
    List<InventoryItem> findByLocationId(UUID locationId);
    
    /**
     * Find inventory items by product ID and warehouse ID
     */
    Optional<InventoryItem> findByProductIdAndWarehouseId(UUID productId, UUID warehouseId);
    
    /**
     * Find inventory items with low stock (below reorder point)
     */
    @Query("SELECT i FROM InventoryItem i WHERE i.tenantId = :tenantId AND i.quantityOnHand <= 0")
    List<InventoryItem> findLowStockItems(@Param("tenantId") UUID tenantId);
    
    /**
     * Find inventory items expiring soon
     */
    @Query("SELECT i FROM InventoryItem i WHERE i.tenantId = :tenantId AND i.expiryDate <= :expiryDate")
    List<InventoryItem> findExpiringItems(@Param("tenantId") UUID tenantId, @Param("expiryDate") LocalDate expiryDate);
    
    /**
     * Find inventory items by lot number
     */
    List<InventoryItem> findByLotNumber(String lotNumber);
    
    /**
     * Find inventory items by serial number
     */
    Optional<InventoryItem> findBySerialNumber(String serialNumber);
    
    /**
     * Calculate total quantity on hand for a product across all warehouses
     */
    @Query("SELECT SUM(i.quantityOnHand) FROM InventoryItem i WHERE i.productId = :productId AND i.tenantId = :tenantId")
    BigDecimal calculateTotalQuantityOnHand(@Param("productId") UUID productId, @Param("tenantId") UUID tenantId);
    
    /**
     * Calculate total value for a product across all warehouses
     */
    @Query("SELECT SUM(i.totalValue) FROM InventoryItem i WHERE i.productId = :productId AND i.tenantId = :tenantId")
    BigDecimal calculateTotalValue(@Param("productId") UUID productId, @Param("tenantId") UUID tenantId);
}

