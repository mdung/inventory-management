-- =============================================================================
-- V1__baseline.sql - Baseline database schema for Inventory Management System
-- =============================================================================

-- Enable required PostgreSQL extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- =============================================================================
-- TENANT MANAGEMENT
-- =============================================================================

-- Tenants table for multi-tenancy support
CREATE TABLE tenants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),
    timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
    locale VARCHAR(10) NOT NULL DEFAULT 'en',
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    address JSONB,
    contact_info JSONB,
    settings JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    version INTEGER NOT NULL DEFAULT 1
);

-- Create index on tenant code for fast lookups
CREATE INDEX idx_tenants_code ON tenants(code);
CREATE INDEX idx_tenants_status ON tenants(status);

-- =============================================================================
-- USER MANAGEMENT & RBAC
-- =============================================================================

-- Users table
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    display_name VARCHAR(200),
    phone VARCHAR(20),
    locale VARCHAR(10) NOT NULL DEFAULT 'en',
    timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'PENDING')),
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at TIMESTAMPTZ,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until TIMESTAMPTZ,
    preferences JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, email)
);

-- Create indexes for user lookups
CREATE INDEX idx_users_tenant_id ON users(tenant_id);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- Roles table
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_system BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, name)
);

-- Create indexes for roles
CREATE INDEX idx_roles_tenant_id ON roles(tenant_id);
CREATE INDEX idx_roles_name ON roles(tenant_id, name);

-- Permissions table
CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    module VARCHAR(50) NOT NULL,
    resource VARCHAR(50) NOT NULL,
    action VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version INTEGER NOT NULL DEFAULT 1
);

-- Create index on permission code
CREATE INDEX idx_permissions_code ON permissions(code);
CREATE INDEX idx_permissions_module ON permissions(module);

-- Role-Permission mapping table
CREATE TABLE role_permissions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    granted_by UUID,
    UNIQUE(role_id, permission_id)
);

-- Create indexes for role-permission mapping
CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);
CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);

-- User-Role mapping table
CREATE TABLE user_roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    assigned_by UUID,
    UNIQUE(user_id, role_id)
);

-- Create indexes for user-role mapping
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);

-- =============================================================================
-- AUDIT LOGGING
-- =============================================================================

-- Audit log table for tracking all changes
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID REFERENCES tenants(id) ON DELETE SET NULL,
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID,
    old_values JSONB,
    new_values JSONB,
    ip_address INET,
    user_agent TEXT,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    metadata JSONB
);

-- Create indexes for audit logging
CREATE INDEX idx_audit_logs_tenant_id ON audit_logs(tenant_id);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);

-- =============================================================================
-- SYSTEM CONFIGURATION
-- =============================================================================

-- System configuration table
CREATE TABLE system_configs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id UUID REFERENCES tenants(id) ON DELETE CASCADE,
    config_key VARCHAR(100) NOT NULL,
    config_value TEXT,
    config_type VARCHAR(50) NOT NULL DEFAULT 'STRING',
    description TEXT,
    is_system BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    version INTEGER NOT NULL DEFAULT 1,
    UNIQUE(tenant_id, config_key)
);

-- Create indexes for system configs
CREATE INDEX idx_system_configs_tenant_id ON system_configs(tenant_id);
CREATE INDEX idx_system_configs_key ON system_configs(config_key);

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Insert default tenant
INSERT INTO tenants (id, code, name, description, status, timezone, locale, currency) 
VALUES (
    uuid_generate_v4(),
    'demo-tenant-001',
    'Demo Tenant',
    'Default demo tenant for development and testing',
    'ACTIVE',
    'UTC',
    'en',
    'USD'
);

-- Insert system permissions
INSERT INTO permissions (code, name, description, module, resource, action) VALUES
-- User Management
('USER_CREATE', 'Create User', 'Create new users', 'admin', 'user', 'create'),
('USER_READ', 'Read User', 'View user information', 'admin', 'user', 'read'),
('USER_UPDATE', 'Update User', 'Modify user information', 'admin', 'user', 'update'),
('USER_DELETE', 'Delete User', 'Remove users', 'admin', 'user', 'delete'),

-- Role Management
('ROLE_CREATE', 'Create Role', 'Create new roles', 'admin', 'role', 'create'),
('ROLE_READ', 'Read Role', 'View role information', 'admin', 'role', 'read'),
('ROLE_UPDATE', 'Update Role', 'Modify role information', 'admin', 'role', 'update'),
('ROLE_DELETE', 'Delete Role', 'Remove roles', 'admin', 'role', 'delete'),

