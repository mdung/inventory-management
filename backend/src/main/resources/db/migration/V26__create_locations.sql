CREATE TABLE IF NOT EXISTS locations (
  id                 uuid PRIMARY KEY,
  tenant_id          varchar(100) NOT NULL,

  warehouse_id       uuid NOT NULL,
  parent_location_id uuid,

  code               varchar(100),
  name               varchar(200),
  description        varchar(1000),

  location_type      varchar(50),
  is_storage         boolean,
  is_pickable        boolean,

  aisle              varchar(50),
  rack               varchar(50),
  level              varchar(50),
  position           varchar(50),

  capacity           numeric(19,4),
  capacity_unit      varchar(20),

  sort_order         integer,

  is_active          boolean DEFAULT true,

  created_at         timestamp with time zone,
  created_by         varchar(100),
  updated_at         timestamp with time zone,
  updated_by         varchar(100),
  deleted_at         timestamp with time zone,
  version            bigint
);

-- FKs (adjust referenced table/column names if yours differ)
ALTER TABLE locations
  ADD CONSTRAINT fk_locations_warehouse
    FOREIGN KEY (warehouse_id) REFERENCES warehouses(id);

ALTER TABLE locations
  ADD CONSTRAINT fk_locations_parent
    FOREIGN KEY (parent_location_id) REFERENCES locations(id);

-- Helpful indexes
CREATE INDEX IF NOT EXISTS idx_locations_tenant      ON locations(tenant_id);
CREATE INDEX IF NOT EXISTS idx_locations_warehouse   ON locations(warehouse_id);
CREATE INDEX IF NOT EXISTS idx_locations_parent      ON locations(parent_location_id);
CREATE INDEX IF NOT EXISTS idx_locations_code        ON locations(code);
CREATE INDEX IF NOT EXISTS idx_locations_deleted_at  ON locations(deleted_at);
