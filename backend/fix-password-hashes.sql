-- Fix password hashes to remove {bcrypt} prefixes
-- This script removes the {bcrypt} prefix from password hashes in the database

-- Update admin user with tenant_id 550e8400-e29b-41d4-a716-446655440001
UPDATE users 
SET password_hash = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa'
WHERE email = 'admin@hms.com' 
  AND tenant_id = '550e8400-e29b-41d4-a716-446655440001';

-- Update admin user with tenant_id 550e8400-e29b-41d4-a716-446655440010 (the one from the screenshot)
UPDATE users 
SET password_hash = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa'
WHERE username = 'admin' 
  AND tenant_id = '550e8400-e29b-41d4-a716-446655440010';

-- Update any other users that might have {bcrypt} prefixes
UPDATE users 
SET password_hash = REPLACE(password_hash, '{bcrypt}', '')
WHERE password_hash LIKE '{bcrypt}%';

-- Verify the updates
SELECT id, tenant_id, username, email, password_hash, first_name 
FROM users 
WHERE username = 'admin' OR email = 'admin@hms.com'
ORDER BY tenant_id;
