-- =============================================================================
-- V4__purchasing.sql - Purchasing tables for Inventory Management System
-- Idempotent & schema-qualified
-- =============================================================================

-- Ensure uuid_generate_v4() is available
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =============================================================================
-- ENUMS (idempotent: create if missing, add missing labels if needed)
-- =============================================================================

-- Helper: ensure enum exists, else create; if exists, add missing labels
-- ENUMS (create-if-missing; no ALTERs inside DO blocks)

-- Helper function to safely create an index with ownership check
CREATE OR REPLACE FUNCTION public.safe_create_index(
    p_index_name text,
    p_table_name text,
    p_columns text,
    p_include text DEFAULT ''
) RETURNS void AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 
        FROM pg_indexes 
        WHERE schemaname = 'public' 
        AND indexname = p_index_name
    ) THEN
        IF EXISTS (
            SELECT 1 
            FROM pg_class c 
            JOIN pg_roles r ON r.oid = c.relowner 
            WHERE c.oid = format('public.%I', p_table_name)::regclass 
            AND r.rolname = current_user
        ) THEN
            EXECUTE format('CREATE INDEX %I ON public.%I(%s) %s', 
                         p_index_name, p_table_name, p_columns, 
                         CASE WHEN p_include <> '' THEN 'INCLUDE (' || p_include || ')' ELSE '' END);
        ELSE
            RAISE NOTICE 'Skipping index %: current user % is not owner of %', 
                         p_index_name, current_user, p_table_name;
        END IF;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- pr_status
DO $do$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'pr_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE 'CREATE TYPE public.pr_status AS ENUM (''DRAFT'',''SUBMITTED'',''APPROVED'',''REJECTED'',''CONVERTED_TO_PO'',''CANCELLED'')';
  END IF;
END
$do$ LANGUAGE plpgsql;

-- po_status
DO $do$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'po_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE 'CREATE TYPE public.po_status AS ENUM (''DRAFT'',''APPROVED'',''SENT'',''ACKNOWLEDGED'',''PARTIALLY_RECEIVED'',''FULLY_RECEIVED'',''CLOSED'',''CANCELLED'')';
  END IF;
END
$do$ LANGUAGE plpgsql;

-- grn_status
DO $do$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'grn_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE 'CREATE TYPE public.grn_status AS ENUM (''DRAFT'',''RECEIVED'',''PARTIALLY_RECEIVED'',''CLOSED'',''CANCELLED'')';
  END IF;
END
$do$ LANGUAGE plpgsql;

-- supplier_return_status
DO $do$
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM pg_type t
    JOIN pg_namespace n ON n.oid = t.typnamespace
    WHERE t.typname = 'supplier_return_status' AND n.nspname = 'public'
  ) THEN
    EXECUTE 'CREATE TYPE public.supplier_return_status AS ENUM (''DRAFT'',''SUBMITTED'',''APPROVED'',''SENT'',''RECEIVED_BY_SUPPLIER'',''CREDITED'',''CANCELLED'')';
  END IF;
END
$do$ LANGUAGE plpgsql;


-- =============================================================================
-- TABLES
-- =============================================================================

-- Purchase requests
CREATE TABLE IF NOT EXISTS public.purchase_requests (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id uuid NOT NULL REFERENCES public.tenants(id) ON DELETE CASCADE,
    pr_number varchar(50) NOT NULL,
    title varchar(255) NOT NULL,
    description text,
    requester_id uuid NOT NULL REFERENCES public.users(id),
    department varchar(100),
    priority varchar(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW','MEDIUM','HIGH','URGENT')),
    requested_delivery_date date,
    status public.pr_status NOT NULL DEFAULT 'DRAFT',
    total_amount decimal(19,4) DEFAULT 0,
    currency varchar(3) NOT NULL DEFAULT 'USD',
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, pr_number)
);

-- Purchase request lines
CREATE TABLE IF NOT EXISTS public.purchase_request_lines (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    purchase_request_id uuid NOT NULL REFERENCES public.purchase_requests(id) ON DELETE CASCADE,
    product_id uuid NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    variant_id uuid REFERENCES public.product_variants(id),
    description text,
    quantity decimal(15,4) NOT NULL,
    uom varchar(20) NOT NULL DEFAULT 'PCS',
    estimated_unit_price decimal(19,4),
    estimated_total decimal(19,4) GENERATED ALWAYS AS (quantity * COALESCE(estimated_unit_price, 0)) STORED,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1
);

