-- Add deleted_at column to users table for soft delete functionality
-- This migration adds the missing deleted_at column that the application expects

-- Add deleted_at column to users table
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;

-- Add index for soft delete queries
CREATE INDEX IF NOT EXISTS idx_users_deleted_at ON users(deleted_at);

-- Add comment for documentation
COMMENT ON COLUMN users.deleted_at IS 'Timestamp when the user was soft deleted (NULL means not deleted)';
