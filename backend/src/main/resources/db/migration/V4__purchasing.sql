-- =============================================================================
-- V4__purchasing.sql - Purchasing tables for Inventory Management System
-- =============================================================================

-- =============================================================================
-- PURCHASE REQUESTS (Optional)
-- =============================================================================

-- Purchase request status
CREATE TYPE pr_status AS ENUM (
    'DRAFT',
    'SUBMITTED',
    'APPROVED',
    'REJECTED',
    'CONVERTED_TO_PO',
    'CANCELLED'
);

-- Purchase requests table
CREATE TABLE purchase_requests (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    pr_number VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    requester_id UUID NOT NULL REFERENCES users(id),
    department VARCHAR(100),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    requested_delivery_date DATE,
    status pr_status NOT NULL DEFAULT 'DRAFT',
    total_amount DECIMAL(19,4) DEFAULT 0,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, pr_number)
);

-- Purchase request lines
CREATE TABLE purchase_request_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    purchase_request_id UUID NOT NULL REFERENCES purchase_requests(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    description TEXT,
    quantity DECIMAL(15,4) NOT NULL,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    estimated_unit_price DECIMAL(19,4),
    estimated_total DECIMAL(19,4) GENERATED ALWAYS AS (quantity * COALESCE(estimated_unit_price, 0)) STORED,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- =============================================================================
-- PURCHASE ORDERS
-- =============================================================================

-- Purchase order status
CREATE TYPE po_status AS ENUM (
    'DRAFT',
    'APPROVED',
    'SENT',
    'ACKNOWLEDGED',
    'PARTIALLY_RECEIVED',
    'FULLY_RECEIVED',
    'CLOSED',
    'CANCELLED'
);

-- Purchase orders table
CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    po_number VARCHAR(50) NOT NULL,
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    purchase_request_id UUID REFERENCES purchase_requests(id),
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    expected_delivery_date DATE,
    delivery_address JSONB,
    billing_address JSONB,
    payment_terms VARCHAR(100),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    exchange_rate DECIMAL(19,6) DEFAULT 1,
    subtotal DECIMAL(19,4) DEFAULT 0,
    tax_amount DECIMAL(19,4) DEFAULT 0,
    discount_amount DECIMAL(19,4) DEFAULT 0,
    shipping_amount DECIMAL(19,4) DEFAULT 0,
    total_amount DECIMAL(19,4) DEFAULT 0,
    status po_status NOT NULL DEFAULT 'DRAFT',
    notes TEXT,
    internal_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, po_number)
);

-- Purchase order lines
CREATE TABLE purchase_order_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    description TEXT,
    quantity_ordered DECIMAL(15,4) NOT NULL,
    quantity_received DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_remaining DECIMAL(15,4) GENERATED ALWAYS AS (quantity_ordered - quantity_received) STORED,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    unit_price DECIMAL(19,4) NOT NULL,
    tax_rate DECIMAL(5,4) DEFAULT 0,
    discount_rate DECIMAL(5,4) DEFAULT 0,
    line_total DECIMAL(19,4) GENERATED ALWAYS AS (quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0)) * (1 + COALESCE(tax_rate, 0))) STORED,
    expected_delivery_date DATE,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(purchase_order_id, line_number)
);

-- =============================================================================
-- GOODS RECEIPT NOTES (GRN)
-- =============================================================================

-- GRN status
CREATE TYPE grn_status AS ENUM (
    'DRAFT',
    'RECEIVED',
    'PARTIALLY_RECEIVED',
    'CLOSED',
    'CANCELLED'
);

-- Goods receipt notes table
CREATE TABLE goods_receipt_notes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    grn_number VARCHAR(50) NOT NULL,
    purchase_order_id UUID NOT NULL REFERENCES purchase_orders(id),
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    receipt_date DATE NOT NULL DEFAULT CURRENT_DATE,
    receipt_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id),
    location_id UUID REFERENCES warehouse_locations(id),
    delivery_note_number VARCHAR(100),
    vehicle_number VARCHAR(50),
    driver_name VARCHAR(100),
    status grn_status NOT NULL DEFAULT 'DRAFT',
    total_quantity DECIMAL(15,4) DEFAULT 0,
    total_amount DECIMAL(19,4) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, grn_number)
);

