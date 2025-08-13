-- =============================================================================
-- V3__inventory_core.sql - Core inventory tables for Inventory Management System
-- =============================================================================

-- =============================================================================
-- STOCK ITEMS
-- =============================================================================

-- Stock items table - represents actual inventory in specific locations
CREATE TABLE stock_items (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_id UUID NOT NULL REFERENCES warehouse_locations(id) ON DELETE CASCADE,
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    expiry_date DATE,
    qty_on_hand DECIMAL(15,4) NOT NULL DEFAULT 0,
    qty_reserved DECIMAL(15,4) NOT NULL DEFAULT 0,
    qty_available DECIMAL(15,4) GENERATED ALWAYS AS (qty_on_hand - qty_reserved) STORED,
    qty_allocated DECIMAL(15,4) NOT NULL DEFAULT 0,
    unit_cost DECIMAL(19,4),
    total_cost DECIMAL(19,4) GENERATED ALWAYS AS (qty_on_hand * COALESCE(unit_cost, 0)) STORED,
    last_movement_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'QUARANTINE', 'EXPIRED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, product_id, variant_id, warehouse_id, location_id, lot_no, serial_no)
);

-- =============================================================================
-- STOCK MOVEMENTS
-- =============================================================================

-- Stock movement types
CREATE TYPE movement_type AS ENUM (
    'RECEIVE',      -- Goods received from supplier
    'ISSUE',        -- Stock issued for sales/consumption
    'TRANSFER',     -- Stock transferred between locations
    'ADJUSTMENT',   -- Stock adjustment (gain/loss)
    'RESERVATION',  -- Stock reserved for orders
    'ALLOCATION',   -- Stock allocated to orders
    'RETURN',       -- Stock returned from customer
    'SUPPLIER_RETURN', -- Stock returned to supplier
    'CYCLE_COUNT',  -- Stock adjustment from cycle count
    'STOCKTAKE',    -- Stock adjustment from stocktake
    'REPLENISHMENT' -- Stock moved for replenishment
);

-- Stock movements table - tracks all inventory movements
CREATE TABLE stock_movements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    movement_type movement_type NOT NULL,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    from_warehouse_id UUID REFERENCES warehouses(id),
    from_location_id UUID REFERENCES warehouse_locations(id),
    to_warehouse_id UUID REFERENCES warehouses(id),
    to_location_id UUID REFERENCES warehouse_locations(id),
    quantity DECIMAL(15,4) NOT NULL,
    unit_cost DECIMAL(19,4),
    total_cost DECIMAL(19,4) GENERATED ALWAYS AS (quantity * COALESCE(unit_cost, 0)) STORED,
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    expiry_date DATE,
    reference_type VARCHAR(50), -- PO, SO, Transfer, etc.
    reference_id UUID,
    reference_line_id UUID,
    reason_code VARCHAR(50),
    reason_description TEXT,
    movement_date TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- =============================================================================
-- STOCK RESERVATIONS
-- =============================================================================

-- Stock reservations for open orders
CREATE TABLE stock_reservations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_id UUID REFERENCES warehouse_locations(id),
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    quantity DECIMAL(15,4) NOT NULL,
    reserved_quantity DECIMAL(15,4) NOT NULL DEFAULT 0,
    available_quantity DECIMAL(15,4) GENERATED ALWAYS AS (quantity - reserved_quantity) STORED,
    reference_type VARCHAR(50) NOT NULL, -- SO, Transfer, etc.
    reference_id UUID NOT NULL,
    reference_line_id UUID,
    expiry_date TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'FULFILLED', 'CANCELLED', 'EXPIRED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- =============================================================================
-- STOCK ALLOCATIONS
-- =============================================================================

