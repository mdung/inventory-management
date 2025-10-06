-- =============================================================================
-- V30__convert_status_to_varchar.sql
-- Safely convert sales_orders.status from enum (so_status) to VARCHAR(50)
-- - Checks the column exists and is currently using the so_status enum
-- - Idempotent: if already VARCHAR or column missing, does nothing
-- - Preserves existing values via explicit ::text cast
-- =============================================================================

DO $$
BEGIN
  -- Only apply if the column exists AND is currently using the 'so_status' enum
  IF EXISTS (
    SELECT 1
    FROM information_schema.columns c
    WHERE c.table_schema = 'public'
      AND c.table_name   = 'sales_orders'
      AND c.column_name  = 'status'
      AND c.data_type    = 'USER-DEFINED'
      AND c.udt_name     = 'so_status'  -- ensure it's the enum, not already varchar
  ) THEN
    ALTER TABLE public.sales_orders
      ALTER COLUMN status TYPE VARCHAR(50)
      USING status::text;  -- preserve values
  END IF;
END $$;

