-- Fix po_status enum to match Java PurchaseOrderStatus enum values
-- The database enum has SENT, ACKNOWLEDGED, CLOSED but Java enum has ORDERED

-- First, create a temporary column to store the current status values as text
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS status_temp text;

-- Copy current status values to the temporary column
UPDATE public.purchase_orders 
SET status_temp = status::text;

-- Drop the old enum type and recreate it with the correct values
DROP TYPE IF EXISTS public.po_status CASCADE;

-- Create the new enum type with values that match the Java enum
CREATE TYPE public.po_status AS ENUM (
    'DRAFT',
    'APPROVED', 
    'ORDERED',
    'PARTIALLY_RECEIVED',
    'FULLY_RECEIVED',
    'CANCELLED'
);

-- Add the status column back to purchase_orders table (it was dropped by CASCADE)
ALTER TABLE public.purchase_orders 
ADD COLUMN status public.po_status NOT NULL DEFAULT 'DRAFT';

-- Update the status column with mapped values from the temporary column
UPDATE public.purchase_orders 
SET status = CASE 
    WHEN status_temp = 'SENT' THEN 'ORDERED'::public.po_status
    WHEN status_temp = 'ACKNOWLEDGED' THEN 'ORDERED'::public.po_status
    WHEN status_temp = 'CLOSED' THEN 'FULLY_RECEIVED'::public.po_status
    WHEN status_temp = 'DRAFT' THEN 'DRAFT'::public.po_status
    WHEN status_temp = 'APPROVED' THEN 'APPROVED'::public.po_status
    WHEN status_temp = 'ORDERED' THEN 'ORDERED'::public.po_status
    WHEN status_temp = 'PARTIALLY_RECEIVED' THEN 'PARTIALLY_RECEIVED'::public.po_status
    WHEN status_temp = 'FULLY_RECEIVED' THEN 'FULLY_RECEIVED'::public.po_status
    WHEN status_temp = 'CANCELLED' THEN 'CANCELLED'::public.po_status
    ELSE 'DRAFT'::public.po_status
END
WHERE status_temp IS NOT NULL;

-- Drop the temporary column
ALTER TABLE public.purchase_orders 
DROP COLUMN IF EXISTS status_temp;

-- Add missing columns to purchase_orders table
-- These columns are referenced in the PurchaseOrder entity but missing from the database schema

-- Add approved_at column for tracking when the purchase order was approved
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS approved_at timestamptz;

-- Add approved_by column for tracking who approved the purchase order
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS approved_by varchar(255);

-- Add is_active column for soft delete functionality
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS is_active boolean NOT NULL DEFAULT true;

-- Add total_quantity column for storing the total quantity of all items in the purchase order
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS total_quantity decimal(15,3) DEFAULT 0;

-- Add delivery_warehouse_id column for specifying which warehouse the order should be delivered to
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS delivery_warehouse_id uuid REFERENCES public.warehouses(id);

-- Add deleted_at column for soft delete functionality (if not already present)
ALTER TABLE public.purchase_orders 
ADD COLUMN IF NOT EXISTS deleted_at timestamptz;

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_purchase_orders_approved_at 
ON public.purchase_orders(approved_at);

CREATE INDEX IF NOT EXISTS idx_purchase_orders_is_active 
ON public.purchase_orders(is_active);

CREATE INDEX IF NOT EXISTS idx_purchase_orders_delivery_warehouse_id 
ON public.purchase_orders(delivery_warehouse_id);

CREATE INDEX IF NOT EXISTS idx_purchase_orders_deleted_at 
ON public.purchase_orders(deleted_at);
