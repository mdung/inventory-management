-- =============================================================================
-- V36__comprehensive_fix_line_tables.sql
-- Comprehensive fix for line tables to align with entity structure
-- Handles column renaming, missing columns, and dependencies safely
-- =============================================================================

-- Helper function to check column existence (idempotent)
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_proc WHERE proname = 'column_exists'
  ) THEN
    CREATE OR REPLACE FUNCTION column_exists(schemaname text, tablename text, colname text)
    RETURNS boolean LANGUAGE sql STABLE AS
    $f$
      SELECT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = schemaname
          AND table_name   = tablename
          AND column_name  = colname
      );
    $f$;
  END IF;
END$$;

-- =============================================================================
-- PURCHASE ORDER LINES FIXES
-- =============================================================================

-- 1) Add missing columns to purchase_order_lines
ALTER TABLE public.purchase_order_lines
    ADD COLUMN IF NOT EXISTS lot_number          varchar(100),
    ADD COLUMN IF NOT EXISTS serial_number       varchar(100),
    ADD COLUMN IF NOT EXISTS expiry_date         date,
    ADD COLUMN IF NOT EXISTS tenant_id           uuid,
    ADD COLUMN IF NOT EXISTS is_active           boolean,
    ADD COLUMN IF NOT EXISTS deleted_at          timestamptz,
    ADD COLUMN IF NOT EXISTS created_at          timestamptz,
    ADD COLUMN IF NOT EXISTS created_by          varchar(255),
    ADD COLUMN IF NOT EXISTS updated_at          timestamptz,
    ADD COLUMN IF NOT EXISTS updated_by          varchar(255),
    ADD COLUMN IF NOT EXISTS version             bigint;

-- 2) Handle column renaming for purchase_order_lines
-- First, add new columns if they don't exist
ALTER TABLE public.purchase_order_lines
    ADD COLUMN IF NOT EXISTS ordered_quantity    numeric(15,3),
    ADD COLUMN IF NOT EXISTS received_quantity   numeric(15,3);

-- Copy data from old columns to new columns
UPDATE public.purchase_order_lines
   SET ordered_quantity  = COALESCE(ordered_quantity,  quantity_ordered),
       received_quantity = COALESCE(received_quantity, quantity_received)
 WHERE (ordered_quantity IS NULL AND column_exists('public','purchase_order_lines','quantity_ordered'))
    OR (received_quantity IS NULL AND column_exists('public','purchase_order_lines','quantity_received'));

-- 3) Break dependencies: Handle generated columns
-- Preserve current values
ALTER TABLE public.purchase_order_lines
  ADD COLUMN IF NOT EXISTS _line_total_backup numeric(19,4),
  ADD COLUMN IF NOT EXISTS _quantity_remaining_backup numeric(15,4);

UPDATE public.purchase_order_lines
   SET _line_total_backup = line_total,
       _quantity_remaining_backup = quantity_remaining;

-- Drop generated columns
ALTER TABLE public.purchase_order_lines
  DROP COLUMN IF EXISTS line_total,
  DROP COLUMN IF EXISTS quantity_remaining;

-- 4) Rename old columns to new names
DO $$
BEGIN
  -- Rename quantity_ordered to ordered_quantity if old column exists and new doesn't
  IF column_exists('public','purchase_order_lines','quantity_ordered')
     AND NOT column_exists('public','purchase_order_lines','ordered_quantity') THEN
    ALTER TABLE public.purchase_order_lines
      RENAME COLUMN quantity_ordered TO ordered_quantity;
  END IF;

  -- Rename quantity_received to received_quantity if old column exists and new doesn't
  IF column_exists('public','purchase_order_lines','quantity_received')
     AND NOT column_exists('public','purchase_order_lines','received_quantity') THEN
    ALTER TABLE public.purchase_order_lines
      RENAME COLUMN quantity_received TO received_quantity;
  END IF;
END$$;

-- 5) Recreate columns as regular columns
ALTER TABLE public.purchase_order_lines
  ADD COLUMN IF NOT EXISTS line_total numeric(19,4),
  ADD COLUMN IF NOT EXISTS quantity_remaining numeric(15,4);

-- Restore backed up values
UPDATE public.purchase_order_lines
   SET line_total = _line_total_backup,
       quantity_remaining = _quantity_remaining_backup;

-- Drop backup columns
ALTER TABLE public.purchase_order_lines
  DROP COLUMN IF EXISTS _line_total_backup,
  DROP COLUMN IF EXISTS _quantity_remaining_backup;

-- 6) Set default values for purchase_order_lines
UPDATE public.purchase_order_lines
   SET tenant_id = (
       SELECT t.id FROM public.tenants t 
       WHERE t.code = 'HMS_MAIN' 
       LIMIT 1
   ),
   is_active = COALESCE(is_active, TRUE),
   received_quantity = COALESCE(received_quantity, 0),
   created_at = COALESCE(created_at, NOW()),
   updated_at = COALESCE(updated_at, NOW()),
   version = COALESCE(version, 1)
 WHERE tenant_id IS NULL 
    OR is_active IS NULL 
    OR received_quantity IS NULL
    OR created_at IS NULL
    OR updated_at IS NULL
    OR version IS NULL;