-- Product Management
('PRODUCT_CREATE', 'Create Product', 'Create new products', 'masterdata', 'product', 'create'),
('PRODUCT_READ', 'Read Product', 'View product information', 'masterdata', 'product', 'read'),
('PRODUCT_UPDATE', 'Update Product', 'Modify product information', 'masterdata', 'product', 'update'),
('PRODUCT_DELETE', 'Delete Product', 'Remove products', 'masterdata', 'product', 'delete'),

-- Inventory Management
('INVENTORY_READ', 'Read Inventory', 'View stock levels and movements', 'inventory', 'stock', 'read'),
('INVENTORY_ADJUST', 'Adjust Inventory', 'Make inventory adjustments', 'inventory', 'stock', 'adjust'),
('INVENTORY_TRANSFER', 'Transfer Inventory', 'Transfer stock between locations', 'inventory', 'stock', 'transfer'),
('INVENTORY_RESERVE', 'Reserve Inventory', 'Reserve stock for orders', 'inventory', 'stock', 'reserve'),

-- Purchasing
('PO_CREATE', 'Create PO', 'Create purchase orders', 'purchasing', 'po', 'create'),
('PO_READ', 'Read PO', 'View purchase orders', 'purchasing', 'po', 'read'),
('PO_UPDATE', 'Update PO', 'Modify purchase orders', 'purchasing', 'po', 'update'),
('PO_APPROVE', 'Approve PO', 'Approve purchase orders', 'purchasing', 'po', 'approve'),
('GRN_CREATE', 'Create GRN', 'Create goods receipt notes', 'purchasing', 'grn', 'create'),
('GRN_READ', 'Read GRN', 'View goods receipt notes', 'purchasing', 'grn', 'read'),

-- Sales
('SO_CREATE', 'Create SO', 'Create sales orders', 'sales', 'so', 'create'),
('SO_READ', 'Read SO', 'View sales orders', 'sales', 'so', 'read'),
('SO_UPDATE', 'Update SO', 'Modify sales orders', 'sales', 'so', 'update'),
('SO_PROCESS', 'Process SO', 'Process sales orders', 'sales', 'so', 'process'),
('PICK_CREATE', 'Create Pick', 'Create pick tasks', 'sales', 'pick', 'create'),
('PICK_READ', 'Read Pick', 'View pick tasks', 'sales', 'pick', 'read'),

-- Reporting
('REPORT_READ', 'Read Reports', 'View reports and analytics', 'reporting', 'report', 'read'),
('REPORT_EXPORT', 'Export Reports', 'Export reports to various formats', 'reporting', 'report', 'export'),

-- System Administration
('SYSTEM_CONFIG', 'System Config', 'Modify system configuration', 'admin', 'system', 'config'),
('AUDIT_READ', 'Read Audit Logs', 'View audit logs', 'admin', 'audit', 'read');

-- Insert default roles
INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'System Administrator',
    'Full system access with all permissions',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'Inventory Manager',
    'Manage inventory operations and stock levels',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'Warehouse Operator',
    'Perform warehouse operations like picking and receiving',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'Sales Representative',
    'Create and manage sales orders',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'Procurement Officer',
    'Manage purchasing and supplier relationships',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO roles (id, tenant_id, name, description, is_system, status) 
SELECT 
    uuid_generate_v4(),
    t.id,
    'Auditor',
    'Read-only access for auditing purposes',
    TRUE,
    'ACTIVE'
FROM tenants t WHERE t.code = 'demo-tenant-001';

-- Insert default admin user
INSERT INTO users (id, tenant_id, email, password_hash, first_name, last_name, display_name, status, email_verified)
SELECT 
    uuid_generate_v4(),
    t.id,
    'admin@inventory.com',
    crypt('admin123', gen_salt('bf', 12)),
    'System',
    'Administrator',
    'System Admin',
    'ACTIVE',
    TRUE
FROM tenants t WHERE t.code = 'demo-tenant-001';

-- Assign admin role to admin user
INSERT INTO user_roles (user_id, role_id, assigned_by)
SELECT 
    u.id,
    r.id,
    u.id
FROM users u
JOIN roles r ON r.name = 'System Administrator'
JOIN tenants t ON u.tenant_id = t.id AND r.tenant_id = t.id
WHERE u.email = 'admin@inventory.com' AND t.code = 'demo-tenant-001';

