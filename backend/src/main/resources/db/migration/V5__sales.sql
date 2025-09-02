-- =============================================================================
-- V5__sales.sql - Sales and fulfillment tables for Inventory Management System
-- =============================================================================

-- =============================================================================
-- SALES ORDERS
-- =============================================================================

-- Sales order status enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'so_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.so_status AS ENUM (
        'DRAFT','CONFIRMED','ALLOCATED','PICKING','PICKED',
        'PACKING','PACKED','SHIPPED','DELIVERED','CANCELLED','RETURNED'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'DRAFT','CONFIRMED','ALLOCATED','PICKING','PICKED',
    'PACKING','PACKED','SHIPPED','DELIVERED','CANCELLED','RETURNED'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'so_status'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.so_status ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Sales orders table (idempotent)
CREATE TABLE IF NOT EXISTS public.sales_orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    so_number VARCHAR(50) NOT NULL,
    customer_id UUID NOT NULL REFERENCES customers(id),
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    order_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    required_delivery_date DATE,
    promised_delivery_date DATE,
    shipping_address JSONB,
    billing_address JSONB,
    payment_terms VARCHAR(100),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    exchange_rate DECIMAL(19,6) DEFAULT 1,
    subtotal DECIMAL(19,4) DEFAULT 0,
    tax_amount DECIMAL(19,4) DEFAULT 0,
    discount_amount DECIMAL(19,4) DEFAULT 0,
    shipping_amount DECIMAL(19,4) DEFAULT 0,
    total_amount DECIMAL(19,4) DEFAULT 0,
    status so_status NOT NULL DEFAULT 'DRAFT',
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    source VARCHAR(50) DEFAULT 'MANUAL', -- MANUAL, WEBSITE, EDI, etc.
    notes TEXT,
    internal_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_sales_orders_tenant_so_number'
  ) THEN
    ALTER TABLE public.sales_orders
      ADD CONSTRAINT uq_sales_orders_tenant_so_number
      UNIQUE (tenant_id, so_number);
  END IF;
END $$;

-- Sales order lines (idempotent)
CREATE TABLE IF NOT EXISTS public.sales_order_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    sales_order_id UUID NOT NULL REFERENCES sales_orders(id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    description TEXT,
    quantity_ordered DECIMAL(15,4) NOT NULL,
    quantity_allocated DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_picked DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_packed DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_shipped DECIMAL(15,4) NOT NULL DEFAULT 0,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    unit_price DECIMAL(19,4) NOT NULL,
    tax_rate DECIMAL(5,4) DEFAULT 0,
    discount_rate DECIMAL(5,4) DEFAULT 0,
    line_total DECIMAL(19,4) GENERATED ALWAYS AS (quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0)) * (1 + COALESCE(tax_rate, 0))) STORED,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_sales_order_lines_so_line_number'
  ) THEN
    ALTER TABLE public.sales_order_lines
      ADD CONSTRAINT uq_sales_order_lines_so_line_number
      UNIQUE (sales_order_id, line_number);
  END IF;
END $$;

-- =============================================================================
-- PICK TASKS
-- =============================================================================

-- Pick task status enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'pick_task_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.pick_task_status AS ENUM (
        'DRAFT','ASSIGNED','IN_PROGRESS','COMPLETED','CANCELLED'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'DRAFT','ASSIGNED','IN_PROGRESS','COMPLETED','CANCELLED'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'pick_task_status'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.pick_task_status ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Pick task types enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'pick_task_type' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.pick_task_type AS ENUM (
        'SINGLE_ORDER','WAVE_PICKING','BATCH_PICKING'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'SINGLE_ORDER','WAVE_PICKING','BATCH_PICKING'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'pick_task_type'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.pick_task_type ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Pick tasks table (idempotent)
CREATE TABLE IF NOT EXISTS public.pick_tasks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    pick_task_number VARCHAR(50) NOT NULL,
    pick_task_type pick_task_type NOT NULL DEFAULT 'SINGLE_ORDER',
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    assigned_to UUID REFERENCES users(id),
    assigned_at TIMESTAMPTZ,
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    status pick_task_status NOT NULL DEFAULT 'DRAFT',
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    total_lines INTEGER DEFAULT 0,
    total_quantity DECIMAL(15,4) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pick_tasks_tenant_pick_number'
  ) THEN
    ALTER TABLE public.pick_tasks
      ADD CONSTRAINT uq_pick_tasks_tenant_pick_number
      UNIQUE (tenant_id, pick_task_number);
  END IF;
