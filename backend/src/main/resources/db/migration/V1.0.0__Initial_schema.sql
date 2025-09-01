-- Create product_categories table
CREATE TABLE IF NOT EXISTS product_categories (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN DEFAULT true,
    parent_category_id UUID,
    sort_order INTEGER DEFAULT 0,
    image_url VARCHAR(500),
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    deleted_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT fk_parent_category 
        FOREIGN KEY (parent_category_id) 
        REFERENCES product_categories(id) 
        ON DELETE SET NULL,
    CONSTRAINT uq_tenant_code UNIQUE (tenant_id, code)
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_product_categories_tenant_code ON product_categories(tenant_id, code);
CREATE INDEX IF NOT EXISTS idx_product_categories_tenant_name ON product_categories(tenant_id, name);
CREATE INDEX IF NOT EXISTS idx_product_categories_parent ON product_categories(parent_category_id);

-- Add comments
COMMENT ON TABLE product_categories IS 'Stores product categories with hierarchical structure';
COMMENT ON COLUMN product_categories.tenant_id IS 'Tenant identifier for multi-tenancy support';
COMMENT ON COLUMN product_categories.parent_category_id IS 'Self-referential foreign key for category hierarchy';
COMMENT ON COLUMN product_categories.is_active IS 'Flag indicating if the category is active';

-- Create a function to automatically set created_at and updated_at timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create a trigger to update the updated_at column
CREATE TRIGGER update_product_categories_updated_at
BEFORE UPDATE ON product_categories
FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();