-- Purchase orders
CREATE TABLE IF NOT EXISTS public.purchase_orders (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id uuid NOT NULL REFERENCES public.tenants(id) ON DELETE CASCADE,
    po_number varchar(50) NOT NULL,
    supplier_id uuid NOT NULL REFERENCES public.suppliers(id),
    purchase_request_id uuid REFERENCES public.purchase_requests(id),
    order_date date NOT NULL DEFAULT CURRENT_DATE,
    expected_delivery_date date,
    delivery_address jsonb,
    billing_address jsonb,
    payment_terms varchar(100),
    currency varchar(3) NOT NULL DEFAULT 'USD',
    exchange_rate decimal(19,6) DEFAULT 1,
    subtotal decimal(19,4) DEFAULT 0,
    tax_amount decimal(19,4) DEFAULT 0,
    discount_amount decimal(19,4) DEFAULT 0,
    shipping_amount decimal(19,4) DEFAULT 0,
    total_amount decimal(19,4) DEFAULT 0,
    status public.po_status NOT NULL DEFAULT 'DRAFT',
    notes text,
    internal_notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, po_number)
);

-- Purchase order lines
CREATE TABLE IF NOT EXISTS public.purchase_order_lines (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    purchase_order_id uuid NOT NULL REFERENCES public.purchase_orders(id) ON DELETE CASCADE,
    product_id uuid NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    variant_id uuid REFERENCES public.product_variants(id),
    line_number integer NOT NULL,
    description text,
    quantity_ordered decimal(15,4) NOT NULL,
    quantity_received decimal(15,4) NOT NULL DEFAULT 0,
    quantity_remaining decimal(15,4) GENERATED ALWAYS AS (quantity_ordered - quantity_received) STORED,
    uom varchar(20) NOT NULL DEFAULT 'PCS',
    unit_price decimal(19,4) NOT NULL,
    tax_rate decimal(5,4) DEFAULT 0,
    discount_rate decimal(5,4) DEFAULT 0,
    line_total decimal(19,4) GENERATED ALWAYS AS (quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0)) * (1 + COALESCE(tax_rate, 0))) STORED,
    expected_delivery_date date,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(purchase_order_id, line_number)
);

-- Goods receipt notes
CREATE TABLE IF NOT EXISTS public.goods_receipt_notes (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id uuid NOT NULL REFERENCES public.tenants(id) ON DELETE CASCADE,
    grn_number varchar(50) NOT NULL,
    purchase_order_id uuid NOT NULL REFERENCES public.purchase_orders(id),
    supplier_id uuid NOT NULL REFERENCES public.suppliers(id),
    receipt_date date NOT NULL DEFAULT CURRENT_DATE,
    receipt_time timestamptz NOT NULL DEFAULT NOW(),
    warehouse_id uuid NOT NULL REFERENCES public.warehouses(id),
    location_id uuid REFERENCES public.warehouse_locations(id),
    delivery_note_number varchar(100),
    vehicle_number varchar(50),
    driver_name varchar(100),
    status public.grn_status NOT NULL DEFAULT 'DRAFT',
    total_quantity decimal(15,4) DEFAULT 0,
    total_amount decimal(19,4) DEFAULT 0,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, grn_number)
);

-- Goods receipt lines
CREATE TABLE IF NOT EXISTS public.goods_receipt_lines (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    goods_receipt_id uuid NOT NULL REFERENCES public.goods_receipt_notes(id) ON DELETE CASCADE,
    purchase_order_line_id uuid NOT NULL REFERENCES public.purchase_order_lines(id),
    product_id uuid NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    variant_id uuid REFERENCES public.product_variants(id),
    line_number integer NOT NULL,
    quantity_received decimal(15,4) NOT NULL,
    quantity_accepted decimal(15,4) NOT NULL DEFAULT 0,
    quantity_rejected decimal(15,4) NOT NULL DEFAULT 0,
    uom varchar(20) NOT NULL DEFAULT 'PCS',
    unit_price decimal(19,4),
    lot_no varchar(100),
    serial_no varchar(100),
    expiry_date date,
    production_date date,
    quality_status varchar(20) NOT NULL DEFAULT 'ACCEPTED' CHECK (quality_status IN ('ACCEPTED','REJECTED','QUARANTINE')),
    rejection_reason text,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(goods_receipt_id, line_number)
);

