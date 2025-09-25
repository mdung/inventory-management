-- =============================================================================
-- V19__fix_tenant1_username.sql - Fix tenant1 admin user username field
-- =============================================================================

-- Update the tenant1 admin user to have the correct username
UPDATE users 
SET username = 'admin'
WHERE email = 'admin' 
  AND tenant_id = (SELECT id FROM tenants WHERE code = 'tenant1')
  AND (username IS NULL OR username = email);
