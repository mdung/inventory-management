-- V21_add_missing_columns_to_product_brands.sql
-- Align product_brands table with ProductBrand entity

ALTER TABLE product_brands
    ADD COLUMN IF NOT EXISTS code            varchar(50),
    ADD COLUMN IF NOT EXISTS contact_email   varchar(100),
    ADD COLUMN IF NOT EXISTS contact_phone   varchar(50),
    ADD COLUMN IF NOT EXISTS is_active       boolean;

-- Backfill is_active from legacy status column
UPDATE product_brands
SET is_active = CASE
                  WHEN status ILIKE 'ACTIVE'   THEN true
                  WHEN status ILIKE 'INACTIVE' THEN false
                  ELSE true
                END
WHERE is_active IS NULL;

-- Backfill code from name (slugify name into lowercase with underscores)
UPDATE product_brands
SET code = regexp_replace(lower(name), '[^a-z0-9]+', '_', 'g')
WHERE code IS NULL OR code = '';

-- Enforce not null constraints
ALTER TABLE product_brands
    ALTER COLUMN code SET NOT NULL,
    ALTER COLUMN is_active SET NOT NULL;

-- Create index used by repository queries
CREATE INDEX IF NOT EXISTS idx_product_brands_tenant_code
    ON product_brands(tenant_id, code);

-- (Optional clean-up)
-- If status is now obsolete, you can drop it later
-- ALTER TABLE product_brands DROP COLUMN status;
