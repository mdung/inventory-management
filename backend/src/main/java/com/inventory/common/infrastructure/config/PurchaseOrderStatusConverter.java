package com.inventory.common.infrastructure.config;

import com.inventory.purchasing.domain.entity.PurchaseOrder;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class PurchaseOrderStatusConverter implements Converter<String, PurchaseOrder.PurchaseOrderStatus> {
    @Override
    public PurchaseOrder.PurchaseOrderStatus convert(String source) {
        if (source == null || source.trim().isEmpty()) {
            return null;
        }
        try {
            return PurchaseOrder.PurchaseOrderStatus.valueOf(source.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid purchase order status: " + source, e);
        }
    }
}