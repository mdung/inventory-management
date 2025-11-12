-- Fix admin user data
-- Update the admin user to have the correct username

-- First, check what users exist
SELECT id, tenant_id, username, email, first_name, last_name, status 
FROM users 
WHERE tenant_id = '550e8400-e29b-41d4-a716-446655440001';

-- Update the admin user to have username 'admin'
UPDATE users 
SET username = 'admin'
WHERE email = 'admin@hms.com' 
  AND tenant_id = '550e8400-e29b-41d4-a716-446655440001';

-- Verify the update
SELECT id, tenant_id, username, email, first_name, last_name, status 
FROM users 
WHERE tenant_id = '550e8400-e29b-41d4-a716-446655440001';




























