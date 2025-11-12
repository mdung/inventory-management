-- Fix sales_orders.status column type from enum to VARCHAR
ALTER TABLE public.sales_orders 
ALTER COLUMN status TYPE VARCHAR(50)
USING status::text;











