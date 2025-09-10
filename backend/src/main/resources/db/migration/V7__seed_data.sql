-- =============================================================================
-- V6__seed_data.sql - Seed initial data for Inventory Management System (idempotent)
-- =============================================================================

-- Resolve tenant id inline everywhere
-- (helper subquery to avoid cross-statement CTE issues)
-- SELECT (SELECT id FROM public.tenants WHERE code='HMS_MAIN')  -- pattern used below

-- =============================================================================
-- TENANT
-- =============================================================================
INSERT INTO public.tenants
  (id, code, name, description, status, timezone, locale, currency,
   address, contact_info, settings, created_at, updated_at, version)
VALUES (
  '550e8400-e29b-41d4-a716-446655440001'::uuid,
  'HMS_MAIN',
  'Hospital Management System',
  'Main hospital inventory and stock management system',
  'ACTIVE','UTC','en','USD',
  '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}',
  '{"email":"admin@hms.com","phone":"+1-555-0123","website":"https://hms.com"}',
  '{"features":{"barcode_scanning":true,"lot_serial_tracking":true,"multi_warehouse":true,"advanced_reporting":true}}',
  NOW(), NOW(), 1
)
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    status      = EXCLUDED.status,
    timezone    = EXCLUDED.timezone,
    locale      = EXCLUDED.locale,
    currency    = EXCLUDED.currency,
    address     = EXCLUDED.address,
    contact_info= EXCLUDED.contact_info,
    settings    = EXCLUDED.settings,
    updated_at  = NOW();

-- =============================================================================
-- USER MANAGEMENT & RBAC
-- =============================================================================

