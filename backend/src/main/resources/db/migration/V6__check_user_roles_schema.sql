-- =============================================================================
-- V6__check_user_roles_schema.sql - Sanity check for user_roles table structure
-- =============================================================================
-- Run this to verify the actual columns and constraints on user_roles table

-- Show table definition
SELECT column_name, data_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema='public' AND table_name='user_roles'
ORDER BY ordinal_position;

-- List constraints (to see if (user_id, role_id) is unique)
SELECT conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid = 'public.user_roles'::regclass;
