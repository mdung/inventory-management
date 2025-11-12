package com.inventory.masterdata;

import com.inventory.masterdata.domain.entity.Warehouse;
import com.inventory.masterdata.domain.repository.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest
@ActiveProfiles("test")
public class WarehouseApiTest {

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Test
    public void testWarehouseRepository() {
        // Test if warehouse repository is working
        List<Warehouse> warehouses = warehouseRepository.findAll();
        System.out.println("Found " + warehouses.size() + " warehouses in database");
        
        for (Warehouse warehouse : warehouses) {
            System.out.println("Warehouse: " + warehouse.getName() + " (code: " + warehouse.getCode() + ", active: " + warehouse.getIsActive() + ")");
        }
    }

    @Test
    public void testActiveWarehouses() {
        // Test the method we added
        String tenantId = "550e8400-e29b-41d4-a716-446655440001";
        List<Warehouse> activeWarehouses = warehouseRepository.findByIsActiveTrueAndTenantId(tenantId);
        System.out.println("Found " + activeWarehouses.size() + " active warehouses for tenant: " + tenantId);
        
        for (Warehouse warehouse : activeWarehouses) {
            System.out.println("Active Warehouse: " + warehouse.getName() + " (code: " + warehouse.getCode() + ")");
        }
    }
}







