ALTER TABLE warehouses
  ADD COLUMN IF NOT EXISTS deleted_at timestamp with time zone;

CREATE INDEX IF NOT EXISTS idx_warehouses_deleted_at
  ON warehouses (deleted_at);
