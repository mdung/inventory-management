-- Fix admin user password with correct BCrypt hash
-- This hash is generated for password "admin123" using BCryptPasswordEncoder

-- Update the admin user with the correct password hash
UPDATE users 
SET password_hash = '$2a$10$XsauW.OzzAvsAdfKMvLIHebUNgDoktjz8OQz8BqzhVNkjoRHQo1r6'
WHERE username = 'admin' 
  AND tenant_id = '550e8400-e29b-41d4-a716-446655440010';

-- Also update the other admin user if it exists
UPDATE users 
SET password_hash = '$2a$10$XsauW.OzzAvsAdfKMvLIHebUNgDoktjz8OQz8BqzhVNkjoRHQo1r6'
WHERE email = 'admin@hms.com' 
  AND tenant_id = '550e8400-e29b-41d4-a716-446655440001';

-- Verify the updates
SELECT id, tenant_id, username, email, password_hash, first_name 
FROM users 
WHERE username = 'admin' OR email = 'admin@hms.com'
ORDER BY tenant_id;


