-- =============================================================================
-- V2__master_data.sql - Master data tables for Inventory Management System
-- =============================================================================

-- =============================================================================
-- PRODUCT CATEGORIES & BRANDS
-- =============================================================================

CREATE TABLE IF NOT EXISTS product_categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    parent_id UUID REFERENCES product_categories(id),
    code VARCHAR(50),
    image_url VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

CREATE TABLE IF NOT EXISTS product_brands (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    logo_url VARCHAR(500),
    website VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, name)
);

-- =============================================================================
-- PRODUCTS & SKUs
-- =============================================================================

CREATE TABLE IF NOT EXISTS products (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    sku VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category_id UUID REFERENCES product_categories(id),
    brand_id UUID REFERENCES product_brands(id),
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    barcode VARCHAR(100),
    barcode_type VARCHAR(20) DEFAULT 'CODE128',
    weight DECIMAL(10,4),
    dimensions JSONB, -- {length, width, height, unit}
    image_urls TEXT[], -- Array of image URLs
    attributes JSONB, -- Flexible attributes storage
    cost_method VARCHAR(20) NOT NULL DEFAULT 'FIFO' CHECK (cost_method IN ('FIFO', 'LIFO', 'MOVING_AVG', 'STANDARD')),
    reorder_point DECIMAL(15,4) DEFAULT 0,
    min_stock DECIMAL(15,4) DEFAULT 0,
    max_stock DECIMAL(15,4) DEFAULT 0,
    lead_time_days INTEGER DEFAULT 0,
    tax_rate DECIMAL(5,4) DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'DISCONTINUED')),
    is_lot_tracked BOOLEAN NOT NULL DEFAULT FALSE,
    is_serial_tracked BOOLEAN NOT NULL DEFAULT FALSE,
    expiry_tracking BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, sku)
);

CREATE TABLE IF NOT EXISTS product_variants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_sku VARCHAR(100) NOT NULL,
    variant_name VARCHAR(255) NOT NULL,
    attributes JSONB, -- {color: "red", size: "L", etc.}
    barcode VARCHAR(100),
    weight DECIMAL(10,4),
    dimensions JSONB,
    image_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(product_id, variant_sku)
);

-- =============================================================================
-- WAREHOUSES & LOCATIONS
-- =============================================================================

CREATE TABLE IF NOT EXISTS warehouses (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    address JSONB, -- {street, city, state, country, postal_code}
    timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
    contact_info JSONB, -- {phone, email, manager}
    settings JSONB, -- {allow_negative_stock, auto_replenishment, etc.}
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

CREATE TABLE IF NOT EXISTS warehouse_locations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    parent_id UUID REFERENCES warehouse_locations(id),
    location_type VARCHAR(20) NOT NULL CHECK (location_type IN ('AISLE', 'RACK', 'BIN', 'ZONE')),
    coordinates JSONB, -- {x, y, z} for 3D positioning
    capacity DECIMAL(15,4),
    capacity_uom VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'MAINTENANCE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(warehouse_id, code)
);

-- =============================================================================
-- SUPPLIERS & CUSTOMERS
-- =============================================================================

CREATE TABLE IF NOT EXISTS suppliers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    contact_person VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(20),
    address JSONB,
    tax_id VARCHAR(100),
    payment_terms VARCHAR(100),
    credit_limit DECIMAL(15,2),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

CREATE TABLE IF NOT EXISTS customers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    contact_person VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(20),
    address JSONB,
    tax_id VARCHAR(100),
    payment_terms VARCHAR(100),
    credit_limit DECIMAL(15,2),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

-- =============================================================================
-- PRICE LISTS
-- =============================================================================

CREATE TABLE IF NOT EXISTS price_lists (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL CHECK (type IN ('BUY', 'SELL')),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    valid_from DATE NOT NULL DEFAULT CURRENT_DATE,
    valid_to DATE,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, code)
);