-- Supplier returns
CREATE TABLE IF NOT EXISTS public.supplier_returns (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id uuid NOT NULL REFERENCES public.tenants(id) ON DELETE CASCADE,
    return_number varchar(50) NOT NULL,
    supplier_id uuid NOT NULL REFERENCES public.suppliers(id),
    original_grn_id uuid REFERENCES public.goods_receipt_notes(id),
    return_date date NOT NULL DEFAULT CURRENT_DATE,
    return_reason varchar(100),
    return_type varchar(20) NOT NULL DEFAULT 'DEFECTIVE' CHECK (return_type IN ('DEFECTIVE','WRONG_ITEM','DAMAGED','OTHER')),
    status public.supplier_return_status NOT NULL DEFAULT 'DRAFT',
    total_quantity decimal(15,4) DEFAULT 0,
    total_amount decimal(19,4) DEFAULT 0,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, return_number)
);

-- Supplier return lines
CREATE TABLE IF NOT EXISTS public.supplier_return_lines (
    id uuid PRIMARY KEY DEFAULT uuid_generate_v4(),
    supplier_return_id uuid NOT NULL REFERENCES public.supplier_returns(id) ON DELETE CASCADE,
    product_id uuid NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    variant_id uuid REFERENCES public.product_variants(id),
    line_number integer NOT NULL,
    quantity_returned decimal(15,4) NOT NULL,
    uom varchar(20) NOT NULL DEFAULT 'PCS',
    unit_price decimal(19,4),
    lot_no varchar(100),
    serial_no varchar(100),
    return_reason text,
    notes text,
    created_at timestamptz NOT NULL DEFAULT NOW(),
    updated_at timestamptz NOT NULL DEFAULT NOW(),
    created_by uuid REFERENCES public.users(id),
    updated_by uuid REFERENCES public.users(id),
    version integer NOT NULL DEFAULT 1,
    UNIQUE(supplier_return_id, line_number)
);

-- =============================================================================
-- INDEXES (idempotent)
-- =============================================================================

-- Purchase request indexes
CREATE INDEX IF NOT EXISTS idx_purchase_requests_tenant_id         ON public.purchase_requests(tenant_id);
CREATE INDEX IF NOT EXISTS idx_purchase_requests_pr_number         ON public.purchase_requests(pr_number);
CREATE INDEX IF NOT EXISTS idx_purchase_requests_requester_id      ON public.purchase_requests(requester_id);
CREATE INDEX IF NOT EXISTS idx_purchase_requests_status            ON public.purchase_requests(status);
CREATE INDEX IF NOT EXISTS idx_purchase_requests_delivery_date     ON public.purchase_requests(requested_delivery_date);

-- Purchase request line indexes
CREATE INDEX IF NOT EXISTS idx_purchase_request_lines_request_id   ON public.purchase_request_lines(purchase_request_id);
CREATE INDEX IF NOT EXISTS idx_purchase_request_lines_product_id   ON public.purchase_request_lines(product_id);

-- Purchase order indexes (using safe_create_index)
SELECT safe_create_index('idx_purchase_orders_tenant_id', 'purchase_orders', 'tenant_id');
SELECT safe_create_index('idx_purchase_orders_po_number', 'purchase_orders', 'po_number');
SELECT safe_create_index('idx_purchase_orders_supplier_id', 'purchase_orders', 'supplier_id');
SELECT safe_create_index('idx_purchase_orders_status', 'purchase_orders', 'status');
SELECT safe_create_index('idx_purchase_orders_order_date', 'purchase_orders', 'order_date');
SELECT safe_create_index('idx_purchase_orders_delivery_date', 'purchase_orders', 'expected_delivery_date');

-- Purchase order line indexes (using safe_create_index)
SELECT safe_create_index('idx_purchase_order_lines_po_id', 'purchase_order_lines', 'purchase_order_id');
SELECT safe_create_index('idx_purchase_order_lines_product_id', 'purchase_order_lines', 'product_id');
SELECT safe_create_index('idx_purchase_order_lines_line_number', 'purchase_order_lines', 'purchase_order_id, line_number');

-- GRN indexes (using safe_create_index)
SELECT safe_create_index('idx_goods_receipt_notes_tenant_id', 'goods_receipt_notes', 'tenant_id');
SELECT safe_create_index('idx_goods_receipt_notes_grn_number', 'goods_receipt_notes', 'grn_number');
SELECT safe_create_index('idx_goods_receipt_notes_po_id', 'goods_receipt_notes', 'purchase_order_id');
SELECT safe_create_index('idx_goods_receipt_notes_supplier_id', 'goods_receipt_notes', 'supplier_id');
SELECT safe_create_index('idx_goods_receipt_notes_warehouse_id', 'goods_receipt_notes', 'warehouse_id');
SELECT safe_create_index('idx_goods_receipt_notes_status', 'goods_receipt_notes', 'status');
SELECT safe_create_index('idx_goods_receipt_notes_receipt_date', 'goods_receipt_notes', 'receipt_date');

