package com.inventory.sales.domain.converter;

import com.inventory.sales.domain.entity.SalesOrder;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class SalesOrderStatusConverter implements AttributeConverter<SalesOrder.SalesOrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(SalesOrder.SalesOrderStatus attribute) {
        if (attribute == null) {
            return null;
        }
        // Return the enum name as string - PostgreSQL will cast it to so_status enum
        return attribute.name();
    }

    @Override
    public SalesOrder.SalesOrderStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return SalesOrder.SalesOrderStatus.valueOf(dbData);
    }
}


