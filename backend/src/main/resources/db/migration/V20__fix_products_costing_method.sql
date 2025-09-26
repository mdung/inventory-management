-- =============================================================================
-- V20__fix_products_costing_method.sql - Add missing cost_method column
-- =============================================================================

-- Add the missing cost_method column to products table
ALTER TABLE products 
ADD COLUMN IF NOT EXISTS cost_method VARCHAR(50) DEFAULT 'FIFO';

-- Update existing products to have a default costing method
UPDATE products 
SET cost_method = 'FIFO' 
WHERE cost_method IS NULL;