-- GRN line indexes
-- Indexes created using safe_create_index function
SELECT safe_create_index('idx_goods_receipt_lines_grn_id', 'goods_receipt_lines', 'goods_receipt_id');
SELECT safe_create_index('idx_goods_receipt_lines_po_line_id', 'goods_receipt_lines', 'purchase_order_line_id');
SELECT safe_create_index('idx_goods_receipt_lines_product_id', 'goods_receipt_lines', 'product_id');
SELECT safe_create_index('idx_goods_receipt_lines_line_number', 'goods_receipt_lines', 'goods_receipt_id, line_number');

-- Supplier return indexes (using safe_create_index)
SELECT safe_create_index('idx_supplier_returns_tenant_id', 'supplier_returns', 'tenant_id');
SELECT safe_create_index('idx_supplier_returns_return_number', 'supplier_returns', 'return_number');
SELECT safe_create_index('idx_supplier_returns_supplier_id', 'supplier_returns', 'supplier_id');
SELECT safe_create_index('idx_supplier_returns_grn_id', 'supplier_returns', 'original_grn_id');
SELECT safe_create_index('idx_supplier_returns_status', 'supplier_returns', 'status');
SELECT safe_create_index('idx_supplier_returns_return_date', 'supplier_returns', 'return_date');

-- Supplier return line indexes (using safe_create_index)
SELECT safe_create_index('idx_supplier_return_lines_return_id', 'supplier_return_lines', 'supplier_return_id');
SELECT safe_create_index('idx_supplier_return_lines_product_id', 'supplier_return_lines', 'product_id');
SELECT safe_create_index('idx_supplier_return_lines_line_number', 'supplier_return_lines', 'supplier_return_id, line_number');

-- =============================================================================
-- TRIGGERS (drop-if-exists then create)
-- =============================================================================

DROP TRIGGER IF EXISTS update_purchase_requests_updated_at     ON public.purchase_requests;
CREATE TRIGGER update_purchase_requests_updated_at
    BEFORE UPDATE ON public.purchase_requests
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_purchase_request_lines_updated_at ON public.purchase_request_lines;
CREATE TRIGGER update_purchase_request_lines_updated_at
    BEFORE UPDATE ON public.purchase_request_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_purchase_orders_updated_at       ON public.purchase_orders;
CREATE TRIGGER update_purchase_orders_updated_at
    BEFORE UPDATE ON public.purchase_orders
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_purchase_order_lines_updated_at  ON public.purchase_order_lines;
CREATE TRIGGER update_purchase_order_lines_updated_at
    BEFORE UPDATE ON public.purchase_order_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_goods_receipt_notes_updated_at   ON public.goods_receipt_notes;
CREATE TRIGGER update_goods_receipt_notes_updated_at
    BEFORE UPDATE ON public.goods_receipt_notes
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_goods_receipt_lines_updated_at   ON public.goods_receipt_lines;
CREATE TRIGGER update_goods_receipt_lines_updated_at
    BEFORE UPDATE ON public.goods_receipt_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_supplier_returns_updated_at      ON public.supplier_returns;
CREATE TRIGGER update_supplier_returns_updated_at
    BEFORE UPDATE ON public.supplier_returns
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

DROP TRIGGER IF EXISTS update_supplier_return_lines_updated_at ON public.supplier_return_lines;
CREATE TRIGGER update_supplier_return_lines_updated_at
    BEFORE UPDATE ON public.supplier_return_lines
    FOR EACH ROW EXECUTE FUNCTION public.update_updated_at_column();

-- =============================================================================
-- FUNCTIONS (schema-qualified)
-- =============================================================================

CREATE OR REPLACE FUNCTION public.update_po_totals(p_po_id uuid)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_subtotal decimal(19,4);
BEGIN
    SELECT COALESCE(SUM(line_total), 0)
      INTO v_subtotal
      FROM public.purchase_order_lines
     WHERE purchase_order_id = p_po_id;

    UPDATE public.purchase_orders
       SET subtotal   = v_subtotal,
           total_amount = v_subtotal
                          + COALESCE(tax_amount, 0)
                          + COALESCE(shipping_amount, 0)
                          - COALESCE(discount_amount, 0),
           updated_at = NOW(),
           version    = version + 1
     WHERE id = p_po_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.update_grn_totals(p_grn_id uuid)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_total_quantity decimal(15,4);
    v_total_amount   decimal(19,4);