-- 7) Make required columns NOT NULL for purchase_order_lines
ALTER TABLE public.purchase_order_lines
    ALTER COLUMN ordered_quantity SET NOT NULL,
    ALTER COLUMN received_quantity SET NOT NULL,
    ALTER COLUMN tenant_id SET NOT NULL,
    ALTER COLUMN is_active SET NOT NULL,
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN version SET NOT NULL;

-- =============================================================================
-- SALES ORDER LINES FIXES
-- =============================================================================

-- 8) Add missing columns to sales_order_lines
ALTER TABLE public.sales_order_lines
    ADD COLUMN IF NOT EXISTS discount_percentage  decimal(5,2),
    ADD COLUMN IF NOT EXISTS discount_amount      decimal(15,2),
    ADD COLUMN IF NOT EXISTS tenant_id            uuid,
    ADD COLUMN IF NOT EXISTS is_active            boolean,
    ADD COLUMN IF NOT EXISTS deleted_at           timestamptz,
    ADD COLUMN IF NOT EXISTS created_at           timestamptz,
    ADD COLUMN IF NOT EXISTS created_by           varchar(255),
    ADD COLUMN IF NOT EXISTS updated_at           timestamptz,
    ADD COLUMN IF NOT EXISTS updated_by           varchar(255),
    ADD COLUMN IF NOT EXISTS version              bigint;

-- 9) Handle column renaming for sales_order_lines
-- First, add new columns if they don't exist
ALTER TABLE public.sales_order_lines
    ADD COLUMN IF NOT EXISTS ordered_quantity     numeric(15,3),
    ADD COLUMN IF NOT EXISTS shipped_quantity     numeric(15,3);

-- Copy data from old columns to new columns
UPDATE public.sales_order_lines
   SET ordered_quantity  = COALESCE(ordered_quantity,  quantity_ordered),
       shipped_quantity  = COALESCE(shipped_quantity,  quantity_shipped)
 WHERE (ordered_quantity IS NULL AND column_exists('public','sales_order_lines','quantity_ordered'))
    OR (shipped_quantity IS NULL AND column_exists('public','sales_order_lines','quantity_shipped'));

-- 10) Break dependencies: Handle generated columns for sales_order_lines
-- Preserve current values
ALTER TABLE public.sales_order_lines
  ADD COLUMN IF NOT EXISTS _line_total_backup numeric(19,4);

UPDATE public.sales_order_lines
   SET _line_total_backup = line_total;

-- Drop generated column
ALTER TABLE public.sales_order_lines
  DROP COLUMN IF EXISTS line_total;

-- 11) Rename old columns to new names for sales_order_lines
DO $$
BEGIN
  -- Rename quantity_ordered to ordered_quantity if old column exists and new doesn't
  IF column_exists('public','sales_order_lines','quantity_ordered')
     AND NOT column_exists('public','sales_order_lines','ordered_quantity') THEN
    ALTER TABLE public.sales_order_lines
      RENAME COLUMN quantity_ordered TO ordered_quantity;
  END IF;

  -- Rename quantity_shipped to shipped_quantity if old column exists and new doesn't
  IF column_exists('public','sales_order_lines','quantity_shipped')
     AND NOT column_exists('public','sales_order_lines','shipped_quantity') THEN
    ALTER TABLE public.sales_order_lines
      RENAME COLUMN quantity_shipped TO shipped_quantity;
  END IF;
END$$;

-- 12) Recreate line_total as regular column for sales_order_lines
ALTER TABLE public.sales_order_lines
  ADD COLUMN IF NOT EXISTS line_total numeric(19,4);

-- Restore backed up values
UPDATE public.sales_order_lines
   SET line_total = _line_total_backup;

-- Drop backup column
ALTER TABLE public.sales_order_lines
  DROP COLUMN IF EXISTS _line_total_backup;

-- 13) Set default values for sales_order_lines
UPDATE public.sales_order_lines
   SET tenant_id = (
       SELECT t.id FROM public.tenants t 
       WHERE t.code = 'HMS_MAIN' 
       LIMIT 1
   ),
   is_active = COALESCE(is_active, TRUE),
   shipped_quantity = COALESCE(shipped_quantity, 0),
   created_at = COALESCE(created_at, NOW()),
   updated_at = COALESCE(updated_at, NOW()),
   version = COALESCE(version, 1)
 WHERE tenant_id IS NULL 
    OR is_active IS NULL 
    OR shipped_quantity IS NULL
    OR created_at IS NULL
    OR updated_at IS NULL
    OR version IS NULL;

-- 14) Make required columns NOT NULL for sales_order_lines
ALTER TABLE public.sales_order_lines
    ALTER COLUMN ordered_quantity SET NOT NULL,
    ALTER COLUMN shipped_quantity SET NOT NULL,
    ALTER COLUMN tenant_id SET NOT NULL,
    ALTER COLUMN is_active SET NOT NULL,
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN version SET NOT NULL;