-- GRN lines
CREATE TABLE goods_receipt_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    goods_receipt_id UUID NOT NULL REFERENCES goods_receipt_notes(id) ON DELETE CASCADE,
    purchase_order_line_id UUID NOT NULL REFERENCES purchase_order_lines(id),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    quantity_received DECIMAL(15,4) NOT NULL,
    quantity_accepted DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_rejected DECIMAL(15,4) NOT NULL DEFAULT 0,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    unit_price DECIMAL(19,4),
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    expiry_date DATE,
    production_date DATE,
    quality_status VARCHAR(20) NOT NULL DEFAULT 'ACCEPTED' CHECK (quality_status IN ('ACCEPTED', 'REJECTED', 'QUARANTINE')),
    rejection_reason TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(goods_receipt_id, line_number)
);

-- =============================================================================
-- SUPPLIER RETURNS
-- =============================================================================

-- Supplier return status
CREATE TYPE supplier_return_status AS ENUM (
    'DRAFT',
    'SUBMITTED',
    'APPROVED',
    'SENT',
    'RECEIVED_BY_SUPPLIER',
    'CREDITED',
    'CANCELLED'
);

-- Supplier returns table
CREATE TABLE supplier_returns (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    return_number VARCHAR(50) NOT NULL,
    supplier_id UUID NOT NULL REFERENCES suppliers(id),
    original_grn_id UUID REFERENCES goods_receipt_notes(id),
    return_date DATE NOT NULL DEFAULT CURRENT_DATE,
    return_reason VARCHAR(100),
    return_type VARCHAR(20) NOT NULL DEFAULT 'DEFECTIVE' CHECK (return_type IN ('DEFECTIVE', 'WRONG_ITEM', 'DAMAGED', 'OTHER')),
    status supplier_return_status NOT NULL DEFAULT 'DRAFT',
    total_quantity DECIMAL(15,4) DEFAULT 0,
    total_amount DECIMAL(19,4) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, return_number)
);

-- Supplier return lines
CREATE TABLE supplier_return_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    supplier_return_id UUID NOT NULL REFERENCES supplier_returns(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    quantity_returned DECIMAL(15,4) NOT NULL,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    unit_price DECIMAL(19,4),
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    return_reason TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(supplier_return_id, line_number)
);

-- =============================================================================
-- INDEXES
-- =============================================================================

-- Purchase request indexes
CREATE INDEX idx_purchase_requests_tenant_id ON purchase_requests(tenant_id);
CREATE INDEX idx_purchase_requests_pr_number ON purchase_requests(pr_number);
CREATE INDEX idx_purchase_requests_requester_id ON purchase_requests(requester_id);
CREATE INDEX idx_purchase_requests_status ON purchase_requests(status);
CREATE INDEX idx_purchase_requests_delivery_date ON purchase_requests(requested_delivery_date);

-- Purchase request line indexes
CREATE INDEX idx_purchase_request_lines_request_id ON purchase_request_lines(purchase_request_id);
CREATE INDEX idx_purchase_request_lines_product_id ON purchase_request_lines(product_id);

-- Purchase order indexes
CREATE INDEX idx_purchase_orders_tenant_id ON purchase_orders(tenant_id);
CREATE INDEX idx_purchase_orders_po_number ON purchase_orders(po_number);
CREATE INDEX idx_purchase_orders_supplier_id ON purchase_orders(supplier_id);
CREATE INDEX idx_purchase_orders_status ON purchase_orders(status);
CREATE INDEX idx_purchase_orders_order_date ON purchase_orders(order_date);
CREATE INDEX idx_purchase_orders_delivery_date ON purchase_orders(expected_delivery_date);

-- Purchase order line indexes
CREATE INDEX idx_purchase_order_lines_po_id ON purchase_order_lines(purchase_order_id);
CREATE INDEX idx_purchase_order_lines_product_id ON purchase_order_lines(product_id);
CREATE INDEX idx_purchase_order_lines_line_number ON purchase_order_lines(purchase_order_id, line_number);

