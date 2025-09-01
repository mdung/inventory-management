-- =============================================================================
-- V6__seed_data.sql - Seed initial data for Inventory Management System
-- =============================================================================

-- =============================================================================
-- TENANT DATA
-- =============================================================================

-- Insert default tenant
INSERT INTO tenants (id, code, name, description, status, timezone, locale, currency, address, contact_info, settings, created_at, updated_at, version) VALUES
(
    '550e8400-e29b-41d4-a716-446655440001',
    'HMS_MAIN',
    'Hospital Management System',
    'Main hospital inventory and stock management system',
    'ACTIVE',
    'UTC',
    'en',
    'USD',
    '{"street": "123 Medical Center Dr", "city": "Healthcare City", "state": "HC", "zip": "12345", "country": "USA"}',
    '{"email": "admin@hms.com", "phone": "+1-555-0123", "website": "https://hms.com"}',
    '{"features": {"barcode_scanning": true, "lot_serial_tracking": true, "multi_warehouse": true, "advanced_reporting": true}}',
    NOW(),
    NOW(),
    1
);

-- =============================================================================
-- USER MANAGEMENT & RBAC DATA
-- =============================================================================

-- Insert default admin user (password: admin123)
INSERT INTO users (id, tenant_id, email, password_hash, first_name, last_name, display_name, phone, locale, timezone, status, email_verified, created_at, updated_at, version) VALUES
(
    '550e8400-e29b-41d4-a716-446655440002',
    '550e8400-e29b-41d4-a716-446655440001',
    'admin@hms.com',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa',
    'System',
    'Administrator',
    'System Admin',
    '+1-555-0123',
    'en',
    'UTC',
    'ACTIVE',
    true,
    NOW(),
    NOW(),
    1
);

