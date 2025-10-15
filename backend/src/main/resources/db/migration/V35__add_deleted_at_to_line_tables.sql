-- =============================================================================
-- V35__add_deleted_at_to_line_tables.sql
-- Add missing audit/soft-delete columns to line tables that extend BaseEntity
-- =============================================================================

-- Purchase Order Lines - Add missing audit columns
ALTER TABLE public.purchase_order_lines
    ADD COLUMN IF NOT EXISTS created_at         timestamptz,
    ADD COLUMN IF NOT EXISTS created_by         varchar(255),
    ADD COLUMN IF NOT EXISTS updated_at         timestamptz,
    ADD COLUMN IF NOT EXISTS updated_by         varchar(255),
    ADD COLUMN IF NOT EXISTS deleted_at         timestamptz,
    ADD COLUMN IF NOT EXISTS is_active          boolean,
    ADD COLUMN IF NOT EXISTS version            bigint;

-- Sales Order Lines - Add missing audit columns  
ALTER TABLE public.sales_order_lines
    ADD COLUMN IF NOT EXISTS created_at         timestamptz,
    ADD COLUMN IF NOT EXISTS created_by         varchar(255),
    ADD COLUMN IF NOT EXISTS updated_at         timestamptz,
    ADD COLUMN IF NOT EXISTS updated_by         varchar(255),
    ADD COLUMN IF NOT EXISTS deleted_at         timestamptz,
    ADD COLUMN IF NOT EXISTS is_active          boolean,
    ADD COLUMN IF NOT EXISTS version            bigint;

-- Set default values for existing records
UPDATE public.purchase_order_lines
   SET created_at = COALESCE(created_at, NOW()),
       updated_at = COALESCE(updated_at, NOW()),
       is_active = COALESCE(is_active, TRUE),
       version = COALESCE(version, 1)
 WHERE created_at IS NULL OR updated_at IS NULL OR is_active IS NULL OR version IS NULL;

UPDATE public.sales_order_lines
   SET created_at = COALESCE(created_at, NOW()),
       updated_at = COALESCE(updated_at, NOW()),
       is_active = COALESCE(is_active, TRUE),
       version = COALESCE(version, 1)
 WHERE created_at IS NULL OR updated_at IS NULL OR is_active IS NULL OR version IS NULL;

-- Make required columns NOT NULL
ALTER TABLE public.purchase_order_lines
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN is_active SET NOT NULL,
    ALTER COLUMN version SET NOT NULL;

ALTER TABLE public.sales_order_lines
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL,
    ALTER COLUMN is_active SET NOT NULL,
    ALTER COLUMN version SET NOT NULL;

-- Create indexes for soft-delete performance
DO $$
BEGIN
  -- Purchase Order Lines indexes
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_deleted_at'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_deleted_at ON public.purchase_order_lines(deleted_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_created_at'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_created_at ON public.purchase_order_lines(created_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_purchase_order_lines_is_active'
  ) THEN
    CREATE INDEX idx_purchase_order_lines_is_active ON public.purchase_order_lines(is_active);
  END IF;

  -- Sales Order Lines indexes
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_deleted_at'
  ) THEN
    CREATE INDEX idx_sales_order_lines_deleted_at ON public.sales_order_lines(deleted_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_created_at'
  ) THEN
    CREATE INDEX idx_sales_order_lines_created_at ON public.sales_order_lines(created_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = 'public'
      AND indexname = 'idx_sales_order_lines_is_active'
  ) THEN
    CREATE INDEX idx_sales_order_lines_is_active ON public.sales_order_lines(is_active);
  END IF;
END $$;

-- Add comments for documentation
COMMENT ON COLUMN public.purchase_order_lines.deleted_at IS 'Soft delete timestamp - NULL means not deleted';
COMMENT ON COLUMN public.purchase_order_lines.created_at IS 'Record creation timestamp';
COMMENT ON COLUMN public.purchase_order_lines.updated_at IS 'Record last update timestamp';
COMMENT ON COLUMN public.purchase_order_lines.created_by IS 'User who created the record';
COMMENT ON COLUMN public.purchase_order_lines.updated_by IS 'User who last updated the record';
COMMENT ON COLUMN public.purchase_order_lines.is_active IS 'Whether the record is active (for business logic)';
COMMENT ON COLUMN public.purchase_order_lines.version IS 'Optimistic locking version number';

COMMENT ON COLUMN public.sales_order_lines.deleted_at IS 'Soft delete timestamp - NULL means not deleted';
COMMENT ON COLUMN public.sales_order_lines.created_at IS 'Record creation timestamp';
COMMENT ON COLUMN public.sales_order_lines.updated_at IS 'Record last update timestamp';
COMMENT ON COLUMN public.sales_order_lines.created_by IS 'User who created the record';
COMMENT ON COLUMN public.sales_order_lines.updated_by IS 'User who last updated the record';
COMMENT ON COLUMN public.sales_order_lines.is_active IS 'Whether the record is active (for business logic)';
COMMENT ON COLUMN public.sales_order_lines.version IS 'Optimistic locking version number';
