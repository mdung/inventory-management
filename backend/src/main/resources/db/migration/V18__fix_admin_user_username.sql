-- =============================================================================
-- V17__fix_admin_user_username.sql - Fix admin user username field
-- =============================================================================

-- Update the admin user to have the correct username
UPDATE users 
SET username = 'admin'
WHERE email = 'admin@hms.com' 
  AND tenant_id = (SELECT id FROM tenants WHERE code = 'HMS_MAIN')
  AND (username IS NULL OR username = email);

-- Ensure the username is properly set for the admin user
UPDATE users 
SET username = 'admin'
WHERE id = '550e8400-e29b-41d4-a716-446655440002'::uuid
  AND (username IS NULL OR username = email);