END $$;

-- Pick task lines (idempotent)
CREATE TABLE IF NOT EXISTS public.pick_task_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pick_task_id UUID NOT NULL REFERENCES pick_tasks(id) ON DELETE CASCADE,
    sales_order_line_id UUID NOT NULL REFERENCES sales_order_lines(id),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    quantity_to_pick DECIMAL(15,4) NOT NULL,
    quantity_picked DECIMAL(15,4) NOT NULL DEFAULT 0,
    quantity_remaining DECIMAL(15,4) GENERATED ALWAYS AS (quantity_to_pick - quantity_picked) STORED,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    suggested_warehouse_id UUID REFERENCES warehouses(id),
    suggested_location_id UUID REFERENCES warehouse_locations(id),
    suggested_lot_no VARCHAR(100),
    suggested_serial_no VARCHAR(100),
    actual_warehouse_id UUID REFERENCES warehouses(id),
    actual_location_id UUID REFERENCES warehouse_locations(id),
    actual_lot_no VARCHAR(100),
    actual_serial_no VARCHAR(100),
    picked_at TIMESTAMPTZ,
    picked_by UUID REFERENCES users(id),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pick_task_lines_task_line_number'
  ) THEN
    ALTER TABLE public.pick_task_lines
      ADD CONSTRAINT uq_pick_task_lines_task_line_number
      UNIQUE (pick_task_id, line_number);
  END IF;
END $$;

-- Pick waves (for multiple orders) (idempotent)
CREATE TABLE IF NOT EXISTS public.pick_waves (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    wave_number VARCHAR(50) NOT NULL,
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    wave_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED' CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    total_orders INTEGER DEFAULT 0,
    total_lines INTEGER DEFAULT 0,
    total_quantity DECIMAL(15,4) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pick_waves_tenant_wave_number'
  ) THEN
    ALTER TABLE public.pick_waves
      ADD CONSTRAINT uq_pick_waves_tenant_wave_number
      UNIQUE (tenant_id, wave_number);
  END IF;
END $$;

-- Pick wave orders (idempotent)
CREATE TABLE IF NOT EXISTS public.pick_wave_orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pick_wave_id UUID NOT NULL REFERENCES pick_waves(id) ON DELETE CASCADE,
    sales_order_id UUID NOT NULL REFERENCES sales_orders(id),
    sequence_number INTEGER NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pick_wave_orders_wave_so'
  ) THEN
    ALTER TABLE public.pick_wave_orders
      ADD CONSTRAINT uq_pick_wave_orders_wave_so
      UNIQUE (pick_wave_id, sales_order_id);
  END IF;
END $$;

-- =============================================================================
-- PACKING & SHIPPING
-- =============================================================================

-- Pack status enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'pack_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.pack_status AS ENUM (
        'DRAFT','IN_PROGRESS','COMPLETED','CANCELLED'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'DRAFT','IN_PROGRESS','COMPLETED','CANCELLED'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'pack_status'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.pack_status ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Pack operations table (idempotent)
CREATE TABLE IF NOT EXISTS public.pack_operations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    pack_number VARCHAR(50) NOT NULL,
    sales_order_id UUID NOT NULL REFERENCES sales_orders(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    pack_date DATE NOT NULL DEFAULT CURRENT_DATE,
    pack_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    packed_by UUID REFERENCES users(id),
    status pack_status NOT NULL DEFAULT 'DRAFT',
    total_packages INTEGER DEFAULT 0,
    total_weight DECIMAL(10,4) DEFAULT 0,
    weight_uom VARCHAR(20) DEFAULT 'KG',
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pack_operations_tenant_pack_number'
  ) THEN
    ALTER TABLE public.pack_operations
      ADD CONSTRAINT uq_pack_operations_tenant_pack_number
      UNIQUE (tenant_id, pack_number);
  END IF;
