-- Ensure soft-delete compatibility with BaseEntity mappings
-- Add deleted_at column to inventory tables if missing

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'stock_items' AND column_name = 'deleted_at'
    ) THEN
        ALTER TABLE stock_items ADD COLUMN deleted_at TIMESTAMPTZ NULL;
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'stock_movements' AND column_name = 'deleted_at'
    ) THEN
        ALTER TABLE stock_movements ADD COLUMN deleted_at TIMESTAMPTZ NULL;
    END IF;
END $$;