-- Admin user (conflict on id to avoid needing a unique(email))
INSERT INTO public.users
  (id, tenant_id, email, password_hash, first_name, last_name, display_name,
   phone, locale, timezone, status, email_verified, created_at, updated_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440002'::uuid,
  (SELECT id FROM public.tenants WHERE code='HMS_MAIN') AS tenant_id,
  'admin@hms.com',
  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', -- admin123 (bcrypt)
  'System','Administrator','System Admin',
  '+1-555-0123','en','UTC','ACTIVE', TRUE, NOW(), NOW(), 1
ON CONFLICT (id) DO UPDATE
SET password_hash = EXCLUDED.password_hash,
    first_name    = EXCLUDED.first_name,
    last_name     = EXCLUDED.last_name,
    display_name  = EXCLUDED.display_name,
    phone         = EXCLUDED.phone,
    status        = EXCLUDED.status,
    updated_at    = NOW();

-- Roles
INSERT INTO public.roles
  (id, tenant_id, name, description, is_system, status, created_at, updated_at, version)
SELECT v.id,
       (SELECT id FROM public.tenants WHERE code='HMS_MAIN') AS tenant_id,
       v.name, v.description, v.is_system, v.status, NOW(), NOW(), 1
FROM (
  VALUES
    ('550e8400-e29b-41d4-a716-446655440003'::uuid, 'SUPER_ADMIN',        'Full system access',               TRUE,  'ACTIVE'),
    ('550e8400-e29b-41d4-a716-446655440004'::uuid, 'INVENTORY_MANAGER',  'Inventory management access',      FALSE, 'ACTIVE'),
    ('550e8400-e29b-41d4-a716-446655440005'::uuid, 'PURCHASING_MANAGER', 'Purchasing management access',     FALSE, 'ACTIVE'),
    ('550e8400-e29b-41d4-a716-446655440006'::uuid, 'SALES_MANAGER',      'Sales management access',          FALSE, 'ACTIVE'),
    ('550e8400-e29b-41d4-a716-446655440007'::uuid, 'WAREHOUSE_OPERATOR', 'Warehouse operations access',      FALSE, 'ACTIVE')
) AS v(id, name, description, is_system, status)
ON CONFLICT (id) DO UPDATE
SET description = EXCLUDED.description,
    is_system   = EXCLUDED.is_system,
    status      = EXCLUDED.status,
    updated_at  = NOW();

-- Permissions (conflict on natural key: code)
WITH perms (id, code, name, description, module, resource, action) AS (
  VALUES
  ('550e8400-e29b-41d4-a716-446655440008'::uuid,'TENANT_READ','Read Tenant','Read tenant information','TENANT','TENANT','READ'),
  ('550e8400-e29b-41d4-a716-446655440009'::uuid,'TENANT_WRITE','Write Tenant','Create/Update tenant information','TENANT','TENANT','WRITE'),
  ('550e8400-e29b-41d4-a716-446655440010'::uuid,'USER_READ','Read Users','Read user information','USER','USER','READ'),
  ('550e8400-e29b-41d4-a716-446655440011'::uuid,'USER_WRITE','Write Users','Create/Update user information','USER','USER','WRITE'),
  ('550e8400-e29b-41d4-a716-446655440012'::uuid,'PRODUCT_READ','Read Products','Read product information','PRODUCT','PRODUCT','READ'),
  ('550e8400-e29b-41d4-a716-446655440013'::uuid,'PRODUCT_WRITE','Write Products','Create/Update product information','PRODUCT','PRODUCT','WRITE'),
  ('550e8400-e29b-41d4-a716-446655440014'::uuid,'INVENTORY_READ','Read Inventory','Read inventory information','INVENTORY','INVENTORY','READ'),
  ('550e8400-e29b-41d4-a716-446655440015'::uuid,'INVENTORY_WRITE','Write Inventory','Create/Update inventory information','INVENTORY','INVENTORY','WRITE')
)
INSERT INTO public.permissions
  (id, code, name, description, module, resource, action, created_at, updated_at, version)
SELECT id, code, name, description, module, resource, action, NOW(), NOW(), 1
FROM perms
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    module      = EXCLUDED.module,
    resource    = EXCLUDED.resource,
    action      = EXCLUDED.action,
    updated_at  = NOW(),
    version     = public.permissions.version + 1;

-- Link admin user to SUPER_ADMIN role (only columns that exist in most schemas)
INSERT INTO public.user_roles (id, user_id, role_id)
SELECT
  '550e8400-e29b-41d4-a716-446655440016'::uuid,
  u.id,
  r.id
FROM public.users u
JOIN public.roles r
  ON r.name = 'SUPER_ADMIN'
 AND r.tenant_id = u.tenant_id
WHERE u.email = 'admin@hms.com'
  AND NOT EXISTS (
      SELECT 1 FROM public.user_roles ur
      WHERE ur.user_id = u.id AND ur.role_id = r.id
  );

-- Role → Permission grants (guard with NOT EXISTS to avoid needing a unique constraint)
INSERT INTO public.role_permissions (id, role_id, permission_id, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440017'::uuid, r.id, p1.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p1 ON p1.code='TENANT_READ'     WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440018'::uuid, r.id, p2.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p2 ON p2.code='TENANT_WRITE'    WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440019'::uuid, r.id, p3.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p3 ON p3.code='USER_READ'       WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440020'::uuid, r.id, p4.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p4 ON p4.code='USER_WRITE'      WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440021'::uuid, r.id, p5.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p5 ON p5.code='PRODUCT_READ'    WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440022'::uuid, r.id, p6.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p6 ON p6.code='PRODUCT_WRITE'   WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440023'::uuid, r.id, p7.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p7 ON p7.code='INVENTORY_READ'  WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440024'::uuid, r.id, p8.id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p8 ON p8.code='INVENTORY_WRITE' WHERE r.name='SUPER_ADMIN' AND r.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')
) s(id, role_id, permission_id, created_at, updated_at, version)
WHERE NOT EXISTS (
  SELECT 1 FROM public.role_permissions rp
  WHERE rp.role_id = s.role_id AND rp.permission_id = s.permission_id
);

-- =============================================================================
-- MASTER DATA - PRODUCT CATEGORIES & BRANDS
-- =============================================================================
INSERT INTO public.product_categories
  (id, tenant_id, name, description, code, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440025'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'Medical Supplies','General medical supplies and equipment','MED_SUPPLIES','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440026'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'Pharmaceuticals','Medications and drugs','PHARMA','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440027'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'Surgical Instruments','Surgical tools and instruments','SURGICAL','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440028'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'Laboratory Equipment','Lab testing and diagnostic equipment','LAB_EQUIP','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440029'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'Personal Protective Equipment','PPE for healthcare workers','PPE','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    status      = EXCLUDED.status,
    updated_at  = NOW();

INSERT INTO public.product_brands
  (id, tenant_id, name, description, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440030'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'MediCorp','Leading medical equipment manufacturer','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440031'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'PharmaTech','Pharmaceutical solutions provider','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440032'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'SurgicalPro','Professional surgical instruments','ACTIVE',NOW(),NOW(),1 UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440033'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'LabEquip','Laboratory equipment specialists','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, name) DO UPDATE
SET description = EXCLUDED.description,
    status      = EXCLUDED.status,
    updated_at  = NOW();

-- =============================================================================
-- PRODUCTS
-- =============================================================================
INSERT INTO public.products
  (id, tenant_id, sku, name, description, category_id, brand_id, uom, barcode,
   cost_method, reorder_point, min_stock, max_stock, lead_time_days, tax_rate,
   status, is_lot_tracked, is_serial_tracked, expiry_tracking, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440034'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'MS001','Surgical Masks','Disposable surgical face masks',
         (SELECT id FROM public.product_categories pc WHERE pc.code='MED_SUPPLIES' AND pc.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='MediCorp'       AND pb.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'BOX','1234567890123','FIFO',100,50,1000,7,0.08,'ACTIVE',FALSE,FALSE,FALSE,NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440035'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'MS002','Nitrile Gloves','Disposable nitrile examination gloves',
         (SELECT id FROM public.product_categories pc WHERE pc.code='MED_SUPPLIES' AND pc.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='MediCorp'       AND pb.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'BOX','1234567890124','FIFO',200,100,2000,7,0.08,'ACTIVE',FALSE,FALSE,FALSE,NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440036'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'PH001','Paracetamol 500mg','Pain relief medication',
         (SELECT id FROM public.product_categories pc WHERE pc.code='PHARMA' AND pc.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='PharmaTech' AND pb.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'TABLET','1234567890125','FIFO',500,200,5000,14,0.08,'ACTIVE',TRUE,FALSE,TRUE,NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440037'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'SI001','Scalpel Handle #3','Surgical scalpel handle',
         (SELECT id FROM public.product_categories pc WHERE pc.code='SURGICAL' AND pc.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='SurgicalPro' AND pb.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'PCS','1234567890126','STANDARD',50,20,200,21,0.08,'ACTIVE',FALSE,TRUE,FALSE,NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440038'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'LE001','Digital Thermometer','Digital medical thermometer',
         (SELECT id FROM public.product_categories pc WHERE pc.code='LAB_EQUIP' AND pc.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='LabEquip'  AND pb.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'PCS','1234567890127','STANDARD',25,10,100,14,0.08,'ACTIVE',FALSE,TRUE,FALSE,NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, sku) DO UPDATE
SET name          = EXCLUDED.name,
    description   = EXCLUDED.description,
    category_id   = EXCLUDED.category_id,
    brand_id      = EXCLUDED.brand_id,
    uom           = EXCLUDED.uom,
    barcode       = EXCLUDED.barcode,
    cost_method   = EXCLUDED.cost_method,
    reorder_point = EXCLUDED.reorder_point,
    min_stock     = EXCLUDED.min_stock,
    max_stock     = EXCLUDED.max_stock,
    lead_time_days= EXCLUDED.lead_time_days,
    tax_rate      = EXCLUDED.tax_rate,
    status        = EXCLUDED.status,
    updated_at    = NOW();

-- =============================================================================
-- WAREHOUSES & LOCATIONS
-- =============================================================================
INSERT INTO public.warehouses
  (id, tenant_id, code, name, description, address, timezone, contact_info, settings, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440039'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'WH001','Main Hospital Warehouse','Primary warehouse for hospital supplies',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}'::jsonb,
         'UTC',
         '{"email":"warehouse@hms.com","phone":"+1-555-0124"}'::jsonb,
         '{"type":"HOSPITAL","operating_hours":{"monday":{"open":"08:00","close":"18:00"},"tuesday":{"open":"08:00","close":"18:00"},"wednesday":{"open":"08:00","close":"18:00"},"thursday":{"open":"08:00","close":"18:00"},"friday":{"open":"08:00","close":"18:00"}}}'::jsonb,
         'ACTIVE',
         NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440040'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'WH002','Pharmacy Storage','Dedicated storage for pharmaceutical products',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}'::jsonb,
         'UTC',
         '{"email":"pharmacy@hms.com","phone":"+1-555-0125"}'::jsonb,
         '{"type":"PHARMACY","operating_hours":{"monday":{"open":"07:00","close":"19:00"},"tuesday":{"open":"07:00","close":"19:00"},"wednesday":{"open":"07:00","close":"19:00"},"thursday":{"open":"07:00","close":"19:00"},"friday":{"open":"07:00","close":"19:00"},"saturday":{"open":"08:00","close":"16:00"}}}'::jsonb,
         'ACTIVE',
         NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    address     = EXCLUDED.address,
    timezone    = EXCLUDED.timezone,
    contact_info= EXCLUDED.contact_info,
    settings    = EXCLUDED.settings,
    status      = EXCLUDED.status,
    updated_at  = NOW();

INSERT INTO public.warehouse_locations
  (id, warehouse_id, code, name, description, location_type, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440041'::uuid, (SELECT id FROM public.warehouses w WHERE w.code='WH001' AND w.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'A01','Aisle A - Section 1','General medical supplies storage','AISLE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440042'::uuid, (SELECT id FROM public.warehouses w WHERE w.code='WH001' AND w.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'A02','Aisle A - Section 2','Surgical instruments storage','AISLE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440043'::uuid, (SELECT id FROM public.warehouses w WHERE w.code='WH001' AND w.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'B01','Aisle B - Section 1','Laboratory equipment storage','BIN','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440044'::uuid, (SELECT id FROM public.warehouses w WHERE w.code='WH002' AND w.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'P01','Pharmacy Section 1','Controlled substance storage','ZONE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440045'::uuid, (SELECT id FROM public.warehouses w WHERE w.code='WH002' AND w.tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
         'P02','Pharmacy Section 2','General medication storage','ZONE','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (warehouse_id, code) DO UPDATE
SET name          = EXCLUDED.name,
    description   = EXCLUDED.description,
    location_type = EXCLUDED.location_type,
    status        = EXCLUDED.status,
    updated_at    = NOW();

-- =============================================================================
-- SUPPLIERS & CUSTOMERS
-- =============================================================================
INSERT INTO public.suppliers
  (id, tenant_id, code, name, description, contact_person, email, phone, address, tax_id, payment_terms, currency, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440046'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'SUP001','MediCorp Supplies','Medical equipment and supplies supplier',
         NULL,'sales@medicorp.com','+1-555-9876',
         '{"street":"456 Supplier Ave","city":"Supply City","state":"SC","zip":"54321","country":"USA"}'::jsonb,
         NULL,'Net 30','USD','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440047'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'SUP002','PharmaTech Solutions','Pharmaceutical products supplier',
         NULL,'orders@pharmatech.com','+1-555-8765',
         '{"street":"789 Pharma St","city":"Pharma City","state":"PC","zip":"67890","country":"USA"}'::jsonb,
         NULL,'Net 45','USD','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name           = EXCLUDED.name,
    description    = EXCLUDED.description,
    contact_person = EXCLUDED.contact_person,
    email          = EXCLUDED.email,
    phone          = EXCLUDED.phone,
    address        = EXCLUDED.address,
    tax_id         = EXCLUDED.tax_id,
    payment_terms  = EXCLUDED.payment_terms,
    currency       = EXCLUDED.currency,
    status         = EXCLUDED.status,
    updated_at     = NOW();

INSERT INTO public.customers
  (id, tenant_id, code, name, description, contact_person, email, phone, address, tax_id, payment_terms, currency, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440048'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'CUST001','General Hospital','Main hospital customer',
         NULL,'purchasing@hms.com','+1-555-0126',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}'::jsonb,
         NULL,'Net 30','USD','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440049'::uuid, (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),'CUST002','Emergency Department','Hospital emergency department',
         NULL,'ed@hms.com','+1-555-0127',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}'::jsonb,
         NULL,'Net 30','USD','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name           = EXCLUDED.name,
    description    = EXCLUDED.description,
    contact_person = EXCLUDED.contact_person,
    email          = EXCLUDED.email,
    phone          = EXCLUDED.phone,
    address        = EXCLUDED.address,
    tax_id         = EXCLUDED.tax_id,
    payment_terms  = EXCLUDED.payment_terms,
    currency       = EXCLUDED.currency,
    status         = EXCLUDED.status,
    updated_at     = NOW();

-- =============================================================================
-- INVENTORY - STOCK ITEMS
-- NOTE: If your real table uses different column names (e.g., qty_available),
-- adjust column list below to match your schema.
-- =============================================================================
INSERT INTO public.stock_items
  (id, tenant_id, product_id, warehouse_id, location_id,
   qty_on_hand, qty_reserved, unit_cost, last_movement_at, status)
VALUES
('550e8400-e29b-41d4-a716-446655440050'::uuid,
 (SELECT tenant_id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouse_locations WHERE code='A01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN'))),
 500, 50, 2.50, NOW(), 'ACTIVE'),
('550e8400-e29b-41d4-a716-446655440051'::uuid,
 (SELECT tenant_id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouse_locations WHERE code='A01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN'))),
 1000, 200, 15.00, NOW(), 'ACTIVE'),
('550e8400-e29b-41d4-a716-446655440052'::uuid,
 (SELECT tenant_id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouses WHERE code='WH002' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouse_locations WHERE code='P02' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH002' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN'))),
 2000, 200, 0.25, NOW(), 'ACTIVE'),
('550e8400-e29b-41d4-a716-446655440053'::uuid,
 (SELECT tenant_id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouse_locations WHERE code='A02' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN'))),
 100, 20, 45.00, NOW(), 'ACTIVE'),
('550e8400-e29b-41d4-a716-446655440054'::uuid,
 (SELECT tenant_id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')),
 (SELECT id FROM public.warehouse_locations WHERE code='B01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN'))),
 50, 5, 120.00, NOW(), 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

-- =============================================================================
-- BARCODES
-- =============================================================================
-- Ensure table exists for barcode seeds
CREATE TABLE IF NOT EXISTS public.barcodes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    value VARCHAR(100) NOT NULL UNIQUE,
    type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    generated_date TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    format VARCHAR(20) NOT NULL DEFAULT 'PNG',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    version INTEGER NOT NULL DEFAULT 1
);

INSERT INTO public.barcodes
  (id, value, type, entity_type, entity_id, generated_date, status, format, created_at, updated_at, version)
VALUES
('550e8400-e29b-41d4-a716-446655440055'::uuid,'1234567890123','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440056'::uuid,'1234567890124','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440057'::uuid,'1234567890125','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440058'::uuid,'1234567890126','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440059'::uuid,'1234567890127','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT id FROM public.tenants WHERE code='HMS_MAIN')), NOW(),'ACTIVE','PNG',NOW(),NOW(),1)
ON CONFLICT (value) DO NOTHING;

-- =============================================================================
-- AUDIT LOGS
-- =============================================================================
INSERT INTO public.audit_logs
  (id, tenant_id, user_id, action, entity_type, entity_id, old_values, new_values,
   ip_address, user_agent, timestamp, metadata)
SELECT
  '550e8400-e29b-41d4-a716-446655440060'::uuid,
  (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),
  (SELECT id FROM public.users WHERE email='admin@hms.com'),
  'CREATE','TENANT', (SELECT id FROM public.tenants WHERE code='HMS_MAIN'), NULL,
  '{"code":"HMS_MAIN","name":"Hospital Management System"}','127.0.0.1','System/1.0',NOW(),NULL
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.audit_logs
  (id, tenant_id, user_id, action, entity_type, entity_id, old_values, new_values,
   ip_address, user_agent, timestamp, metadata)
SELECT
  '550e8400-e29b-41d4-a716-446655440061'::uuid,
  (SELECT id FROM public.tenants WHERE code='HMS_MAIN'),
  (SELECT id FROM public.users WHERE email='admin@hms.com'),
  'CREATE','USER', (SELECT id FROM public.users WHERE email='admin@hms.com'), NULL,
  '{"email":"admin@hms.com","first_name":"System","last_name":"Administrator"}','127.0.0.1','System/1.0',NOW(),NULL
ON CONFLICT (id) DO NOTHING;

-- =============================================================================
-- End
-- =============================================================================