-- GRN indexes
CREATE INDEX idx_goods_receipt_notes_tenant_id ON goods_receipt_notes(tenant_id);
CREATE INDEX idx_goods_receipt_notes_grn_number ON goods_receipt_notes(grn_number);
CREATE INDEX idx_goods_receipt_notes_po_id ON goods_receipt_notes(purchase_order_id);
CREATE INDEX idx_goods_receipt_notes_supplier_id ON goods_receipt_notes(supplier_id);
CREATE INDEX idx_goods_receipt_notes_warehouse_id ON goods_receipt_notes(warehouse_id);
CREATE INDEX idx_goods_receipt_notes_status ON goods_receipt_notes(status);
CREATE INDEX idx_goods_receipt_notes_receipt_date ON goods_receipt_notes(receipt_date);

-- GRN line indexes
CREATE INDEX idx_goods_receipt_lines_grn_id ON goods_receipt_lines(goods_receipt_id);
CREATE INDEX idx_goods_receipt_lines_po_line_id ON goods_receipt_lines(purchase_order_line_id);
CREATE INDEX idx_goods_receipt_lines_product_id ON goods_receipt_lines(product_id);
CREATE INDEX idx_goods_receipt_lines_line_number ON goods_receipt_lines(goods_receipt_id, line_number);

-- Supplier return indexes
CREATE INDEX idx_supplier_returns_tenant_id ON supplier_returns(tenant_id);
CREATE INDEX idx_supplier_returns_return_number ON supplier_returns(return_number);
CREATE INDEX idx_supplier_returns_supplier_id ON supplier_returns(supplier_id);
CREATE INDEX idx_supplier_returns_grn_id ON supplier_returns(original_grn_id);
CREATE INDEX idx_supplier_returns_status ON supplier_returns(status);
CREATE INDEX idx_supplier_returns_return_date ON supplier_returns(return_date);

-- Supplier return line indexes
CREATE INDEX idx_supplier_return_lines_return_id ON supplier_return_lines(supplier_return_id);
CREATE INDEX idx_supplier_return_lines_product_id ON supplier_return_lines(product_id);
CREATE INDEX idx_supplier_return_lines_line_number ON supplier_return_lines(supplier_return_id, line_number);

-- =============================================================================
-- TRIGGERS
-- =============================================================================

-- Create triggers for updated_at columns
CREATE TRIGGER update_purchase_requests_updated_at BEFORE UPDATE ON purchase_requests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_purchase_request_lines_updated_at BEFORE UPDATE ON purchase_request_lines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_purchase_orders_updated_at BEFORE UPDATE ON purchase_orders
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_purchase_order_lines_updated_at BEFORE UPDATE ON purchase_order_lines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_goods_receipt_notes_updated_at BEFORE UPDATE ON goods_receipt_notes
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_goods_receipt_lines_updated_at BEFORE UPDATE ON goods_receipt_lines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_supplier_returns_updated_at BEFORE UPDATE ON supplier_returns
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_supplier_return_lines_updated_at BEFORE UPDATE ON supplier_return_lines
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- =============================================================================
-- FUNCTIONS
-- =============================================================================

-- Function to update PO totals
CREATE OR REPLACE FUNCTION update_po_totals(p_po_id UUID)
RETURNS VOID AS $$
DECLARE
    v_subtotal DECIMAL(19,4);
    v_total DECIMAL(19,4);
BEGIN
    -- Calculate subtotal from lines
    SELECT COALESCE(SUM(line_total), 0)
    INTO v_subtotal
    FROM purchase_order_lines
    WHERE purchase_order_id = p_po_id;
    
    -- Update PO with calculated totals
    UPDATE purchase_orders
    SET subtotal = v_subtotal,
        total_amount = v_subtotal + COALESCE(tax_amount, 0) + COALESCE(shipping_amount, 0) - COALESCE(discount_amount, 0),
        updated_at = NOW(),
        version = version + 1
    WHERE id = p_po_id;
END;
$$ LANGUAGE plpgsql;

-- Function to update GRN totals
CREATE OR REPLACE FUNCTION update_grn_totals(p_grn_id UUID)
RETURNS VOID AS $$
DECLARE
    v_total_quantity DECIMAL(15,4);
    v_total_amount DECIMAL(19,4);