-- Assign permissions to roles
-- System Administrator gets all permissions
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
CROSS JOIN permissions p
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'System Administrator';

-- Inventory Manager permissions
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PRODUCT_READ', 'PRODUCT_UPDATE',
    'INVENTORY_READ', 'INVENTORY_ADJUST', 'INVENTORY_TRANSFER', 'INVENTORY_RESERVE',
    'PO_READ', 'GRN_READ', 'GRN_CREATE',
    'SO_READ', 'PICK_READ',
    'REPORT_READ', 'REPORT_EXPORT'
)
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'Inventory Manager';

-- Warehouse Operator permissions
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PRODUCT_READ',
    'INVENTORY_READ', 'INVENTORY_ADJUST', 'INVENTORY_TRANSFER',
    'GRN_READ', 'GRN_CREATE',
    'PICK_READ', 'PICK_CREATE'
)
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'Warehouse Operator';

-- Sales Representative permissions
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PRODUCT_READ',
    'INVENTORY_READ', 'INVENTORY_RESERVE',
    'SO_CREATE', 'SO_READ', 'SO_UPDATE', 'SO_PROCESS',
    'PICK_READ',
    'REPORT_READ'
)
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'Sales Representative';

-- Procurement Officer permissions
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PRODUCT_READ', 'PRODUCT_UPDATE',
    'PO_CREATE', 'PO_READ', 'PO_UPDATE', 'PO_APPROVE',
    'GRN_READ', 'GRN_CREATE',
    'REPORT_READ'
)
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'Procurement Officer';

-- Auditor permissions (read-only)
INSERT INTO role_permissions (role_id, permission_id, granted_by)
SELECT 
    r.id,
    p.id,
    u.id
FROM roles r
JOIN permissions p ON p.code IN (
    'PRODUCT_READ',
    'INVENTORY_READ',
    'PO_READ',
    'SO_READ',
    'REPORT_READ',
    'AUDIT_READ'
)
JOIN users u ON u.email = 'admin@inventory.com'
WHERE r.name = 'Auditor';

-- Insert default system configurations
INSERT INTO system_configs (tenant_id, config_key, config_value, config_type, description, is_system)
SELECT 
    t.id,
    'system.name',
    'Inventory Management System',
    'STRING',
    'System display name',
    TRUE
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO system_configs (tenant_id, config_key, config_value, config_type, description, is_system)
SELECT 
    t.id,
    'inventory.allow_negative_stock',
    'false',
    'BOOLEAN',
    'Allow negative stock levels',
    TRUE
FROM tenants t WHERE t.code = 'demo-tenant-001';

INSERT INTO system_configs (tenant_id, config_key, config_value, config_type, description, is_system)
SELECT 
    t.id,
    'inventory.default_cost_method',
    'FIFO',
    'STRING',
    'Default inventory costing method',
    TRUE
FROM tenants t WHERE t.code = 'demo-tenant-001';

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    NEW.version = OLD.version + 1;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at columns
CREATE TRIGGER update_tenants_updated_at BEFORE UPDATE ON tenants
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_roles_updated_at BEFORE UPDATE ON roles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_permissions_updated_at BEFORE UPDATE ON permissions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_system_configs_updated_at BEFORE UPDATE ON system_configs
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Create function to log audit events
CREATE OR REPLACE FUNCTION log_audit_event(
    p_tenant_id UUID,
    p_user_id UUID,
    p_action VARCHAR(50),
    p_entity_type VARCHAR(100),
    p_entity_id UUID,
    p_old_values JSONB DEFAULT NULL,
    p_new_values JSONB DEFAULT NULL,
    p_ip_address INET DEFAULT NULL,
    p_user_agent TEXT DEFAULT NULL,
    p_metadata JSONB DEFAULT NULL
)
RETURNS UUID AS $$
DECLARE
    v_audit_id UUID;
BEGIN
    INSERT INTO audit_logs (
        tenant_id, user_id, action, entity_type, entity_id,
        old_values, new_values, ip_address, user_agent, metadata
    ) VALUES (
        p_tenant_id, p_user_id, p_action, p_entity_type, p_entity_id,
        p_old_values, p_new_values, p_ip_address, p_user_agent, p_metadata
    ) RETURNING id INTO v_audit_id;
    
    RETURN v_audit_id;
END;
$$ LANGUAGE plpgsql; 