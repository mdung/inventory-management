-- Check for Purchase Orders missing delivery_warehouse_id
-- This migration provides a query to identify rows that might cause NPE issues

-- Query to find purchase orders with null delivery_warehouse_id
-- Run this query to identify problematic records:
/*
SELECT 
    id,
    po_number,
    supplier_id,
    status,
    order_date,
    created_at,
    updated_at
FROM public.purchase_orders 
WHERE delivery_warehouse_id IS NULL 
  AND deleted_at IS NULL
ORDER BY created_at DESC;
*/

-- Query to count purchase orders with null delivery_warehouse_id by status
-- This helps understand the scope of the issue:
/*
SELECT 
    status,
    COUNT(*) as count_without_warehouse
FROM public.purchase_orders 
WHERE delivery_warehouse_id IS NULL 
  AND deleted_at IS NULL
GROUP BY status
ORDER BY count_without_warehouse DESC;
*/

-- Query to find purchase orders with delivery_warehouse_id but no corresponding warehouse
-- This identifies orphaned foreign key references:
/*
SELECT 
    po.id,
    po.po_number,
    po.delivery_warehouse_id,
    po.status,
    po.order_date
FROM public.purchase_orders po
LEFT JOIN public.warehouses w ON po.delivery_warehouse_id = w.id
WHERE po.delivery_warehouse_id IS NOT NULL 
  AND w.id IS NULL
  AND po.deleted_at IS NULL
ORDER BY po.created_at DESC;
*/

-- Optional: Add a check constraint to prevent future null delivery_warehouse_id
-- Uncomment the following lines if you want to enforce non-null delivery_warehouse_id:
/*
ALTER TABLE public.purchase_orders 
ADD CONSTRAINT chk_delivery_warehouse_id_not_null 
CHECK (delivery_warehouse_id IS NOT NULL);
*/

-- Optional: Add a foreign key constraint to ensure referential integrity
-- Uncomment the following lines if you want to enforce warehouse existence:
/*
ALTER TABLE public.purchase_orders 
ADD CONSTRAINT fk_purchase_orders_delivery_warehouse 
FOREIGN KEY (delivery_warehouse_id) 
REFERENCES public.warehouses(id) 
ON DELETE SET NULL;
*/