END $$;

-- Pack packages (idempotent)
CREATE TABLE IF NOT EXISTS public.pack_packages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pack_operation_id UUID NOT NULL REFERENCES pack_operations(id) ON DELETE CASCADE,
    package_number VARCHAR(50) NOT NULL,
    package_type VARCHAR(50) DEFAULT 'BOX',
    dimensions JSONB, -- {length, width, height, unit}
    weight DECIMAL(10,4),
    weight_uom VARCHAR(20) DEFAULT 'KG',
    tracking_number VARCHAR(100),
    carrier_code VARCHAR(50),
    service_code VARCHAR(50),
    shipping_label_url VARCHAR(500),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_pack_packages_op_package_number'
  ) THEN
    ALTER TABLE public.pack_packages
      ADD CONSTRAINT uq_pack_packages_op_package_number
      UNIQUE (pack_operation_id, package_number);
  END IF;
END $$;

-- Pack package contents (idempotent)
CREATE TABLE IF NOT EXISTS public.pack_package_contents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pack_package_id UUID NOT NULL REFERENCES pack_packages(id) ON DELETE CASCADE,
    sales_order_line_id UUID NOT NULL REFERENCES sales_order_lines(id),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    quantity_packed DECIMAL(15,4) NOT NULL,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    lot_no VARCHAR(100),
    serial_no VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Shipping table (idempotent)
CREATE TABLE IF NOT EXISTS public.shipping (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    shipment_number VARCHAR(50) NOT NULL,
    pack_operation_id UUID NOT NULL REFERENCES pack_operations(id),
    sales_order_id UUID NOT NULL REFERENCES sales_orders(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    ship_date DATE NOT NULL DEFAULT CURRENT_DATE,
    ship_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    shipped_by UUID REFERENCES users(id),
    carrier_code VARCHAR(50),
    service_code VARCHAR(50),
    tracking_number VARCHAR(100),
    estimated_delivery_date DATE,
    actual_delivery_date DATE,
    shipping_cost DECIMAL(19,4),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_shipping_tenant_shipment_number'
  ) THEN
    ALTER TABLE public.shipping
      ADD CONSTRAINT uq_shipping_tenant_shipment_number
      UNIQUE (tenant_id, shipment_number);
  END IF;
END $$;

-- =============================================================================
-- CUSTOMER RETURNS (RMA)
-- =============================================================================

-- RMA status enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'rma_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.rma_status AS ENUM (
        'DRAFT','SUBMITTED','APPROVED','RECEIVED','PROCESSED','COMPLETED','CANCELLED'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'DRAFT','SUBMITTED','APPROVED','RECEIVED','PROCESSED','COMPLETED','CANCELLED'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'rma_status'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.rma_status ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Return reason enum (idempotent, version-safe)
DO $$
DECLARE v text;
BEGIN
  -- Create the enum if it doesn't exist
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'return_reason' AND n.nspname = 'public'
  ) THEN
    EXECUTE $sql$
      CREATE TYPE public.return_reason AS ENUM (
        'DEFECTIVE','WRONG_ITEM','DAMAGED_IN_TRANSIT','NOT_AS_DESCRIBED',
        'SIZE_ISSUE','QUALITY_ISSUE','CUSTOMER_CHANGE_MIND','OTHER'
      )
    $sql$;
  END IF;

  -- Ensure all labels exist (in case the type already existed)
  FOREACH v IN ARRAY ARRAY[
    'DEFECTIVE','WRONG_ITEM','DAMAGED_IN_TRANSIT','NOT_AS_DESCRIBED',
    'SIZE_ISSUE','QUALITY_ISSUE','CUSTOMER_CHANGE_MIND','OTHER'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1
      FROM pg_enum e
      JOIN pg_type t ON t.oid = e.enumtypid
      JOIN pg_namespace n ON n.oid = t.typnamespace
      WHERE t.typname = 'return_reason'
        AND n.nspname = 'public'
        AND e.enumlabel = v
    ) THEN
      EXECUTE format('ALTER TYPE public.return_reason ADD VALUE %L', v);
    END IF;
  END LOOP;
END $$;

