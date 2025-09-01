-- ============================================
-- Product Categories (idempotent migration)
-- ============================================

-- 1) Table (create if missing)
CREATE TABLE IF NOT EXISTS public.product_categories (
    id                  uuid PRIMARY KEY,
    tenant_id           varchar(255) NOT NULL,
    code                varchar(50)  NOT NULL,
    name                varchar(100) NOT NULL,
    description         varchar(500),
    is_active           boolean DEFAULT TRUE,
    parent_category_id  uuid,
    sort_order          integer DEFAULT 0,
    image_url           varchar(500),
    version             bigint  DEFAULT 0,
    created_at          timestamp with time zone NOT NULL,
    updated_at          timestamp with time zone,
    deleted_at          timestamp with time zone
);

-- 2) Columns (ensure they exist when the table pre-dates this file)
ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS is_active boolean DEFAULT TRUE;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS parent_category_id uuid;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS sort_order integer DEFAULT 0;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS image_url varchar(500);

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS version bigint DEFAULT 0;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS created_at timestamp with time zone NOT NULL;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS updated_at timestamp with time zone;

ALTER TABLE public.product_categories
    ADD COLUMN IF NOT EXISTS deleted_at timestamp with time zone;

-- 3) Constraints (add only if missing)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_parent_category'
          AND conrelid = 'public.product_categories'::regclass
    ) THEN
        ALTER TABLE public.product_categories
            ADD CONSTRAINT fk_parent_category
            FOREIGN KEY (parent_category_id)
            REFERENCES public.product_categories(id)
            ON DELETE SET NULL;
    END IF;
END$$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'uq_tenant_code'
          AND conrelid = 'public.product_categories'::regclass
    ) THEN
        ALTER TABLE public.product_categories
            ADD CONSTRAINT uq_tenant_code UNIQUE (tenant_id, code);
    END IF;
END$$;

-- 4) Indexes (harmless if already there)
CREATE INDEX IF NOT EXISTS idx_product_categories_tenant_code
    ON public.product_categories(tenant_id, code);

CREATE INDEX IF NOT EXISTS idx_product_categories_tenant_name
    ON public.product_categories(tenant_id, name);

CREATE INDEX IF NOT EXISTS idx_product_categories_parent
    ON public.product_categories(parent_category_id);

-- 5) Comments (columns now guaranteed to exist)
COMMENT ON TABLE  public.product_categories
    IS 'Stores product categories with hierarchical structure';
COMMENT ON COLUMN public.product_categories.tenant_id
    IS 'Tenant identifier for multi-tenancy support';
COMMENT ON COLUMN public.product_categories.parent_category_id
    IS 'Self-referential foreign key for category hierarchy';
COMMENT ON COLUMN public.product_categories.is_active
    IS 'Flag indicating if the category is active';

-- 6) Trigger function (schema-qualified)
CREATE OR REPLACE FUNCTION public.update_updated_at_column()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at := NOW();
    RETURN NEW;
END;
$$;

-- 7) Trigger (drop if exists, then create)
DROP TRIGGER IF EXISTS update_product_categories_updated_at
    ON public.product_categories;

CREATE TRIGGER update_product_categories_updated_at
BEFORE UPDATE ON public.product_categories
FOR EACH ROW
EXECUTE FUNCTION public.update_updated_at_column();
