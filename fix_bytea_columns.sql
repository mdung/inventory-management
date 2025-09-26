-- =============================================================================
-- Fix bytea columns in products table
-- =============================================================================

-- First, let's check the current data types
SELECT column_name, data_type, character_maximum_length 
FROM information_schema.columns 
WHERE table_name = 'products' 
  AND column_name IN ('name', 'sku');

-- Drop any dependent materialized views first
DROP MATERIALIZED VIEW IF EXISTS v_inventory_valuation CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_stock_on_hand CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_stock_movement_summary CASCADE;

-- Force convert the columns to proper text types
-- This will handle both bytea and text data safely
ALTER TABLE products 
  ALTER COLUMN name TYPE VARCHAR(200) 
  USING CASE 
    WHEN pg_typeof(name)::text = 'bytea' 
    THEN convert_from(name::bytea, 'UTF8')
    ELSE name::text 
  END,
  ALTER COLUMN sku TYPE VARCHAR(100) 
  USING CASE 
    WHEN pg_typeof(sku)::text = 'bytea' 
    THEN convert_from(sku::bytea, 'UTF8')
    ELSE sku::text 
  END;

-- Verify the conversion worked
SELECT column_name, data_type, character_maximum_length 
FROM information_schema.columns 
WHERE table_name = 'products' 
  AND column_name IN ('name', 'sku');

-- Test a simple query to make sure LOWER() works
SELECT id, name, sku, LOWER(name) as lower_name, LOWER(sku) as lower_sku 
FROM products 
LIMIT 5;
