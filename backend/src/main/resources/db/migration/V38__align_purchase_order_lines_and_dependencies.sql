-- =============================================================================
-- V38__align_purchase_order_lines_and_dependencies.sql
-- Align purchase_order_lines with PurchaseOrderLine entity and fix dependencies
-- Idempotent and safe; does not edit historical migrations
-- =============================================================================

-- Lock table to avoid concurrent writes during structural change
LOCK TABLE public.purchase_order_lines IN ACCESS EXCLUSIVE MODE;

-- Helper to check column existence (create only once)
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_proc WHERE proname = 'column_exists') THEN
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

-- Ensure required columns exist (types chosen to match entity)
ALTER TABLE public.purchase_order_lines
  ADD COLUMN IF NOT EXISTS ordered_quantity   numeric(15,3),
  ADD COLUMN IF NOT EXISTS received_quantity  numeric(15,3),
  ADD COLUMN IF NOT EXISTS unit_price         numeric(15,2),
  ADD COLUMN IF NOT EXISTS line_total         numeric(15,2);

-- Dates (entity uses LocalDate)
ALTER TABLE public.purchase_order_lines
  ADD COLUMN IF NOT EXISTS expected_delivery_date date,
  ADD COLUMN IF NOT EXISTS expiry_date            date;

-- Audit / soft-delete columns (match BaseEntity)
ALTER TABLE public.purchase_order_lines
  ADD COLUMN IF NOT EXISTS created_at timestamp,
  ADD COLUMN IF NOT EXISTS created_by varchar(255),
  ADD COLUMN IF NOT EXISTS updated_at timestamp,
  ADD COLUMN IF NOT EXISTS updated_by varchar(255),
  ADD COLUMN IF NOT EXISTS deleted_at timestamp,
  ADD COLUMN IF NOT EXISTS is_active  boolean,
  ADD COLUMN IF NOT EXISTS version    bigint;

-- Initialize flags if needed
UPDATE public.purchase_order_lines
   SET is_active = COALESCE(is_active, TRUE)
 WHERE is_active IS NULL;

-- Backfill from old names if present
DO $$
BEGIN
  IF column_exists('public','purchase_order_lines','quantity_ordered') THEN
    UPDATE public.purchase_order_lines
       SET ordered_quantity = COALESCE(ordered_quantity, quantity_ordered)
     WHERE ordered_quantity IS NULL;
  END IF;

  IF column_exists('public','purchase_order_lines','quantity_received') THEN
    UPDATE public.purchase_order_lines
       SET received_quantity = COALESCE(received_quantity, quantity_received)
     WHERE received_quantity IS NULL;
  END IF;
END$$;

-- Make line_total a normal column regardless of how it was defined
DO $$
DECLARE
  is_generated boolean;
  has_default boolean;
BEGIN
  -- Detect if line_total is a generated column
  SELECT (attgenerated <> '')
  INTO is_generated
  FROM pg_attribute a
  JOIN pg_class c ON c.oid = a.attrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
  WHERE n.nspname='public'
    AND c.relname='purchase_order_lines'
    AND a.attname='line_total';

  IF COALESCE(is_generated, FALSE) THEN
    -- Generated -> make it regular (keeps stored values)
    EXECUTE 'ALTER TABLE public.purchase_order_lines ALTER COLUMN line_total DROP EXPRESSION';
  ELSE
    -- If not generated, check & drop DEFAULT if present
    SELECT EXISTS (
      SELECT 1
      FROM pg_attrdef d
      JOIN pg_attribute a ON a.attrelid = d.adrelid AND a.attnum = d.adnum
      JOIN pg_class c ON c.oid = d.adrelid
      JOIN pg_namespace n ON n.oid = c.relnamespace
      WHERE n.nspname = 'public'
        AND c.relname = 'purchase_order_lines'
        AND a.attname = 'line_total'
    ) INTO has_default;

    IF has_default THEN
      EXECUTE 'ALTER TABLE public.purchase_order_lines ALTER COLUMN line_total DROP DEFAULT';
    END IF;
  END IF;

  -- Normalize type (no-op if already numeric(15,2)); adjust if entity differs
  EXECUTE 'ALTER TABLE public.purchase_order_lines ALTER COLUMN line_total TYPE numeric(15,2)';
END$$;

-- Recompute existing values once
UPDATE public.purchase_order_lines
   SET line_total = COALESCE(ordered_quantity, 0) * COALESCE(unit_price, 0);

-- Create/replace trigger function to maintain line_total going forward
CREATE OR REPLACE FUNCTION public.fn_pol_set_line_total()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
  NEW.line_total := COALESCE(NEW.ordered_quantity, 0) * COALESCE(NEW.unit_price, 0);
  RETURN NEW;
END
$$;

-- (Re)create trigger that fires on insert or when qty/price change
DROP TRIGGER IF EXISTS trg_pol_line_total_biu ON public.purchase_order_lines;

CREATE TRIGGER trg_pol_line_total_biu
BEFORE INSERT OR UPDATE OF ordered_quantity, unit_price
ON public.purchase_order_lines
FOR EACH ROW
EXECUTE FUNCTION public.fn_pol_set_line_total();

-- Safely drop old columns if still present
DO $$
BEGIN
  IF column_exists('public','purchase_order_lines','quantity_ordered') THEN
    ALTER TABLE public.purchase_order_lines DROP COLUMN quantity_ordered;
  END IF;

  IF column_exists('public','purchase_order_lines','quantity_received') THEN
    ALTER TABLE public.purchase_order_lines DROP COLUMN quantity_received;
  END IF;
END$$;

-- Helpful indexes
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = current_schema() AND indexname = 'idx_pol_po_id'
  ) THEN
    CREATE INDEX idx_pol_po_id ON public.purchase_order_lines(purchase_order_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_indexes WHERE schemaname = current_schema() AND indexname = 'idx_pol_deleted_at'
  ) THEN
    CREATE INDEX idx_pol_deleted_at ON public.purchase_order_lines(deleted_at);
  END IF;
END$$;