-- Customer returns table (idempotent)
CREATE TABLE IF NOT EXISTS public.customer_returns (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    rma_number VARCHAR(50) NOT NULL,
    sales_order_id UUID NOT NULL REFERENCES sales_orders(id),
    customer_id UUID NOT NULL REFERENCES customers(id),
    return_date DATE NOT NULL DEFAULT CURRENT_DATE,
    return_reason return_reason NOT NULL,
    return_reason_description TEXT,
    return_type VARCHAR(20) NOT NULL DEFAULT 'GOODS' CHECK (return_type IN ('GOODS', 'DAMAGED')),
    status rma_status NOT NULL DEFAULT 'DRAFT',
    total_quantity DECIMAL(15,4) DEFAULT 0,
    total_amount DECIMAL(19,4) DEFAULT 0,
    refund_amount DECIMAL(19,4) DEFAULT 0,
    refund_method VARCHAR(50),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_customer_returns_tenant_rma_number'
  ) THEN
    ALTER TABLE public.customer_returns
      ADD CONSTRAINT uq_customer_returns_tenant_rma_number
      UNIQUE (tenant_id, rma_number);
  END IF;
END $$;

-- Customer return lines (idempotent)
CREATE TABLE IF NOT EXISTS public.customer_return_lines (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    customer_return_id UUID NOT NULL REFERENCES customer_returns(id) ON DELETE CASCADE,
    sales_order_line_id UUID NOT NULL REFERENCES sales_order_lines(id),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    variant_id UUID REFERENCES product_variants(id),
    line_number INTEGER NOT NULL,
    quantity_returned DECIMAL(15,4) NOT NULL,
    quantity_received DECIMAL(15,4) NOT NULL DEFAULT 0,
    uom VARCHAR(20) NOT NULL DEFAULT 'PCS',
    unit_price DECIMAL(19,4),
    return_reason return_reason,
    return_reason_description TEXT,
    condition VARCHAR(20) NOT NULL DEFAULT 'GOOD' CHECK (condition IN ('GOOD', 'DAMAGED', 'USED')),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    version INTEGER NOT NULL DEFAULT 1
);

-- Ensure unique constraint exists
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint
    WHERE conname = 'uq_customer_return_lines_return_line_number'
  ) THEN
    ALTER TABLE public.customer_return_lines
      ADD CONSTRAINT uq_customer_return_lines_return_line_number
      UNIQUE (customer_return_id, line_number);
  END IF;
END $$;

-- =============================================================================
-- INDEXES
-- =============================================================================

-- Sales order indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_sales_orders_tenant_id ON public.sales_orders(tenant_id);
CREATE INDEX IF NOT EXISTS idx_sales_orders_so_number ON public.sales_orders(so_number);
CREATE INDEX IF NOT EXISTS idx_sales_orders_customer_id ON public.sales_orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_sales_orders_status ON public.sales_orders(status);
CREATE INDEX IF NOT EXISTS idx_sales_orders_order_date ON public.sales_orders(order_date);
CREATE INDEX IF NOT EXISTS idx_sales_orders_delivery_date ON public.sales_orders(required_delivery_date);
CREATE INDEX IF NOT EXISTS idx_sales_orders_priority ON public.sales_orders(priority);

-- Sales order line indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_sales_order_lines_so_id ON public.sales_order_lines(sales_order_id);
CREATE INDEX IF NOT EXISTS idx_sales_order_lines_product_id ON public.sales_order_lines(product_id);
CREATE INDEX IF NOT EXISTS idx_sales_order_lines_line_number ON public.sales_order_lines(sales_order_id, line_number);

-- Pick task indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pick_tasks_tenant_id ON public.pick_tasks(tenant_id);
CREATE INDEX IF NOT EXISTS idx_pick_tasks_pick_number ON public.pick_tasks(pick_task_number);
CREATE INDEX IF NOT EXISTS idx_pick_tasks_warehouse_id ON public.pick_tasks(warehouse_id);
CREATE INDEX IF NOT EXISTS idx_pick_tasks_assigned_to ON public.pick_tasks(assigned_to);
CREATE INDEX IF NOT EXISTS idx_pick_tasks_status ON public.pick_tasks(status);
CREATE INDEX IF NOT EXISTS idx_pick_tasks_type ON public.pick_tasks(pick_task_type);

