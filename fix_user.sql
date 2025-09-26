-- Fix user authentication issue
-- Ensure admin user exists with proper username

-- First, make sure tenant1 exists
INSERT INTO tenants (id, code, name, description, settings, contact_info, created_at, updated_at, version)
VALUES (
  '550e8400-e29b-41d4-a716-446655440010'::uuid,
  'tenant1',
  'Tenant 1',
  'Demo tenant for testing',
  '{}',
  '{"email":"admin@tenant1.com","phone":"+1-555-0001","website":"https://tenant1.demo.com"}',
  NOW(),
  NOW(),
  1
) ON CONFLICT (id) DO NOTHING;

-- Create or update admin user for tenant1
INSERT INTO users (
  id, tenant_id, email, username, password_hash, first_name, last_name, display_name,
  phone, locale, timezone, status, email_verified, created_at, updated_at, version
)
VALUES (
  '550e8400-e29b-41d4-a716-446655440011'::uuid,
  (SELECT id FROM tenants WHERE code = 'tenant1'),
  'admin@tenant1.com',
  'admin',
  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', -- admin123
  'Admin', 'User', 'Admin User',
  '+1-555-0001', 'en', 'UTC', 'ACTIVE', TRUE, NOW(), NOW(), 1
)
ON CONFLICT (id) DO UPDATE SET
  username = EXCLUDED.username,
  password_hash = EXCLUDED.password_hash,
  first_name = EXCLUDED.first_name,
  last_name = EXCLUDED.last_name,
  display_name = EXCLUDED.display_name,
  phone = EXCLUDED.phone,
  status = EXCLUDED.status,
  updated_at = NOW();

