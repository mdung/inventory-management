-- =============================================================================
-- V30__convert_sales_order_status_to_varchar.sql
-- Convert sales_orders.status column from enum to VARCHAR(32), handling views
-- =============================================================================

-- 1. Drop dependent materialized views (they block ALTER TABLE changes)
DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM pg_matviews
    WHERE schemaname = 'public' AND matviewname = 'v_customer_performance'
  ) THEN
    EXECUTE 'DROP MATERIALIZED VIEW IF EXISTS public.v_customer_performance';
  END IF;

  IF EXISTS (
    SELECT 1 FROM pg_matviews
    WHERE schemaname = 'public' AND matviewname = 'v_sales_summary'
  ) THEN
    EXECUTE 'DROP MATERIALIZED VIEW IF EXISTS public.v_sales_summary';
  END IF;
END $$;

-- 2. Convert enum -> VARCHAR only if still enum
DO $$
BEGIN
  IF EXISTS (
    SELECT 1
    FROM information_schema.columns c
    WHERE c.table_schema = 'public'
      AND c.table_name  = 'sales_orders'
      AND c.column_name = 'status'
      AND c.data_type   = 'USER-DEFINED'
  ) THEN
    ALTER TABLE public.sales_orders
      ALTER COLUMN status TYPE VARCHAR(32)
      USING status::text;
  END IF;
END $$;

-- 3. Recreate the materialized views with the same definitions as before
-- ⚠ IMPORTANT: Replace the SELECTs below with your actual definitions
-- (copy them from your repo or from pg_dump -s)

-- CREATE MATERIALIZED VIEW public.v_customer_performance AS
-- SELECT
--   -- ... original SELECT body ...
-- ;

-- CREATE MATERIALIZED VIEW public.v_sales_summary AS
-- SELECT
--   -- ... original SELECT body ...
-- ;
