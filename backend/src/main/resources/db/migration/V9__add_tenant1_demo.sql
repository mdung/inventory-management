-- =============================================================================
-- V9__add_tenant1_demo.sql - Add tenant1 demo data for frontend testing
-- =============================================================================

-- Add tenant1
INSERT INTO public.tenants
  (id, code, name, description, status, timezone, locale, currency,
   address, contact_info, settings, created_at, updated_at, version)
VALUES (
  '550e8400-e29b-41d4-a716-446655440010'::uuid,
  'tenant1',
  'Demo Tenant 1',
  'Demo tenant for frontend testing',
  'ACTIVE','UTC','en','USD',
  '{"street":"123 Demo St","city":"Demo City","state":"DC","zip":"12345","country":"USA"}',
  '{"email":"admin@tenant1.com","phone":"+1-555-0001","website":"https://tenant1.demo.com"}',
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

-- Add admin user for tenant1
INSERT INTO public.users
  (id, tenant_id, username, email, password_hash, first_name, last_name, display_name,
   phone, locale, timezone, status, email_verified, created_at, updated_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440011'::uuid,
  (SELECT id FROM public.tenants WHERE code='tenant1') AS tenant_id,
  'admin',
  'admin@tenant1.com',
  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', -- admin123 (bcrypt)
  'Admin','User','Admin User',
  '+1-555-0001','en','UTC','ACTIVE', TRUE, NOW(), NOW(), 1
ON CONFLICT (id) DO UPDATE
SET username = EXCLUDED.username,
    email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    first_name    = EXCLUDED.first_name,
    last_name     = EXCLUDED.last_name,
    display_name  = EXCLUDED.display_name,
    phone         = EXCLUDED.phone,
    status        = EXCLUDED.status,
    updated_at    = NOW();

-- Add SUPER_ADMIN role for tenant1
INSERT INTO public.roles
  (id, tenant_id, name, description, is_system, status, created_at, updated_at, version)
SELECT
  '550e8400-e29b-41d4-a716-446655440012'::uuid,
  (SELECT id FROM public.tenants WHERE code='tenant1') AS tenant_id,
  'SUPER_ADMIN',
  'Full system access',
  TRUE,
  'ACTIVE',
  NOW(), NOW(), 1
ON CONFLICT (id) DO UPDATE
SET description = EXCLUDED.description,
    is_system   = EXCLUDED.is_system,
    status      = EXCLUDED.status,
    updated_at  = NOW();

-- Assign SUPER_ADMIN role to admin user
INSERT INTO public.user_roles
  (user_id, role_id, created_at, updated_at)
SELECT
  u.id,
  r.id,
  NOW(), NOW()
FROM public.users u
JOIN public.roles r ON r.tenant_id = u.tenant_id
WHERE u.email = 'admin' AND u.tenant_id = (SELECT id FROM public.tenants WHERE code='tenant1')
  AND r.name = 'SUPER_ADMIN'
ON CONFLICT (user_id, role_id) DO NOTHING;