CREATE TABLE IF NOT EXISTS product_prices (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    price_list_id UUID NOT NULL REFERENCES price_lists(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    unit_price DECIMAL(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    valid_from DATE NOT NULL DEFAULT CURRENT_DATE,
    valid_to DATE,
    min_quantity DECIMAL(15,4) DEFAULT 1,
    max_quantity DECIMAL(15,4),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(price_list_id, product_id, variant_id, min_quantity)
);

-- =============================================================================
-- INDEXES
-- =============================================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_tenant_id') THEN
        CREATE INDEX idx_products_tenant_id ON products(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_sku') THEN
        CREATE INDEX idx_products_sku ON products(sku);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_category_id') THEN
        CREATE INDEX idx_products_category_id ON products(category_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_brand_id') THEN
        CREATE INDEX idx_products_brand_id ON products(brand_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_barcode') THEN
        CREATE INDEX idx_products_barcode ON products(barcode);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_status') THEN
        CREATE INDEX idx_products_status ON products(status);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_products_sku_tenant') THEN
        CREATE INDEX idx_products_sku_tenant ON products(tenant_id, sku);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_variants_product_id') THEN
        CREATE INDEX idx_product_variants_product_id ON product_variants(product_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_variants_variant_sku') THEN
        CREATE INDEX idx_product_variants_variant_sku ON product_variants(variant_sku);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_variants_barcode') THEN
        CREATE INDEX idx_product_variants_barcode ON product_variants(barcode);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_categories_tenant_id') THEN
        CREATE INDEX idx_product_categories_tenant_id ON product_categories(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_categories_parent_id') THEN
        CREATE INDEX idx_product_categories_parent_id ON product_categories(parent_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_categories_code') THEN
        CREATE INDEX idx_product_categories_code ON product_categories(code);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_brands_tenant_id') THEN
        CREATE INDEX idx_product_brands_tenant_id ON product_brands(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_brands_name') THEN
        CREATE INDEX idx_product_brands_name ON product_brands(name);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouses_tenant_id') THEN
        CREATE INDEX idx_warehouses_tenant_id ON warehouses(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouses_code') THEN
        CREATE INDEX idx_warehouses_code ON warehouses(code);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouses_status') THEN
        CREATE INDEX idx_warehouses_status ON warehouses(status);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouse_locations_warehouse_id') THEN
        CREATE INDEX idx_warehouse_locations_warehouse_id ON warehouse_locations(warehouse_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouse_locations_parent_id') THEN
        CREATE INDEX idx_warehouse_locations_parent_id ON warehouse_locations(parent_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouse_locations_code') THEN
        CREATE INDEX idx_warehouse_locations_code ON warehouse_locations(warehouse_id, code);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_warehouse_locations_type') THEN
        CREATE INDEX idx_warehouse_locations_type ON warehouse_locations(location_type);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_suppliers_tenant_id') THEN
        CREATE INDEX idx_suppliers_tenant_id ON suppliers(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_suppliers_code') THEN
        CREATE INDEX idx_suppliers_code ON suppliers(code);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_suppliers_name') THEN
        CREATE INDEX idx_suppliers_name ON suppliers(name);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_suppliers_status') THEN
        CREATE INDEX idx_suppliers_status ON suppliers(status);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_customers_tenant_id') THEN
        CREATE INDEX idx_customers_tenant_id ON customers(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_customers_code') THEN
        CREATE INDEX idx_customers_code ON customers(code);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_customers_name') THEN
        CREATE INDEX idx_customers_name ON customers(name);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_customers_status') THEN
        CREATE INDEX idx_customers_status ON customers(status);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_price_lists_tenant_id') THEN
        CREATE INDEX idx_price_lists_tenant_id ON price_lists(tenant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_price_lists_code') THEN
        CREATE INDEX idx_price_lists_code ON price_lists(code);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_price_lists_type') THEN
        CREATE INDEX idx_price_lists_type ON price_lists(type);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_price_lists_currency') THEN
        CREATE INDEX idx_price_lists_currency ON price_lists(currency);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_prices_price_list_id') THEN
        CREATE INDEX idx_product_prices_price_list_id ON product_prices(price_list_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_prices_product_id') THEN
        CREATE INDEX idx_product_prices_product_id ON product_prices(product_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_prices_variant_id') THEN
        CREATE INDEX idx_product_prices_variant_id ON product_prices(variant_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'idx_product_prices_validity') THEN
        CREATE INDEX idx_product_prices_validity ON product_prices(valid_from, valid_to);
    END IF;
END $$;

-- =============================================================================
-- TRIGGERS
-- =============================================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_product_categories_updated_at') THEN
        CREATE TRIGGER update_product_categories_updated_at BEFORE UPDATE ON product_categories
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_product_brands_updated_at') THEN
        CREATE TRIGGER update_product_brands_updated_at BEFORE UPDATE ON product_brands
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_products_updated_at') THEN
        CREATE TRIGGER update_products_updated_at BEFORE UPDATE ON products
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_product_variants_updated_at') THEN
        CREATE TRIGGER update_product_variants_updated_at BEFORE UPDATE ON product_variants
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_warehouses_updated_at') THEN
        CREATE TRIGGER update_warehouses_updated_at BEFORE UPDATE ON warehouses
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_warehouse_locations_updated_at') THEN
        CREATE TRIGGER update_warehouse_locations_updated_at BEFORE UPDATE ON warehouse_locations
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_suppliers_updated_at') THEN
        CREATE TRIGGER update_suppliers_updated_at BEFORE UPDATE ON suppliers
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_customers_updated_at') THEN
        CREATE TRIGGER update_customers_updated_at BEFORE UPDATE ON customers
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_price_lists_updated_at') THEN
        CREATE TRIGGER update_price_lists_updated_at BEFORE UPDATE ON price_lists
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_product_prices_updated_at') THEN
        CREATE TRIGGER update_product_prices_updated_at BEFORE UPDATE ON product_prices
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
END $$;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Insert default categories
INSERT INTO product_categories (tenant_id, name, description, code, sort_order, created_by)
SELECT 
    t.id,
    'Electronics',
    'Electronic devices and components',
    'ELEC',
    1,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM product_categories pc
      WHERE pc.tenant_id = t.id AND pc.code = 'ELEC'
  );

INSERT INTO product_categories (tenant_id, name, description, code, sort_order, created_by)
SELECT 
    t.id,
    'Clothing',
    'Apparel and accessories',
    'CLOTH',
    2,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM product_categories pc
      WHERE pc.tenant_id = t.id AND pc.code = 'CLOTH'
  );

INSERT INTO product_categories (tenant_id, name, description, code, sort_order, created_by)
SELECT 
    t.id,
    'Home & Garden',
    'Home improvement and garden supplies',
    'HOME',
    3,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM product_categories pc
      WHERE pc.tenant_id = t.id AND pc.code = 'HOME'
  );

-- Insert default brands
INSERT INTO product_brands (tenant_id, name, description, created_by)
SELECT 
    t.id,
    'Generic',
    'Generic brand products',
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM product_brands pb
      WHERE pb.tenant_id = t.id AND pb.name = 'Generic'
  );

INSERT INTO product_brands (tenant_id, name, description, created_by)
SELECT 
    t.id,
    'Premium',
    'Premium quality products',
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM product_brands pb
      WHERE pb.tenant_id = t.id AND pb.name = 'Premium'
  );

-- Insert default warehouse
INSERT INTO warehouses (tenant_id, code, name, description, timezone, created_by)
SELECT 
    t.id,
    'WH001',
    'Main Warehouse',
    'Primary warehouse for all inventory',
    'UTC',
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM warehouses w2
      WHERE w2.tenant_id = t.id AND w2.code = 'WH001'
  );

-- Insert default warehouse locations
INSERT INTO warehouse_locations (warehouse_id, code, name, description, location_type, created_by)
SELECT 
    w.id,
    'A001',
    'Aisle A',
    'Main aisle for electronics',
    'AISLE',
    u.id
FROM warehouses w
JOIN users u ON u.email = 'admin@inventory.com'
JOIN tenants t ON w.tenant_id = t.id AND u.tenant_id = t.id
WHERE w.code = 'WH001' AND t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM warehouse_locations wl
      WHERE wl.warehouse_id = w.id AND wl.code = 'A001'
  );

INSERT INTO warehouse_locations (warehouse_id, code, name, description, location_type, parent_id, created_by)
SELECT 
    w.id,
    'R001',
    'Rack 1',
    'First rack in Aisle A',
    'RACK',
    l.id,
    u.id
FROM warehouses w
JOIN warehouse_locations l ON l.warehouse_id = w.id AND l.code = 'A001'
JOIN users u ON u.email = 'admin@inventory.com'
JOIN tenants t ON w.tenant_id = t.id AND u.tenant_id = t.id
WHERE w.code = 'WH001' AND t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM warehouse_locations wl
      WHERE wl.warehouse_id = w.id AND wl.code = 'R001'
  );

INSERT INTO warehouse_locations (warehouse_id, code, name, description, location_type, parent_id, created_by)
SELECT 
    w.id,
    'B001',
    'Bin 1',
    'First bin in Rack 1',
    'BIN',
    l.id,
    u.id
FROM warehouses w
JOIN warehouse_locations l ON l.warehouse_id = w.id AND l.code = 'R001'
JOIN users u ON u.email = 'admin@inventory.com'
JOIN tenants t ON w.tenant_id = t.id AND u.tenant_id = t.id
WHERE w.code = 'WH001' AND t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM warehouse_locations wl
      WHERE wl.warehouse_id = w.id AND wl.code = 'B001'
  );

-- Insert default price lists
INSERT INTO price_lists (tenant_id, code, name, description, type, currency, is_default, created_by)
SELECT 
    t.id,
    'BUY001',
    'Default Buy Price List',
    'Default price list for purchasing',
    'BUY',
    'USD',
    TRUE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM price_lists pl
      WHERE pl.tenant_id = t.id AND pl.code = 'BUY001'
  );

INSERT INTO price_lists (tenant_id, code, name, description, type, currency, is_default, created_by)
SELECT 
    t.id,
    'SELL001',
    'Default Sell Price List',
    'Default price list for sales',
    'SELL',
    'USD',
    TRUE,
    u.id
FROM tenants t
JOIN users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM price_lists pl
      WHERE pl.tenant_id = t.id AND pl.code = 'SELL001'
  );