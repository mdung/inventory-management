package com.inventory.purchasing.application.service;

import com.inventory.purchasing.application.dto.PurchaseOrderResponse;
import com.inventory.purchasing.domain.entity.PurchaseOrder;
import com.inventory.purchasing.domain.entity.PurchaseOrderLine;
import com.inventory.purchasing.domain.repository.PurchaseOrderLineRepository;
import com.inventory.purchasing.domain.repository.PurchaseOrderRepository;
import com.inventory.masterdata.domain.entity.Supplier;
import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.repository.SupplierRepository;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import com.inventory.inventory.domain.service.InventoryPostingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderManagementServiceTest {

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;

    @Mock
    private PurchaseOrderLineRepository purchaseOrderLineRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private InventoryPostingService inventoryPostingService;

    @InjectMocks
    private PurchaseOrderManagementService service;

    @BeforeEach
    void setUp() {
        // Mock the line repository to return empty list by default
        when(purchaseOrderLineRepository.findByPurchaseOrderId(any(UUID.class)))
                .thenReturn(Collections.emptyList());
    }

    @Test
    void map_handles_null_warehouse_gracefully() {
        // Given
        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0001");
        po.setDeliveryWarehouseId(null);
        po.setDeliveryWarehouse(null);
        po.setStatus(PurchaseOrder.PurchaseOrderStatus.DRAFT);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(100.00));
        po.setTotalQuantity(BigDecimal.valueOf(5));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When & Then
        assertDoesNotThrow(() -> service.mapToPurchaseOrderResponse(po));
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);
        assertNull(dto.getWarehouseId());
        assertNull(dto.getWarehouseName());
    }

    @Test
    void map_prefers_fk_when_relation_absent() {
        // Given
        UUID warehouseId = UUID.randomUUID();
        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0002");
        po.setDeliveryWarehouseId(warehouseId);
        po.setDeliveryWarehouse(null);
        po.setStatus(PurchaseOrder.PurchaseOrderStatus.DRAFT);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(200.00));
        po.setTotalQuantity(BigDecimal.valueOf(10));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);

        // Then
        assertEquals(warehouseId, dto.getWarehouseId());
        assertNull(dto.getWarehouseName());
    }

    @Test
    void map_uses_relation_when_available() {
        // Given
        UUID warehouseId = UUID.randomUUID();
        String warehouseName = "Main Warehouse";
        
        Warehouse warehouse = new Warehouse();
        warehouse.setId(warehouseId);
        warehouse.setName(warehouseName);

        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0003");
        po.setDeliveryWarehouseId(warehouseId);
        po.setDeliveryWarehouse(warehouse);
        po.setStatus(PurchaseOrder.PurchaseOrderStatus.DRAFT);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(300.00));
        po.setTotalQuantity(BigDecimal.valueOf(15));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);

        // Then
        assertEquals(warehouseId, dto.getWarehouseId());
        assertEquals(warehouseName, dto.getWarehouseName());
    }

    @Test
    void map_handles_null_supplier_gracefully() {
        // Given
        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0004");
        po.setSupplier(null);
        po.setDeliveryWarehouseId(null);
        po.setDeliveryWarehouse(null);
        po.setStatus(PurchaseOrder.PurchaseOrderStatus.DRAFT);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(150.00));
        po.setTotalQuantity(BigDecimal.valueOf(8));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When & Then
        assertDoesNotThrow(() -> service.mapToPurchaseOrderResponse(po));
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);
        assertNull(dto.getSupplierId());
        assertNull(dto.getSupplierName());
    }

    @Test
    void map_handles_warehouse_relation_with_exception() {
        // Given
        UUID warehouseId = UUID.randomUUID();
        
        // Create a mock warehouse that throws exception when getName() is called
        Warehouse warehouse = new Warehouse() {
            @Override
            public String getName() {
                throw new RuntimeException("Database connection lost");
            }
        };
        warehouse.setId(warehouseId);

        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0005");
        po.setDeliveryWarehouseId(warehouseId);
        po.setDeliveryWarehouse(warehouse);
        po.setStatus(PurchaseOrder.PurchaseOrderStatus.DRAFT);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(250.00));
        po.setTotalQuantity(BigDecimal.valueOf(12));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When & Then
        assertDoesNotThrow(() -> service.mapToPurchaseOrderResponse(po));
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);
        assertEquals(warehouseId, dto.getWarehouseId());
        assertNull(dto.getWarehouseName()); // Should be null due to exception handling
    }

    @Test
    void map_handles_null_status_gracefully() {
        // Given
        PurchaseOrder po = new PurchaseOrder();
        po.setId(UUID.randomUUID());
        po.setPoNumber("PO-0006");
        po.setStatus(null);
        po.setOrderDate(LocalDateTime.now());
        po.setTotalAmount(BigDecimal.valueOf(175.00));
        po.setTotalQuantity(BigDecimal.valueOf(9));
        po.setCreatedAt(LocalDateTime.now());
        po.setUpdatedAt(LocalDateTime.now());

        // When & Then
        assertDoesNotThrow(() -> service.mapToPurchaseOrderResponse(po));
        PurchaseOrderResponse dto = service.mapToPurchaseOrderResponse(po);
        assertNull(dto.getStatus());
    }
}