-- =============================================================================
-- FOREIGN KEY CONSTRAINTS
-- =============================================================================

-- 15) Add foreign key constraints
DO $$
BEGIN
    -- Purchase order lines tenant constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_purchase_order_lines_tenant_id'
    ) THEN
        ALTER TABLE public.purchase_order_lines
            ADD CONSTRAINT fk_purchase_order_lines_tenant_id 
            FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE;
    END IF;

    -- Sales order lines tenant constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_sales_order_lines_tenant_id'
    ) THEN
        ALTER TABLE public.sales_order_lines
            ADD CONSTRAINT fk_sales_order_lines_tenant_id 
            FOREIGN KEY (tenant_id) REFERENCES public.tenants(id) ON DELETE CASCADE;
    END IF;
END $$;

-- =============================================================================
-- INDEXES FOR PERFORMANCE
-- =============================================================================

-- 16) Create indexes for purchase_order_lines
DO $$
BEGIN
  -- Soft-delete index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_deleted_at'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_deleted_at ON public.purchase_order_lines(deleted_at);
  END IF;

  -- Tenant index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_tenant_id'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_tenant_id ON public.purchase_order_lines(tenant_id);
  END IF;

  -- Purchase order index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_purchase_order_id'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_purchase_order_id ON public.purchase_order_lines(purchase_order_id);
  END IF;

  -- Product index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_product_id'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_product_id ON public.purchase_order_lines(product_id);
  END IF;

  -- Expiry date index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_expiry_date'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_expiry_date ON public.purchase_order_lines(expiry_date);
  END IF;

  -- Lot number index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_lot_number'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_lot_number ON public.purchase_order_lines(lot_number);
  END IF;

  -- Serial number index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_serial_number'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_serial_number ON public.purchase_order_lines(serial_number);
  END IF;

  -- Is active index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_is_active'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_is_active ON public.purchase_order_lines(is_active);
  END IF;
END $$;

-- 17) Create indexes for sales_order_lines
DO $$
BEGIN
  -- Soft-delete index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_deleted_at'
  ) THEN
    CREATE INDEX idx_sales_order_lines_deleted_at ON public.sales_order_lines(deleted_at);
  END IF;

  -- Tenant index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_tenant_id'
  ) THEN
    CREATE INDEX idx_sales_order_lines_tenant_id ON public.sales_order_lines(tenant_id);
  END IF;

  -- Sales order index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_sales_order_id'
  ) THEN
    CREATE INDEX idx_sales_order_lines_sales_order_id ON public.sales_order_lines(sales_order_id);
  END IF;

  -- Product index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_product_id'
  ) THEN
    CREATE INDEX idx_sales_order_lines_product_id ON public.sales_order_lines(product_id);
  END IF;

  -- Is active index
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_is_active'
  ) THEN
    CREATE INDEX idx_sales_order_lines_is_active ON public.sales_order_lines(is_active);
  END IF;
END $$;

-- =============================================================================
-- COMMENTS FOR DOCUMENTATION
-- =============================================================================

-- Purchase order lines comments
COMMENT ON COLUMN public.purchase_order_lines.ordered_quantity IS 'Quantity ordered for this line item';
COMMENT ON COLUMN public.purchase_order_lines.received_quantity IS 'Quantity received for this line item';
COMMENT ON COLUMN public.purchase_order_lines.line_total IS 'Total amount for this line item';
COMMENT ON COLUMN public.purchase_order_lines.quantity_remaining IS 'Remaining quantity to be received';
COMMENT ON COLUMN public.purchase_order_lines.expiry_date IS 'Product expiry date for lot tracking';
COMMENT ON COLUMN public.purchase_order_lines.lot_number IS 'Product lot number for tracking';
COMMENT ON COLUMN public.purchase_order_lines.serial_number IS 'Product serial number for tracking';
COMMENT ON COLUMN public.purchase_order_lines.tenant_id IS 'Tenant identifier for multi-tenancy';
COMMENT ON COLUMN public.purchase_order_lines.is_active IS 'Whether the line item is active';
COMMENT ON COLUMN public.purchase_order_lines.deleted_at IS 'Soft delete timestamp - NULL means not deleted';

-- Sales order lines comments
COMMENT ON COLUMN public.sales_order_lines.ordered_quantity IS 'Quantity ordered for this line item';
COMMENT ON COLUMN public.sales_order_lines.shipped_quantity IS 'Quantity shipped for this line item';
COMMENT ON COLUMN public.sales_order_lines.line_total IS 'Total amount for this line item';
COMMENT ON COLUMN public.sales_order_lines.discount_percentage IS 'Discount percentage applied to this line';
COMMENT ON COLUMN public.sales_order_lines.discount_amount IS 'Discount amount applied to this line';
COMMENT ON COLUMN public.sales_order_lines.tenant_id IS 'Tenant identifier for multi-tenancy';
COMMENT ON COLUMN public.sales_order_lines.is_active IS 'Whether the line item is active';
COMMENT ON COLUMN public.sales_order_lines.deleted_at IS 'Soft delete timestamp - NULL means not deleted';