-- Pick task line indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pick_task_lines_task_id ON public.pick_task_lines(pick_task_id);
CREATE INDEX IF NOT EXISTS idx_pick_task_lines_so_line_id ON public.pick_task_lines(sales_order_line_id);
CREATE INDEX IF NOT EXISTS idx_pick_task_lines_product_id ON public.pick_task_lines(product_id);
CREATE INDEX IF NOT EXISTS idx_pick_task_lines_line_number ON public.pick_task_lines(pick_task_id, line_number);

-- Pick wave indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pick_waves_tenant_id ON public.pick_waves(tenant_id);
CREATE INDEX IF NOT EXISTS idx_pick_waves_wave_number ON public.pick_waves(wave_number);
CREATE INDEX IF NOT EXISTS idx_pick_waves_warehouse_id ON public.pick_waves(warehouse_id);
CREATE INDEX IF NOT EXISTS idx_pick_waves_status ON public.pick_waves(status);
CREATE INDEX IF NOT EXISTS idx_pick_waves_date ON public.pick_waves(wave_date);

-- Pick wave order indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pick_wave_orders_wave_id ON public.pick_wave_orders(pick_wave_id);
CREATE INDEX IF NOT EXISTS idx_pick_wave_orders_so_id ON public.pick_wave_orders(sales_order_id);

-- Pack operation indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pack_operations_tenant_id ON public.pack_operations(tenant_id);
CREATE INDEX IF NOT EXISTS idx_pack_operations_pack_number ON public.pack_operations(pack_number);
CREATE INDEX IF NOT EXISTS idx_pack_operations_so_id ON public.pack_operations(sales_order_id);
CREATE INDEX IF NOT EXISTS idx_pack_operations_warehouse_id ON public.pack_operations(warehouse_id);
CREATE INDEX IF NOT EXISTS idx_pack_operations_status ON public.pack_operations(status);

-- Pack package indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pack_packages_pack_op_id ON public.pack_packages(pack_operation_id);
CREATE INDEX IF NOT EXISTS idx_pack_packages_package_number ON public.pack_packages(pack_operation_id, package_number);
CREATE INDEX IF NOT EXISTS idx_pack_packages_tracking ON public.pack_packages(tracking_number);

-- Pack package content indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_pack_package_contents_package_id ON public.pack_package_contents(pack_package_id);
CREATE INDEX IF NOT EXISTS idx_pack_package_contents_so_line_id ON public.pack_package_contents(sales_order_line_id);

-- Shipping indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_shipping_tenant_id ON public.shipping(tenant_id);
CREATE INDEX IF NOT EXISTS idx_shipping_shipment_number ON public.shipping(shipment_number);
CREATE INDEX IF NOT EXISTS idx_shipping_pack_op_id ON public.shipping(pack_operation_id);
CREATE INDEX IF NOT EXISTS idx_shipping_so_id ON public.shipping(sales_order_id);
CREATE INDEX IF NOT EXISTS idx_shipping_tracking ON public.shipping(tracking_number);
CREATE INDEX IF NOT EXISTS idx_shipping_carrier ON public.shipping(carrier_code);

-- Customer return indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_customer_returns_tenant_id ON public.customer_returns(tenant_id);
CREATE INDEX IF NOT EXISTS idx_customer_returns_rma_number ON public.customer_returns(rma_number);
CREATE INDEX IF NOT EXISTS idx_customer_returns_so_id ON public.customer_returns(sales_order_id);
CREATE INDEX IF NOT EXISTS idx_customer_returns_customer_id ON public.customer_returns(customer_id);
CREATE INDEX IF NOT EXISTS idx_customer_returns_status ON public.customer_returns(status);
CREATE INDEX IF NOT EXISTS idx_customer_returns_reason ON public.customer_returns(return_reason);

-- Customer return line indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_customer_return_lines_return_id ON public.customer_return_lines(customer_return_id);
CREATE INDEX IF NOT EXISTS idx_customer_return_lines_so_line_id ON public.customer_return_lines(sales_order_line_id);
CREATE INDEX IF NOT EXISTS idx_customer_return_lines_line_number ON public.customer_return_lines(customer_return_id, line_number);