BEGIN
    -- Calculate totals from lines
    SELECT 
        COALESCE(SUM(quantity_received), 0),
        COALESCE(SUM(quantity_received * COALESCE(unit_price, 0)), 0)
    INTO v_total_quantity, v_total_amount
    FROM goods_receipt_lines
    WHERE goods_receipt_id = p_grn_id;
    
    -- Update GRN with calculated totals
    UPDATE goods_receipt_notes
    SET total_quantity = v_total_quantity,
        total_amount = v_total_amount,
        updated_at = NOW(),
        version = version + 1
    WHERE id = p_grn_id;
END;
$$ LANGUAGE plpgsql;

-- Function to receive goods and update inventory
CREATE OR REPLACE FUNCTION receive_goods(
    p_grn_id UUID,
    p_created_by UUID
)
RETURNS VOID AS $$
DECLARE
    v_grn_record RECORD;
    v_grn_line_record RECORD;
    v_movement_id UUID;
BEGIN
    -- Get GRN details
    SELECT * INTO v_grn_record
    FROM goods_receipt_notes
    WHERE id = p_grn_id;
    
    -- Process each GRN line
    FOR v_grn_line_record IN 
        SELECT * FROM goods_receipt_lines WHERE goods_receipt_id = p_grn_id
    LOOP
        -- Create stock movement for received goods
        SELECT create_stock_movement(
            v_grn_record.tenant_id,
            'RECEIVE'::movement_type,
            v_grn_line_record.product_id,
            v_grn_line_record.variant_id,
            NULL, -- from_warehouse_id
            NULL, -- from_location_id
            v_grn_record.warehouse_id,
            v_grn_record.location_id,
            v_grn_line_record.quantity_accepted,
            v_grn_line_record.unit_price,
            v_grn_line_record.lot_no,
            v_grn_line_record.serial_no,
            v_grn_line_record.expiry_date,
            'GRN',
            v_grn_record.id,
            v_grn_line_record.id,
            NULL, -- reason_code
            'Goods received from supplier',
            p_created_by
        ) INTO v_movement_id;
        
        -- Update PO line received quantity
        UPDATE purchase_order_lines
        SET quantity_received = quantity_received + v_grn_line_record.quantity_accepted,
            updated_at = NOW(),
            version = version + 1
        WHERE id = v_grn_line_record.purchase_order_line_id;
    END LOOP;
    
    -- Update GRN status
    UPDATE goods_receipt_notes
    SET status = CASE 
        WHEN EXISTS (
            SELECT 1 FROM purchase_order_lines pol
            JOIN goods_receipt_lines grl ON grl.purchase_order_line_id = pol.id
            WHERE pol.purchase_order_id = v_grn_record.purchase_order_id
            AND grl.quantity_received < pol.quantity_ordered
        ) THEN 'PARTIALLY_RECEIVED'::grn_status
        ELSE 'RECEIVED'::grn_status
    END,
    updated_at = NOW(),
    version = version + 1
    WHERE id = p_grn_id;
    
    -- Update PO status if fully received
    UPDATE purchase_orders
    SET status = CASE 
        WHEN NOT EXISTS (
            SELECT 1 FROM purchase_order_lines
            WHERE purchase_order_id = v_grn_record.purchase_order_id
            AND quantity_received < quantity_ordered
        ) THEN 'FULLY_RECEIVED'::po_status
        ELSE status
    END,
    updated_at = NOW(),
    version = version + 1
    WHERE id = v_grn_record.purchase_order_id;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Insert sample supplier
INSERT INTO suppliers (tenant_id, code, name, description, contact_person, email, phone, created_by)
SELECT 
    t.id,
    'SUP001',
    'ABC Electronics',
    'Electronics supplier',
    'John Supplier',
    'john@abcelectronics.com',
    '+1-555-0123',
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001';

-- Insert sample purchase order
INSERT INTO purchase_orders (tenant_id, po_number, supplier_id, order_date, expected_delivery_date, currency, created_by)
SELECT 
    t.id,
    'PO-2024-001',
    s.id,
    CURRENT_DATE,
    CURRENT_DATE + INTERVAL '7 days',
    'USD',
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
JOIN suppliers s ON s.code = 'SUP001' AND s.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'; 