-- Insert roles
INSERT INTO roles (id, tenant_id, name, description, is_system, status, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440001', 'SUPER_ADMIN', 'Full system access', true, 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440004', '550e8400-e29b-41d4-a716-446655440001', 'INVENTORY_MANAGER', 'Inventory management access', false, 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440005', '550e8400-e29b-41d4-a716-446655440001', 'PURCHASING_MANAGER', 'Purchasing management access', false, 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440006', '550e8400-e29b-41d4-a716-446655440001', 'SALES_MANAGER', 'Sales management access', false, 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440007', '550e8400-e29b-41d4-a716-446655440001', 'WAREHOUSE_OPERATOR', 'Warehouse operations access', false, 'ACTIVE', NOW(), NOW(), 1);

-- Insert permissions
INSERT INTO permissions (id, code, name, description, module, resource, action, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440008', 'TENANT_READ', 'Read Tenant', 'Read tenant information', 'TENANT', 'TENANT', 'READ', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440009', 'TENANT_WRITE', 'Write Tenant', 'Create/Update tenant information', 'TENANT', 'TENANT', 'WRITE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440010', 'USER_READ', 'Read Users', 'Read user information', 'USER', 'USER', 'READ', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440011', 'USER_WRITE', 'Write Users', 'Create/Update user information', 'USER', 'USER', 'WRITE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440012', 'PRODUCT_READ', 'Read Products', 'Read product information', 'PRODUCT', 'PRODUCT', 'READ', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440013', 'PRODUCT_WRITE', 'Write Products', 'Create/Update product information', 'PRODUCT', 'PRODUCT', 'WRITE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440014', 'INVENTORY_READ', 'Read Inventory', 'Read inventory information', 'INVENTORY', 'INVENTORY', 'READ', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440015', 'INVENTORY_WRITE', 'Write Inventory', 'Create/Update inventory information', 'INVENTORY', 'INVENTORY', 'WRITE', NOW(), NOW(), 1);

-- Insert user roles
INSERT INTO user_roles (id, user_id, role_id, tenant_id, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440016', '550e8400-e29b-41d4-a716-446655440002', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1);

-- Insert role permissions
INSERT INTO role_permissions (id, role_id, permission_id, tenant_id, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440017', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440008', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440018', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440009', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440019', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440020', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440011', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440021', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440012', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440022', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440013', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440023', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440014', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440024', '550e8400-e29b-41d4-a716-446655440003', '550e8400-e29b-41d4-a716-446655440015', '550e8400-e29b-41d4-a716-446655440001', NOW(), NOW(), 1);

-- =============================================================================
-- MASTER DATA - PRODUCT CATEGORIES & BRANDS
-- =============================================================================

-- Insert product categories
INSERT INTO product_categories (id, tenant_id, name, description, code, status, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440025', '550e8400-e29b-41d4-a716-446655440001', 'Medical Supplies', 'General medical supplies and equipment', 'MED_SUPPLIES', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440026', '550e8400-e29b-41d4-a716-446655440001', 'Pharmaceuticals', 'Medications and drugs', 'PHARMA', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440027', '550e8400-e29b-41d4-a716-446655440001', 'Surgical Instruments', 'Surgical tools and instruments', 'SURGICAL', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440028', '550e8400-e29b-41d4-a716-446655440001', 'Laboratory Equipment', 'Lab testing and diagnostic equipment', 'LAB_EQUIP', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440029', '550e8400-e29b-41d4-a716-446655440001', 'Personal Protective Equipment', 'PPE for healthcare workers', 'PPE', 'ACTIVE', NOW(), NOW(), 1);

-- Insert product brands
INSERT INTO product_brands (id, tenant_id, name, description, status, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440030', '550e8400-e29b-41d4-a716-446655440001', 'MediCorp', 'Leading medical equipment manufacturer', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440031', '550e8400-e29b-41d4-a716-446655440001', 'PharmaTech', 'Pharmaceutical solutions provider', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440032', '550e8400-e29b-41d4-a716-446655440001', 'SurgicalPro', 'Professional surgical instruments', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440033', '550e8400-e29b-41d4-a716-446655440001', 'LabEquip', 'Laboratory equipment specialists', 'ACTIVE', NOW(), NOW(), 1);

-- =============================================================================
-- MASTER DATA - PRODUCTS
-- =============================================================================

-- Insert sample products
INSERT INTO products (id, tenant_id, sku, name, description, category_id, brand_id, uom, barcode, cost_method, reorder_point, min_stock, max_stock, lead_time_days, tax_rate, status, is_lot_tracked, is_serial_tracked, expiry_tracking, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440034', '550e8400-e29b-41d4-a716-446655440001', 'MS001', 'Surgical Masks', 'Disposable surgical face masks', '550e8400-e29b-41d4-a716-446655440025', '550e8400-e29b-41d4-a716-446655440030', 'BOX', '1234567890123', 'FIFO', 100, 50, 1000, 7, 0.08, 'ACTIVE', false, false, false, NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440035', '550e8400-e29b-41d4-a716-446655440001', 'MS002', 'Nitrile Gloves', 'Disposable nitrile examination gloves', '550e8400-e29b-41d4-a716-446655440025', '550e8400-e29b-41d4-a716-446655440030', 'BOX', '1234567890124', 'FIFO', 200, 100, 2000, 7, 0.08, 'ACTIVE', false, false, false, NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440036', '550e8400-e29b-41d4-a716-446655440001', 'PH001', 'Paracetamol 500mg', 'Pain relief medication', '550e8400-e29b-41d4-a716-446655440026', '550e8400-e29b-41d4-a716-446655440031', 'TABLET', '1234567890125', 'FIFO', 500, 200, 5000, 14, 0.08, 'ACTIVE', true, false, true, NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440037', '550e8400-e29b-41d4-a716-446655440001', 'SI001', 'Scalpel Handle #3', 'Surgical scalpel handle', '550e8400-e29b-41d4-a716-446655440027', '550e8400-e29b-41d4-a716-446655440032', 'PCS', '1234567890126', 'STANDARD', 50, 20, 200, 21, 0.08, 'ACTIVE', false, true, false, NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440038', '550e8400-e29b-41d4-a716-446655440001', 'LE001', 'Digital Thermometer', 'Digital medical thermometer', '550e8400-e29b-41d4-a716-446655440028', '550e8400-e29b-41d4-a716-446655440033', 'PCS', '1234567890127', 'STANDARD', 25, 10, 100, 14, 0.08, 'ACTIVE', false, true, false, NOW(), NOW(), 1);

-- =============================================================================
-- MASTER DATA - WAREHOUSES & LOCATIONS
-- =============================================================================

-- Insert warehouses
INSERT INTO warehouses (id, tenant_id, code, name, description, type, status, address, contact_info, operating_hours, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440039', '550e8400-e29b-41d4-a716-446655440001', 'WH001', 'Main Hospital Warehouse', 'Primary warehouse for hospital supplies', 'HOSPITAL', 'ACTIVE', '{"street": "123 Medical Center Dr", "city": "Healthcare City", "state": "HC", "zip": "12345", "country": "USA"}', '{"email": "warehouse@hms.com", "phone": "+1-555-0124"}', '{"monday": {"open": "08:00", "close": "18:00"}, "tuesday": {"open": "08:00", "close": "18:00"}, "wednesday": {"open": "08:00", "close": "18:00"}, "thursday": {"open": "08:00", "close": "18:00"}, "friday": {"open": "08:00", "close": "18:00"}}', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440040', '550e8400-e29b-41d4-a716-446655440001', 'WH002', 'Pharmacy Storage', 'Dedicated storage for pharmaceutical products', 'PHARMACY', 'ACTIVE', '{"street": "123 Medical Center Dr", "city": "Healthcare City", "state": "HC", "zip": "12345", "country": "USA"}', '{"email": "pharmacy@hms.com", "phone": "+1-555-0125"}', '{"monday": {"open": "07:00", "close": "19:00"}, "tuesday": {"open": "07:00", "close": "19:00"}, "wednesday": {"open": "07:00", "close": "19:00"}, "thursday": {"open": "07:00", "close": "19:00"}, "friday": {"open": "07:00", "close": "19:00"}, "saturday": {"open": "08:00", "close": "16:00"}}', NOW(), NOW(), 1);

-- Insert warehouse locations
INSERT INTO warehouse_locations (id, warehouse_id, code, name, description, type, status, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440041', '550e8400-e29b-41d4-a716-446655440039', 'A01', 'Aisle A - Section 1', 'General medical supplies storage', 'STORAGE', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440042', '550e8400-e29b-41d4-a716-446655440039', 'A02', 'Aisle A - Section 2', 'Surgical instruments storage', 'STORAGE', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440043', '550e8400-e29b-41d4-a716-446655440039', 'B01', 'Aisle B - Section 1', 'Laboratory equipment storage', 'STORAGE', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440044', '550e8400-e29b-41d4-a716-446655440040', 'P01', 'Pharmacy Section 1', 'Controlled substance storage', 'STORAGE', 'ACTIVE', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440045', '550e8400-e29b-41d4-a716-446655440040', 'P02', 'Pharmacy Section 2', 'General medication storage', 'STORAGE', 'ACTIVE', NOW(), NOW(), 1);

-- =============================================================================
-- MASTER DATA - SUPPLIERS & CUSTOMERS
-- =============================================================================

-- Insert suppliers
INSERT INTO suppliers (id, tenant_id, code, name, description, status, address, contact_info, payment_terms, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440046', '550e8400-e29b-41d4-a716-446655440001', 'SUP001', 'MediCorp Supplies', 'Medical equipment and supplies supplier', 'ACTIVE', '{"street": "456 Supplier Ave", "city": "Supply City", "state": "SC", "zip": "54321", "country": "USA"}', '{"email": "sales@medicorp.com", "phone": "+1-555-9876", "website": "https://medicorp.com"}', 'Net 30', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440047', '550e8400-e29b-41d4-a716-446655440001', 'SUP002', 'PharmaTech Solutions', 'Pharmaceutical products supplier', 'ACTIVE', '{"street": "789 Pharma St", "city": "Pharma City", "state": "PC", "zip": "67890", "country": "USA"}', '{"email": "orders@pharmatech.com", "phone": "+1-555-8765", "website": "https://pharmatech.com"}', 'Net 45', NOW(), NOW(), 1);

-- Insert customers
INSERT INTO customers (id, tenant_id, code, name, description, status, address, contact_info, payment_terms, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440048', '550e8400-e29b-41d4-a716-446655440001', 'CUST001', 'General Hospital', 'Main hospital customer', 'ACTIVE', '{"street": "123 Medical Center Dr", "city": "Healthcare City", "state": "HC", "zip": "12345", "country": "USA"}', '{"email": "purchasing@hms.com", "phone": "+1-555-0126"}', 'Net 30', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440049', '550e8400-e29b-41d4-a716-446655440001', 'CUST002', 'Emergency Department', 'Hospital emergency department', 'ACTIVE', '{"street": "123 Medical Center Dr", "city": "Healthcare City", "state": "HC", "zip": "12345", "country": "USA"}', '{"email": "ed@hms.com", "phone": "+1-555-0127"}', 'Net 30', NOW(), NOW(), 1);

-- =============================================================================
-- INVENTORY DATA - STOCK ITEMS
-- =============================================================================

-- Insert stock items
INSERT INTO stock_items (id, tenant_id, product_id, warehouse_id, location_id, quantity, available_quantity, reserved_quantity, unit_cost, average_cost, last_movement_date, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440050', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440034', '550e8400-e29b-41d4-a716-446655440039', '550e8400-e29b-41d4-a716-446655440041', 500, 450, 50, 2.50, 2.50, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440051', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440035', '550e8400-e29b-41d4-a716-446655440039', '550e8400-e29b-41d4-a716-446655440041', 1000, 800, 200, 15.00, 15.00, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440052', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440036', '550e8400-e29b-41d4-a716-446655440040', '550e8400-e29b-41d4-a716-446655440045', 2000, 1800, 200, 0.25, 0.25, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440053', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440037', '550e8400-e29b-41d4-a716-446655440039', '550e8400-e29b-41d4-a716-446655440042', 100, 80, 20, 45.00, 45.00, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440054', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440038', '550e8400-e29b-41d4-a716-446655440039', '550e8400-e29b-41d4-a716-446655440043', 50, 45, 5, 120.00, 120.00, NOW(), NOW(), NOW(), 1);

-- =============================================================================
-- BARCODE DATA
-- =============================================================================

-- Insert barcodes for products
INSERT INTO barcodes (id, value, type, entity_type, entity_id, generated_date, status, format, created_at, updated_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440055', '1234567890123', 'CODE128', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440034', NOW(), 'ACTIVE', 'PNG', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440056', '1234567890124', 'CODE128', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440035', NOW(), 'ACTIVE', 'PNG', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440057', '1234567890125', 'CODE128', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440036', NOW(), 'ACTIVE', 'PNG', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440058', '1234567890126', 'CODE128', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440037', NOW(), 'ACTIVE', 'PNG', NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440059', '1234567890127', 'CODE128', 'PRODUCT', '550e8400-e29b-41d4-a716-446655440038', NOW(), 'ACTIVE', 'PNG', NOW(), NOW(), 1);

-- =============================================================================
-- AUDIT LOG DATA
-- =============================================================================

-- Insert sample audit logs
INSERT INTO audit_logs (id, tenant_id, user_id, action, entity_type, entity_id, old_values, new_values, ip_address, user_agent, created_at, version) VALUES
('550e8400-e29b-41d4-a716-446655440060', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440002', 'CREATE', 'TENANT', '550e8400-e29b-41d4-a716-446655440001', NULL, '{"code": "HMS_MAIN", "name": "Hospital Management System"}', '127.0.0.1', 'System/1.0', NOW(), 1),
('550e8400-e29b-41d4-a716-446655440061', '550e8400-e29b-41d4-a716-446655440001', '550e8400-e29b-41d4-a716-446655440002', 'CREATE', 'USER', '550e8400-e29b-41d4-a716-446655440002', NULL, '{"email": "admin@hms.com", "first_name": "System", "last_name": "Administrator"}', '127.0.0.1', 'System/1.0', NOW(), 1);

-- =============================================================================
-- COMPLETION MESSAGE
-- =============================================================================

-- Migration completed successfully
-- Database seeded with initial data for HMS (Hospital Management System)
-- Default tenant: HMS_MAIN
-- Default admin user: admin@hms.com / admin123
-- Sample products, warehouses, suppliers, and inventory data created


