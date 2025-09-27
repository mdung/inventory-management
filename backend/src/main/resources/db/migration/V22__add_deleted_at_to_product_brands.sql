-- V22__add_deleted_at_to_product_brands.sql

-- 1) Add the soft-delete column if missing
ALTER TABLE product_brands
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

-- 2) (Optional) add helpful index for the common filter
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_indexes
        WHERE schemaname = 'public' AND indexname = 'idx_product_brands_tenant_deleted_at'
    ) THEN
        CREATE INDEX idx_product_brands_tenant_deleted_at
            ON product_brands (tenant_id, deleted_at);
    END IF;
END $$;