-- =============================================================================
-- TRIGGERS
-- =============================================================================

-- Create triggers for updated_at columns (idempotent)
DROP TRIGGER IF EXISTS update_sales_orders_updated_at ON public.sales_orders;
CREATE TRIGGER update_sales_orders_updated_at BEFORE UPDATE ON public.sales_orders
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_sales_order_lines_updated_at ON public.sales_order_lines;
CREATE TRIGGER update_sales_order_lines_updated_at BEFORE UPDATE ON public.sales_order_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pick_tasks_updated_at ON public.pick_tasks;
CREATE TRIGGER update_pick_tasks_updated_at BEFORE UPDATE ON public.pick_tasks
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pick_task_lines_updated_at ON public.pick_task_lines;
CREATE TRIGGER update_pick_task_lines_updated_at BEFORE UPDATE ON public.pick_task_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pick_waves_updated_at ON public.pick_waves;
CREATE TRIGGER update_pick_waves_updated_at BEFORE UPDATE ON public.pick_waves
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pick_wave_orders_updated_at ON public.pick_wave_orders;
CREATE TRIGGER update_pick_wave_orders_updated_at BEFORE UPDATE ON public.pick_wave_orders
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pack_operations_updated_at ON public.pack_operations;
CREATE TRIGGER update_pack_operations_updated_at BEFORE UPDATE ON public.pack_operations
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pack_packages_updated_at ON public.pack_packages;
CREATE TRIGGER update_pack_packages_updated_at BEFORE UPDATE ON public.pack_packages
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_pack_package_contents_updated_at ON public.pack_package_contents;
CREATE TRIGGER update_pack_package_contents_updated_at BEFORE UPDATE ON public.pack_package_contents
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_shipping_updated_at ON public.shipping;
CREATE TRIGGER update_shipping_updated_at BEFORE UPDATE ON public.shipping
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_customer_returns_updated_at ON public.customer_returns;
CREATE TRIGGER update_customer_returns_updated_at BEFORE UPDATE ON public.customer_returns
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_customer_return_lines_updated_at ON public.customer_return_lines;
CREATE TRIGGER update_customer_return_lines_updated_at BEFORE UPDATE ON public.customer_return_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

-- =============================================================================
-- FUNCTIONS
-- =============================================================================

-- Function to update SO totals (schema-qualified)
CREATE OR REPLACE FUNCTION public.update_so_totals(p_so_id UUID)
RETURNS VOID AS $$
DECLARE
    v_subtotal DECIMAL(19,4);
    v_total DECIMAL(19,4);
BEGIN
    -- Calculate subtotal from lines
    SELECT COALESCE(SUM(line_total), 0)
    INTO v_subtotal
    FROM public.sales_order_lines
    WHERE sales_order_id = p_so_id;
    
    -- Update SO with calculated totals
    UPDATE public.sales_orders
    SET subtotal = v_subtotal,
        total_amount = v_subtotal + COALESCE(tax_amount, 0) + COALESCE(shipping_amount, 0) - COALESCE(discount_amount, 0),
        updated_at = NOW(),
        version = version + 1
    WHERE id = p_so_id;
END;
$$ LANGUAGE plpgsql;

-- Function to allocate stock for sales order (schema-qualified)
CREATE OR REPLACE FUNCTION public.allocate_stock_for_so(
    p_so_id UUID,
    p_created_by UUID
)
RETURNS VOID AS $$
DECLARE
    v_so_line_record RECORD;
    v_available_stock DECIMAL(15,4);
    v_stock_item_record RECORD;
    v_reservation_id UUID;
    v_allocation_id UUID;
