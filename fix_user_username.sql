-- Fix user username field for tenant1 admin user
-- This SQL updates the admin user to have both username and email fields properly set

UPDATE users 
SET username = 'admin' 
WHERE email = 'admin' 
  AND tenant_id = (SELECT id FROM tenants WHERE code = 'tenant1');

-- Verify the update
SELECT id, tenant_id, username, email, first_name, last_name, status 
FROM users 
WHERE tenant_id = (SELECT id FROM tenants WHERE code = 'tenant1')
  AND username = 'admin';

