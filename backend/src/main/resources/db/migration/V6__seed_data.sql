-- =============================================================================
-- V6__seed_data.sql - Seed initial data for Inventory Management System (idempotent)
-- =============================================================================

-- =============================================================================
-- TENANT
-- =============================================================================
INSERT INTO public.tenants
  (id, code, name, description, status, timezone, locale, currency,
   address, contact_info, settings, created_at, updated_at, version)
VALUES (
  '550e8400-e29b-41d4-a716-446655440001',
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

-- Helper: resolve HMS tenant id everywhere below
-- (works whether we inserted above or it already existed)
WITH tid AS (
  SELECT id AS tenant_id FROM public.tenants WHERE code = 'HMS_MAIN'
)

-- =============================================================================
-- USER MANAGEMENT & RBAC
-- =============================================================================
INSERT INTO public.users
  (id, tenant_id, email, password_hash, first_name, last_name, display_name,
   phone, locale, timezone, status, email_verified, created_at, updated_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440002',
  t.tenant_id,
  'admin@hms.com',
  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', -- admin123 (bcrypt)
  'System','Administrator','System Admin',
  '+1-555-0123','en','UTC','ACTIVE', TRUE, NOW(), NOW(), 1
FROM tid t
ON CONFLICT (email) DO UPDATE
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
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440003', t.tenant_id,'SUPER_ADMIN','Full system access', TRUE,  'ACTIVE', NOW(), NOW(), 1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440004', t.tenant_id,'INVENTORY_MANAGER','Inventory management access', FALSE,'ACTIVE', NOW(), NOW(), 1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440005', t.tenant_id,'PURCHASING_MANAGER','Purchasing management access', FALSE,'ACTIVE', NOW(), NOW(), 1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440006', t.tenant_id,'SALES_MANAGER','Sales management access', FALSE,'ACTIVE', NOW(), NOW(), 1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440007', t.tenant_id,'WAREHOUSE_OPERATOR','Warehouse operations access', FALSE,'ACTIVE', NOW(), NOW(), 1 FROM tid t
) s
ON CONFLICT (tenant_id, name) DO UPDATE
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

-- Link admin user to SUPER_ADMIN role
INSERT INTO public.user_roles (id, user_id, role_id, tenant_id, created_at, updated_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440016',
  u.id, r.id, r.tenant_id, NOW(), NOW(), 1
FROM public.users u
JOIN public.roles r ON r.name = 'SUPER_ADMIN'
JOIN tid t ON r.tenant_id = t.tenant_id
WHERE u.email = 'admin@hms.com'
ON CONFLICT (user_id, role_id) DO NOTHING;

-- Role → Permission grants
INSERT INTO public.role_permissions (id, role_id, permission_id, tenant_id, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440017', r.id, p1.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p1 ON p1.code='TENANT_READ'     WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440018', r.id, p2.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p2 ON p2.code='TENANT_WRITE'    WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440019', r.id, p3.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p3 ON p3.code='USER_READ'       WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440020', r.id, p4.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p4 ON p4.code='USER_WRITE'      WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440021', r.id, p5.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p5 ON p5.code='PRODUCT_READ'    WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440022', r.id, p6.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p6 ON p6.code='PRODUCT_WRITE'   WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440023', r.id, p7.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p7 ON p7.code='INVENTORY_READ'  WHERE r.name='SUPER_ADMIN'
  UNION ALL SELECT '550e8400-e29b-41d4-a716-446655440024', r.id, p8.id, r.tenant_id, NOW(), NOW(), 1 FROM public.roles r JOIN public.permissions p8 ON p8.code='INVENTORY_WRITE' WHERE r.name='SUPER_ADMIN'
) s
ON CONFLICT (role_id, permission_id) DO NOTHING;

-- =============================================================================
-- MASTER DATA - PRODUCT CATEGORIES & BRANDS
-- =============================================================================
INSERT INTO public.product_categories
  (id, tenant_id, name, description, code, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440025', t.tenant_id,'Medical Supplies','General medical supplies and equipment','MED_SUPPLIES','ACTIVE',NOW(),NOW(),1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440026', t.tenant_id,'Pharmaceuticals','Medications and drugs','PHARMA','ACTIVE',NOW(),NOW(),1            FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440027', t.tenant_id,'Surgical Instruments','Surgical tools and instruments','SURGICAL','ACTIVE',NOW(),NOW(),1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440028', t.tenant_id,'Laboratory Equipment','Lab testing and diagnostic equipment','LAB_EQUIP','ACTIVE',NOW(),NOW(),1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440029', t.tenant_id,'Personal Protective Equipment','PPE for healthcare workers','PPE','ACTIVE',NOW(),NOW(),1 FROM tid t
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    status      = EXCLUDED.status,
    updated_at  = NOW();

INSERT INTO public.product_brands
  (id, tenant_id, name, description, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440030', t.tenant_id,'MediCorp','Leading medical equipment manufacturer','ACTIVE',NOW(),NOW(),1 FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440031', t.tenant_id,'PharmaTech','Pharmaceutical solutions provider','ACTIVE',NOW(),NOW(),1     FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440032', t.tenant_id,'SurgicalPro','Professional surgical instruments','ACTIVE',NOW(),NOW(),1     FROM tid t UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440033', t.tenant_id,'LabEquip','Laboratory equipment specialists','ACTIVE',NOW(),NOW(),1         FROM tid t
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
  SELECT '550e8400-e29b-41d4-a716-446655440034', t.tenant_id,'MS001','Surgical Masks','Disposable surgical face masks',
         (SELECT id FROM public.product_categories pc WHERE pc.code='MED_SUPPLIES' AND pc.tenant_id=t.tenant_id),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='MediCorp'       AND pb.tenant_id=t.tenant_id),
         'BOX','1234567890123','FIFO',100,50,1000,7,0.08,'ACTIVE',FALSE,FALSE,FALSE,NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440035', t.tenant_id,'MS002','Nitrile Gloves','Disposable nitrile examination gloves',
         (SELECT id FROM public.product_categories pc WHERE pc.code='MED_SUPPLIES' AND pc.tenant_id=t.tenant_id),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='MediCorp'       AND pb.tenant_id=t.tenant_id),
         'BOX','1234567890124','FIFO',200,100,2000,7,0.08,'ACTIVE',FALSE,FALSE,FALSE,NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440036', t.tenant_id,'PH001','Paracetamol 500mg','Pain relief medication',
         (SELECT id FROM public.product_categories pc WHERE pc.code='PHARMA' AND pc.tenant_id=t.tenant_id),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='PharmaTech' AND pb.tenant_id=t.tenant_id),
         'TABLET','1234567890125','FIFO',500,200,5000,14,0.08,'ACTIVE',TRUE,FALSE,TRUE,NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440037', t.tenant_id,'SI001','Scalpel Handle #3','Surgical scalpel handle',
         (SELECT id FROM public.product_categories pc WHERE pc.code='SURGICAL' AND pc.tenant_id=t.tenant_id),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='SurgicalPro' AND pb.tenant_id=t.tenant_id),
         'PCS','1234567890126','STANDARD',50,20,200,21,0.08,'ACTIVE',FALSE,TRUE,FALSE,NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440038', t.tenant_id,'LE001','Digital Thermometer','Digital medical thermometer',
         (SELECT id FROM public.product_categories pc WHERE pc.code='LAB_EQUIP' AND pc.tenant_id=t.tenant_id),
         (SELECT id FROM public.product_brands     pb WHERE pb.name='LabEquip'  AND pb.tenant_id=t.tenant_id),
         'PCS','1234567890127','STANDARD',25,10,100,14,0.08,'ACTIVE',FALSE,TRUE,FALSE,NOW(),NOW(),1 FROM tid t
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
  (id, tenant_id, code, name, description, type, status, address, contact_info, operating_hours, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440039', t.tenant_id,'WH001','Main Hospital Warehouse','Primary warehouse for hospital supplies','HOSPITAL','ACTIVE',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}',
         '{"email":"warehouse@hms.com","phone":"+1-555-0124"}',
         '{"monday":{"open":"08:00","close":"18:00"},"tuesday":{"open":"08:00","close":"18:00"},"wednesday":{"open":"08:00","close":"18:00"},"thursday":{"open":"08:00","close":"18:00"},"friday":{"open":"08:00","close":"18:00"}}',
         NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440040', t.tenant_id,'WH002','Pharmacy Storage','Dedicated storage for pharmaceutical products','PHARMACY','ACTIVE',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}',
         '{"email":"pharmacy@hms.com","phone":"+1-555-0125"}',
         '{"monday":{"open":"07:00","close":"19:00"},"tuesday":{"open":"07:00","close":"19:00"},"wednesday":{"open":"07:00","close":"19:00"},"thursday":{"open":"07:00","close":"19:00"},"friday":{"open":"07:00","close":"19:00"},"saturday":{"open":"08:00","close":"16:00"}}',
         NOW(),NOW(),1 FROM tid t
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    type        = EXCLUDED.type,
    status      = EXCLUDED.status,
    address     = EXCLUDED.address,
    contact_info= EXCLUDED.contact_info,
    operating_hours = EXCLUDED.operating_hours,
    updated_at  = NOW();

INSERT INTO public.warehouse_locations
  (id, warehouse_id, code, name, description, type, status, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440041', (SELECT id FROM public.warehouses w JOIN tid t ON w.tenant_id=t.tenant_id WHERE w.code='WH001'),
         'A01','Aisle A - Section 1','General medical supplies storage','STORAGE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440042', (SELECT id FROM public.warehouses w JOIN tid t ON w.tenant_id=t.tenant_id WHERE w.code='WH001'),
         'A02','Aisle A - Section 2','Surgical instruments storage','STORAGE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440043', (SELECT id FROM public.warehouses w JOIN tid t ON w.tenant_id=t.tenant_id WHERE w.code='WH001'),
         'B01','Aisle B - Section 1','Laboratory equipment storage','STORAGE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440044', (SELECT id FROM public.warehouses w JOIN tid t ON w.tenant_id=t.tenant_id WHERE w.code='WH002'),
         'P01','Pharmacy Section 1','Controlled substance storage','STORAGE','ACTIVE',NOW(),NOW(),1
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440045', (SELECT id FROM public.warehouses w JOIN tid t ON w.tenant_id=t.tenant_id WHERE w.code='WH002'),
         'P02','Pharmacy Section 2','General medication storage','STORAGE','ACTIVE',NOW(),NOW(),1
) s
ON CONFLICT (warehouse_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    type        = EXCLUDED.type,
    status      = EXCLUDED.status,
    updated_at  = NOW();

-- =============================================================================
-- SUPPLIERS & CUSTOMERS
-- =============================================================================
INSERT INTO public.suppliers
  (id, tenant_id, code, name, description, status, address, contact_info, payment_terms, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440046', t.tenant_id,'SUP001','MediCorp Supplies','Medical equipment and supplies supplier','ACTIVE',
         '{"street":"456 Supplier Ave","city":"Supply City","state":"SC","zip":"54321","country":"USA"}',
         '{"email":"sales@medicorp.com","phone":"+1-555-9876","website":"https://medicorp.com"}','Net 30',NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440047', t.tenant_id,'SUP002','PharmaTech Solutions','Pharmaceutical products supplier','ACTIVE',
         '{"street":"789 Pharma St","city":"Pharma City","state":"PC","zip":"67890","country":"USA"}',
         '{"email":"orders@pharmatech.com","phone":"+1-555-8765","website":"https://pharmatech.com"}','Net 45',NOW(),NOW(),1 FROM tid t
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    status      = EXCLUDED.status,
    address     = EXCLUDED.address,
    contact_info= EXCLUDED.contact_info,
    payment_terms=EXCLUDED.payment_terms,
    updated_at  = NOW();

INSERT INTO public.customers
  (id, tenant_id, code, name, description, status, address, contact_info, payment_terms, created_at, updated_at, version)
SELECT * FROM (
  SELECT '550e8400-e29b-41d4-a716-446655440048', t.tenant_id,'CUST001','General Hospital','Main hospital customer','ACTIVE',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}',
         '{"email":"purchasing@hms.com","phone":"+1-555-0126"}','Net 30',NOW(),NOW(),1 FROM tid t
  UNION ALL
  SELECT '550e8400-e29b-41d4-a716-446655440049', t.tenant_id,'CUST002','Emergency Department','Hospital emergency department','ACTIVE',
         '{"street":"123 Medical Center Dr","city":"Healthcare City","state":"HC","zip":"12345","country":"USA"}',
         '{"email":"ed@hms.com","phone":"+1-555-0127"}','Net 30',NOW(),NOW(),1 FROM tid t
) s
ON CONFLICT (tenant_id, code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    status      = EXCLUDED.status,
    address     = EXCLUDED.address,
    contact_info= EXCLUDED.contact_info,
    payment_terms=EXCLUDED.payment_terms,
    updated_at  = NOW();

-- =============================================================================
-- INVENTORY - STOCK ITEMS
-- =============================================================================
INSERT INTO public.stock_items
  (id, tenant_id, product_id, warehouse_id, location_id,
   quantity, available_quantity, reserved_quantity, unit_cost, average_cost,
   last_movement_date, created_at, updated_at, version)
VALUES
('550e8400-e29b-41d4-a716-446655440050',
 (SELECT tenant_id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouse_locations WHERE code='A01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid))),
 500, 450, 50, 2.50, 2.50, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440051',
 (SELECT tenant_id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouse_locations WHERE code='A01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid))),
 1000, 800, 200, 15.00, 15.00, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440052',
 (SELECT tenant_id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouses WHERE code='WH002' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouse_locations WHERE code='P02' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH002' AND tenant_id=(SELECT tenant_id FROM tid))),
 2000, 1800, 200, 0.25, 0.25, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440053',
 (SELECT tenant_id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouse_locations WHERE code='A02' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid))),
 100, 80, 20, 45.00, 45.00, NOW(), NOW(), NOW(), 1),
('550e8400-e29b-41d4-a716-446655440054',
 (SELECT tenant_id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid)),
 (SELECT id FROM public.warehouse_locations WHERE code='B01' AND warehouse_id=(SELECT id FROM public.warehouses WHERE code='WH001' AND tenant_id=(SELECT tenant_id FROM tid))),
 50, 45, 5, 120.00, 120.00, NOW(), NOW(), NOW(), 1)
ON CONFLICT (id) DO NOTHING;

-- =============================================================================
-- BARCODES
-- =============================================================================
INSERT INTO public.barcodes
  (id, value, type, entity_type, entity_id, generated_date, status, format, created_at, updated_at, version)
VALUES
('550e8400-e29b-41d4-a716-446655440055','1234567890123','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='MS001' AND tenant_id=(SELECT tenant_id FROM tid)), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440056','1234567890124','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='MS002' AND tenant_id=(SELECT tenant_id FROM tid)), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440057','1234567890125','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='PH001' AND tenant_id=(SELECT tenant_id FROM tid)), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440058','1234567890126','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='SI001' AND tenant_id=(SELECT tenant_id FROM tid)), NOW(),'ACTIVE','PNG',NOW(),NOW(),1),
('550e8400-e29b-41d4-a716-446655440059','1234567890127','CODE128','PRODUCT',(SELECT id FROM public.products WHERE sku='LE001' AND tenant_id=(SELECT tenant_id FROM tid)), NOW(),'ACTIVE','PNG',NOW(),NOW(),1)
ON CONFLICT (value) DO NOTHING;

-- =============================================================================
-- AUDIT LOGS
-- =============================================================================
INSERT INTO public.audit_logs
  (id, tenant_id, user_id, action, entity_type, entity_id, old_values, new_values,
   ip_address, user_agent, created_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440060',
  t.tenant_id,
  (SELECT id FROM public.users WHERE email='admin@hms.com'),
  'CREATE','TENANT', t.tenant_id, NULL,
  '{"code":"HMS_MAIN","name":"Hospital Management System"}','127.0.0.1','System/1.0',NOW(),1
FROM tid t
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.audit_logs
  (id, tenant_id, user_id, action, entity_type, entity_id, old_values, new_values,
   ip_address, user_agent, created_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440061',
  t.tenant_id,
  (SELECT id FROM public.users WHERE email='admin@hms.com'),
  'CREATE','USER', (SELECT id FROM public.users WHERE email='admin@hms.com'), NULL,
  '{"email":"admin@hms.com","first_name":"System","last_name":"Administrator"}','127.0.0.1','System/1.0',NOW(),1
FROM tid t
ON CONFLICT (id) DO NOTHING;

-- =============================================================================
-- End
-- =============================================================================