BEGIN
    -- Process each SO line
    FOR v_so_line_record IN 
        SELECT * FROM public.sales_order_lines WHERE sales_order_id = p_so_id
    LOOP
        -- Find available stock
        SELECT si.id, si.qty_available, si.warehouse_id, si.location_id, si.lot_no, si.serial_no
        INTO v_stock_item_record
        FROM public.stock_items si
        WHERE si.tenant_id = (SELECT tenant_id FROM public.sales_orders WHERE id = p_so_id)
          AND si.product_id = v_so_line_record.product_id
          AND COALESCE(si.variant_id, '00000000-0000-0000-0000-000000000000') = COALESCE(v_so_line_record.variant_id, '00000000-0000-0000-0000-000000000000')
          AND si.qty_available > 0
          AND si.status = 'ACTIVE'
        ORDER BY si.qty_available DESC
        LIMIT 1;
        
        IF v_stock_item_record.id IS NOT NULL THEN
            -- Create stock reservation
            INSERT INTO public.stock_reservations (
                tenant_id, product_id, variant_id, warehouse_id, location_id,
                lot_no, serial_no, quantity, reference_type, reference_id,
                reference_line_id, created_by
            ) VALUES (
                (SELECT tenant_id FROM public.sales_orders WHERE id = p_so_id),
                v_so_line_record.product_id,
                v_so_line_record.variant_id,
                v_stock_item_record.warehouse_id,
                v_stock_item_record.location_id,
                v_stock_item_record.lot_no,
                v_stock_item_record.serial_no,
                LEAST(v_so_line_record.quantity_ordered, v_stock_item_record.qty_available),
                'SO',
                p_so_id,
                v_so_line_record.id,
                p_created_by
            ) RETURNING id INTO v_reservation_id;
            
            -- Create stock allocation
            INSERT INTO public.stock_allocations (
                tenant_id, reservation_id, product_id, variant_id,
                warehouse_id, location_id, lot_no, serial_no,
                quantity, unit_cost, reference_type, reference_id,
                reference_line_id, created_by
            ) VALUES (
                (SELECT tenant_id FROM public.sales_orders WHERE id = p_so_id),
                v_reservation_id,
                v_so_line_record.product_id,
                v_so_line_record.variant_id,
                v_stock_item_record.warehouse_id,
                v_stock_item_record.location_id,
                v_stock_item_record.lot_no,
                v_stock_item_record.serial_no,
                LEAST(v_so_line_record.quantity_ordered, v_stock_item_record.qty_available),
                v_stock_item_record.unit_cost,
                'SO',
                p_so_id,
                v_so_line_record.id,
                p_created_by
            ) RETURNING id INTO v_allocation_id;
            
            -- Update SO line allocated quantity
            UPDATE public.sales_order_lines
            SET quantity_allocated = LEAST(v_so_line_record.quantity_ordered, v_stock_item_record.qty_available),
                updated_at = NOW(),
                version = version + 1
            WHERE id = v_so_line_record.id;
        END IF;
    END LOOP;
    
    -- Update SO status
    UPDATE public.sales_orders
    SET status = CASE 
        WHEN EXISTS (
            SELECT 1 FROM public.sales_order_lines
            WHERE sales_order_id = p_so_id
            AND quantity_allocated < quantity_ordered
        ) THEN 'PARTIALLY_ALLOCATED'::public.so_status
        ELSE 'ALLOCATED'::public.so_status
    END,
    updated_at = NOW(),
    version = version + 1
    WHERE id = p_so_id;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Insert sample customer (idempotent)
INSERT INTO public.customers
    (tenant_id, code, name, description, contact_person, email, phone, created_by)
SELECT
    t.id,
    'CUST001',
    'XYZ Retail',
    'Retail customer',
    'Jane Customer',
    'jane@xyzretail.com',
    '+1-555-0456',
    u.id
FROM public.tenants t
JOIN public.users u
  ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
ON CONFLICT (tenant_id, code) DO NOTHING;

-- Insert sample sales order (idempotent)
INSERT INTO public.sales_orders (tenant_id, so_number, customer_id, order_date, required_delivery_date, currency, created_by)
SELECT 
    t.id,
    'SO-2024-001',
    c.id,
    CURRENT_DATE,
    CURRENT_DATE + INTERVAL '3 days',
    'USD',
    u.id
FROM public.tenants t
JOIN public.users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
JOIN public.customers c ON c.code = 'CUST001' AND c.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
ON CONFLICT (tenant_id, so_number) DO NOTHING; 