-- Stock allocations for specific order lines
CREATE TABLE stock_allocations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    reservation_id UUID NOT NULL REFERENCES stock_reservations(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_id UUID REFERENCES warehouse_locations(id),
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    quantity DECIMAL(15,4) NOT NULL,
    unit_cost DECIMAL(19,4),
    reference_type VARCHAR(50) NOT NULL, -- SO, Transfer, etc.
    reference_id UUID NOT NULL,
    reference_line_id UUID NOT NULL,
    allocated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL DEFAULT 'ALLOCATED' CHECK (status IN ('ALLOCATED', 'PICKED', 'SHIPPED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- =============================================================================
-- REORDER RULES
-- =============================================================================

-- Reorder rules for automatic replenishment
CREATE TABLE reorder_rules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_id UUID REFERENCES warehouse_locations(id),
    reorder_point DECIMAL(15,4) NOT NULL,
    reorder_quantity DECIMAL(15,4) NOT NULL,
    max_stock DECIMAL(15,4),
    lead_time_days INTEGER DEFAULT 0,
    supplier_id UUID REFERENCES suppliers(id),
    preferred_supplier BOOLEAN DEFAULT FALSE,
    auto_reorder BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, product_id, variant_id, warehouse_id, location_id)
);

-- =============================================================================
-- STOCK ADJUSTMENTS
-- =============================================================================

-- Stock adjustment reasons
CREATE TABLE adjustment_reasons (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    adjustment_type VARCHAR(20) NOT NULL CHECK (adjustment_type IN ('GAIN', 'LOSS', 'NEUTRAL')),
    requires_approval BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

-- Stock adjustments table
CREATE TABLE stock_adjustments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    location_id UUID REFERENCES warehouse_locations(id),
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    quantity_before DECIMAL(15,4) NOT NULL,
    quantity_after DECIMAL(15,4) NOT NULL,
    quantity_adjusted DECIMAL(15,4) GENERATED ALWAYS AS (quantity_after - quantity_before) STORED,
    unit_cost DECIMAL(19,4),
    total_cost_impact DECIMAL(19,4) GENERATED ALWAYS AS ((quantity_after - quantity_before) * COALESCE(unit_cost, 0)) STORED,
    reason_id UUID NOT NULL REFERENCES adjustment_reasons(id),
    reason_description TEXT,
    reference_type VARCHAR(50),
    reference_id UUID,
    adjustment_date TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    approved_at TIMESTAMPTZ,
    approved_by UUID REFERENCES users(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- =============================================================================
-- INDEXES
-- =============================================================================

-- Stock items indexes
CREATE INDEX idx_stock_items_tenant_id ON stock_items(tenant_id);
CREATE INDEX idx_stock_items_product_id ON stock_items(product_id);
CREATE INDEX idx_stock_items_warehouse_id ON stock_items(warehouse_id);
CREATE INDEX idx_stock_items_location_id ON stock_items(location_id);
CREATE INDEX idx_stock_items_lot_no ON stock_items(lot_no);
CREATE INDEX idx_stock_items_serial_no ON stock_items(serial_no);
CREATE INDEX idx_stock_items_status ON stock_items(status);
CREATE INDEX idx_stock_items_product_warehouse ON stock_items(product_id, warehouse_id);
CREATE INDEX idx_stock_items_warehouse_location ON stock_items(warehouse_id, location_id);
CREATE INDEX idx_stock_items_expiry_date ON stock_items(expiry_date);

-- Stock movements indexes
CREATE INDEX idx_stock_movements_tenant_id ON stock_movements(tenant_id);
CREATE INDEX idx_stock_movements_product_id ON stock_movements(product_id);
CREATE INDEX idx_stock_movements_movement_type ON stock_movements(movement_type);
CREATE INDEX idx_stock_movements_from_warehouse ON stock_movements(from_warehouse_id);
CREATE INDEX idx_stock_movements_to_warehouse ON stock_movements(to_warehouse_id);
CREATE INDEX idx_stock_movements_reference ON stock_movements(reference_type, reference_id);
CREATE INDEX idx_stock_movements_date ON stock_movements(movement_date);
CREATE INDEX idx_stock_movements_created_by ON stock_movements(created_by);

-- Stock reservations indexes
CREATE INDEX idx_stock_reservations_tenant_id ON stock_reservations(tenant_id);
CREATE INDEX idx_stock_reservations_product_id ON stock_reservations(product_id);
CREATE INDEX idx_stock_reservations_warehouse_id ON stock_reservations(warehouse_id);
CREATE INDEX idx_stock_reservations_reference ON stock_reservations(reference_type, reference_id);
CREATE INDEX idx_stock_reservations_status ON stock_reservations(status);
CREATE INDEX idx_stock_reservations_expiry ON stock_reservations(expiry_date);

-- Stock allocations indexes
CREATE INDEX idx_stock_allocations_tenant_id ON stock_allocations(tenant_id);
CREATE INDEX idx_stock_allocations_reservation_id ON stock_allocations(reservation_id);
CREATE INDEX idx_stock_allocations_product_id ON stock_allocations(product_id);
CREATE INDEX idx_stock_allocations_reference ON stock_allocations(reference_type, reference_id);
CREATE INDEX idx_stock_allocations_status ON stock_allocations(status);

-- Reorder rules indexes
CREATE INDEX idx_reorder_rules_tenant_id ON reorder_rules(tenant_id);
CREATE INDEX idx_reorder_rules_product_id ON reorder_rules(product_id);
CREATE INDEX idx_reorder_rules_warehouse_id ON reorder_rules(warehouse_id);
CREATE INDEX idx_reorder_rules_auto_reorder ON reorder_rules(auto_reorder);
CREATE INDEX idx_reorder_rules_status ON reorder_rules(status);

-- Adjustment reasons indexes
CREATE INDEX idx_adjustment_reasons_tenant_id ON adjustment_reasons(tenant_id);
CREATE INDEX idx_adjustment_reasons_code ON adjustment_reasons(code);
CREATE INDEX idx_adjustment_reasons_type ON adjustment_reasons(adjustment_type);

-- Stock adjustments indexes
CREATE INDEX idx_stock_adjustments_tenant_id ON stock_adjustments(tenant_id);
CREATE INDEX idx_stock_adjustments_product_id ON stock_adjustments(product_id);
CREATE INDEX idx_stock_adjustments_warehouse_id ON stock_adjustments(warehouse_id);
CREATE INDEX idx_stock_adjustments_reason_id ON stock_adjustments(reason_id);
CREATE INDEX idx_stock_adjustments_status ON stock_adjustments(status);
CREATE INDEX idx_stock_adjustments_date ON stock_adjustments(adjustment_date);

-- =============================================================================
-- TRIGGERS
-- =============================================================================

-- Create triggers for updated_at columns
CREATE TRIGGER update_stock_items_updated_at BEFORE UPDATE ON stock_items
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stock_movements_updated_at BEFORE UPDATE ON stock_movements
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stock_reservations_updated_at BEFORE UPDATE ON stock_reservations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stock_allocations_updated_at BEFORE UPDATE ON stock_allocations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reorder_rules_updated_at BEFORE UPDATE ON reorder_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_adjustment_reasons_updated_at BEFORE UPDATE ON adjustment_reasons
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_stock_adjustments_updated_at BEFORE UPDATE ON stock_adjustments
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =============================================================================
-- FUNCTIONS
-- =============================================================================

-- Function to update stock quantities
CREATE OR REPLACE FUNCTION update_stock_quantity(
    p_tenant_id UUID,
    p_product_id UUID,
    p_variant_id UUID,
    p_warehouse_id UUID,
    p_location_id UUID,
    p_lot_no VARCHAR(100),
    p_serial_no VARCHAR(100),
    p_quantity_change DECIMAL(15,4),
    p_unit_cost DECIMAL(19,4) DEFAULT NULL
)
RETURNS UUID AS $$
DECLARE
    v_stock_item_id UUID;
    v_existing_qty DECIMAL(15,4);
    v_new_qty DECIMAL(15,4);
    v_new_unit_cost DECIMAL(19,4);
BEGIN
    -- Find or create stock item
    SELECT id, qty_on_hand, unit_cost
    INTO v_stock_item_id, v_existing_qty, v_new_unit_cost
    FROM stock_items
    WHERE tenant_id = p_tenant_id
      AND product_id = p_product_id
      AND COALESCE(variant_id, '00000000-0000-0000-0000-000000000000') = COALESCE(p_variant_id, '00000000-0000-0000-0000-000000000000')
      AND warehouse_id = p_warehouse_id
      AND COALESCE(location_id, '00000000-0000-0000-0000-000000000000') = COALESCE(p_location_id, '00000000-0000-0000-0000-000000000000')
      AND COALESCE(lot_no, '') = COALESCE(p_lot_no, '')
      AND COALESCE(serial_no, '') = COALESCE(p_serial_no, '');

    IF v_stock_item_id IS NULL THEN
        -- Create new stock item
        INSERT INTO stock_items (
            tenant_id, product_id, variant_id, warehouse_id, location_id,
            lot_no, serial_no, qty_on_hand, unit_cost, last_movement_at
        ) VALUES (
            p_tenant_id, p_product_id, p_variant_id, p_warehouse_id, p_location_id,
            p_lot_no, p_serial_no, p_quantity_change, p_unit_cost, NOW()
        ) RETURNING id INTO v_stock_item_id;
    ELSE
        -- Update existing stock item
        v_new_qty := v_existing_qty + p_quantity_change;
        
        -- Update unit cost if provided (for receipts)
        IF p_unit_cost IS NOT NULL AND p_quantity_change > 0 THEN
            v_new_unit_cost := CASE 
                WHEN v_existing_qty <= 0 THEN p_unit_cost
                ELSE ((v_existing_qty * v_new_unit_cost) + (p_quantity_change * p_unit_cost)) / v_new_qty
            END;
        END IF;
        
        UPDATE stock_items
        SET qty_on_hand = v_new_qty,
            unit_cost = COALESCE(v_new_unit_cost, unit_cost),
            last_movement_at = NOW(),
            updated_at = NOW(),
            version = version + 1
        WHERE id = v_stock_item_id;
    END IF;
    
    RETURN v_stock_item_id;
END;
$$ LANGUAGE plpgsql;

-- Function to create stock movement
CREATE OR REPLACE FUNCTION create_stock_movement(
    p_tenant_id UUID,
    p_movement_type movement_type,
    p_product_id UUID,
    p_variant_id UUID,
    p_from_warehouse_id UUID,
    p_from_location_id UUID,
    p_to_warehouse_id UUID,
    p_to_location_id UUID,
    p_quantity DECIMAL(15,4),
    p_unit_cost DECIMAL(19,4),
    p_lot_no VARCHAR(100),
    p_serial_no VARCHAR(100),
    p_expiry_date DATE,
    p_reference_type VARCHAR(50),
    p_reference_id UUID,
    p_reference_line_id UUID,
    p_reason_code VARCHAR(50),
    p_reason_description TEXT,
    p_created_by UUID
)
RETURNS UUID AS $$
DECLARE
    v_movement_id UUID;
    v_stock_item_id UUID;
BEGIN
    -- Create stock movement record
    INSERT INTO stock_movements (
        tenant_id, movement_type, product_id, variant_id,
        from_warehouse_id, from_location_id, to_warehouse_id, to_location_id,
        quantity, unit_cost, lot_no, serial_no, expiry_date,
        reference_type, reference_id, reference_line_id,
        reason_code, reason_description, created_by
    ) VALUES (
        p_tenant_id, p_movement_type, p_product_id, p_variant_id,
        p_from_warehouse_id, p_from_location_id, p_to_warehouse_id, p_to_location_id,
        p_quantity, p_unit_cost, p_lot_no, p_serial_no, p_expiry_date,
        p_reference_type, p_reference_id, p_reference_line_id,
        p_reason_code, p_reason_description, p_created_by
    ) RETURNING id INTO v_movement_id;
    
    -- Update stock quantities
    IF p_from_warehouse_id IS NOT NULL THEN
        -- Decrease from source location
        SELECT update_stock_quantity(
            p_tenant_id, p_product_id, p_variant_id, p_from_warehouse_id, p_from_location_id,
            p_lot_no, p_serial_no, -p_quantity, p_unit_cost
        ) INTO v_stock_item_id;
    END IF;
    
    IF p_to_warehouse_id IS NOT NULL THEN
        -- Increase to destination location
        SELECT update_stock_quantity(
            p_tenant_id, p_product_id, p_variant_id, p_to_warehouse_id, p_to_location_id,
            p_lot_no, p_serial_no, p_quantity, p_unit_cost
        ) INTO v_stock_item_id;
    END IF;
    
    RETURN v_movement_id;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Insert default adjustment reasons
INSERT INTO adjustment_reasons (tenant_id, code, name, description, adjustment_type, requires_approval, created_by)
SELECT 
    t.id,
    'DAMAGE',
    'Damaged Goods',
    'Stock damaged during handling or storage',
    'LOSS',
    TRUE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001';

INSERT INTO adjustment_reasons (tenant_id, code, name, description, adjustment_type, requires_approval, created_by)
SELECT 
    t.id,
    'EXPIRY',
    'Expired Goods',
    'Stock expired and disposed',
    'LOSS',
    FALSE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001';

INSERT INTO adjustment_reasons (tenant_id, code, name, description, adjustment_type, requires_approval, created_by)
SELECT 
    t.id,
    'THEFT',
    'Theft/Loss',
    'Stock lost due to theft or other reasons',
    'LOSS',
    TRUE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001';

INSERT INTO adjustment_reasons (tenant_id, code, name, description, adjustment_type, requires_approval, created_by)
SELECT 
    t.id,
    'FOUND',
    'Found Stock',
    'Stock found that was previously unaccounted',
    'GAIN',
    FALSE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001';

INSERT INTO adjustment_reasons (tenant_id, code, name, description, adjustment_type, requires_approval, created_by)
SELECT 
    t.id,
    'COUNT',
    'Cycle Count',
    'Stock adjustment from cycle count',
    'NEUTRAL',
    FALSE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'; 