BEGIN
    SELECT COALESCE(SUM(quantity_received), 0),
           COALESCE(SUM(quantity_received * COALESCE(unit_price, 0)), 0)
      INTO v_total_quantity, v_total_amount
      FROM public.goods_receipt_lines
     WHERE goods_receipt_id = p_grn_id;

    UPDATE public.goods_receipt_notes
       SET total_quantity = v_total_quantity,
           total_amount   = v_total_amount,
           updated_at     = NOW(),
           version        = version + 1
     WHERE id = p_grn_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.receive_goods(
    p_grn_id uuid,
    p_created_by uuid
)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_grn_record      public.goods_receipt_notes%ROWTYPE;
    v_grn_line_record public.goods_receipt_lines%ROWTYPE;
    v_movement_id     uuid;
BEGIN
    SELECT * INTO v_grn_record
      FROM public.goods_receipt_notes
     WHERE id = p_grn_id;

    FOR v_grn_line_record IN
        SELECT * FROM public.goods_receipt_lines WHERE goods_receipt_id = p_grn_id
    LOOP
        -- create stock movement (assumes create_stock_movement exists in public)
        SELECT create_stock_movement(
            v_grn_record.tenant_id,
            'RECEIVE'::movement_type,
            v_grn_line_record.product_id,
            v_grn_line_record.variant_id,
            NULL, NULL,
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
            NULL,
            'Goods received from supplier',
            p_created_by
        ) INTO v_movement_id;

        UPDATE public.purchase_order_lines
           SET quantity_received = quantity_received + v_grn_line_record.quantity_accepted,
               updated_at = NOW(),
               version = version + 1
         WHERE id = v_grn_line_record.purchase_order_line_id;
    END LOOP;

    -- Update GRN status
    UPDATE public.goods_receipt_notes
       SET status = CASE
                      WHEN EXISTS (
                        SELECT 1
                          FROM public.purchase_order_lines pol
                          JOIN public.goods_receipt_lines grl
                            ON grl.purchase_order_line_id = pol.id
                         WHERE pol.purchase_order_id = v_grn_record.purchase_order_id
                           AND grl.quantity_received < pol.quantity_ordered
                      )
                      THEN 'PARTIALLY_RECEIVED'::public.grn_status
                      ELSE 'RECEIVED'::public.grn_status
                    END,
           updated_at = NOW(),
           version    = version + 1
     WHERE id = p_grn_id;

    -- Update PO status if fully received
    UPDATE public.purchase_orders
       SET status = CASE
                      WHEN NOT EXISTS (
                        SELECT 1
                          FROM public.purchase_order_lines
                         WHERE purchase_order_id = v_grn_record.purchase_order_id
                           AND quantity_received < quantity_ordered
                      )
                      THEN 'FULLY_RECEIVED'::public.po_status
                      ELSE status
                    END,
           updated_at = NOW(),
           version    = version + 1
     WHERE id = v_grn_record.purchase_order_id;
END;
$$;

-- =============================================================================
-- SEED DATA (optional; will insert duplicates if run multiple times)
-- You may wish to guard these inserts based on tenant/code uniqueness.
-- =============================================================================

INSERT INTO public.suppliers (tenant_id, code, name, description, contact_person, email, phone, created_by)
SELECT t.id, 'SUP001', 'ABC Electronics', 'Electronics supplier',
       'John Supplier', 'john@abcelectronics.com', '+1-555-0123', u.id
FROM public.tenants t
JOIN public.users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM public.suppliers s WHERE s.tenant_id = t.id AND s.code = 'SUP001'
  );

INSERT INTO public.purchase_orders (tenant_id, po_number, supplier_id, order_date, expected_delivery_date, currency, created_by)
SELECT t.id, 'PO-2024-001', s.id, CURRENT_DATE, CURRENT_DATE + INTERVAL '7 days', 'USD', u.id
FROM public.tenants t
JOIN public.users u ON u.email = 'admin@inventory.com' AND u.tenant_id = t.id
JOIN public.suppliers s ON s.code = 'SUP001' AND s.tenant_id = t.id
WHERE t.code = 'demo-tenant-001'
  AND NOT EXISTS (
      SELECT 1 FROM public.purchase_orders po WHERE po.tenant_id = t.id AND po.po_number = 'PO-2024-001'
  );
