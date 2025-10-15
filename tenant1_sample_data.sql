-- =============================================================================
-- Sample Data for Tenant1 (550e8400-e29b-41d4-a716-446655440010)
-- Purchase Order Management Dashboard Data
-- =============================================================================

-- First, let's add some suppliers for tenant1
INSERT INTO public.suppliers
  (id, tenant_id, code, name, description, contact_person, email, phone, address, tax_id, payment_terms, currency, status, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440100'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'SUP001', 'TechCorp Solutions', 'Technology equipment and supplies', 'John Smith', 'john@techcorp.com', '+1-555-1001', '{"street":"100 Tech Ave","city":"Tech City","state":"TC","zip":"10001","country":"USA"}', 'TAX123456', 'Net 30', 'USD', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440101'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'SUP002', 'Office Supplies Co', 'Office and stationery supplies', 'Jane Doe', 'jane@officesupplies.com', '+1-555-1002', '{"street":"200 Office Blvd","city":"Office City","state":"OC","zip":"20002","country":"USA"}', 'TAX789012', 'Net 15', 'USD', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440102'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'SUP003', 'Furniture World', 'Office furniture and equipment', 'Mike Johnson', 'mike@furnitureworld.com', '+1-555-1003', '{"street":"300 Furniture St","city":"Furniture City","state":"FC","zip":"30003","country":"USA"}', 'TAX345678', 'Net 45', 'USD', 'ACTIVE', NOW(), NOW(), 1)
ON CONFLICT (tenant_id, code) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    contact_person = EXCLUDED.contact_person,
    email = EXCLUDED.email,
    phone = EXCLUDED.phone,
    address = EXCLUDED.address,
    tax_id = EXCLUDED.tax_id,
    payment_terms = EXCLUDED.payment_terms,
    currency = EXCLUDED.currency,
    status = EXCLUDED.status,
    updated_at = NOW();

-- Add some product categories for tenant1
INSERT INTO public.product_categories
  (id, tenant_id, code, name, description, parent_id, status, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440200'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'CAT001', 'Office Equipment', 'Office equipment and supplies', NULL, 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440201'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'CAT002', 'Furniture', 'Office furniture and seating', NULL, 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440202'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'CAT003', 'Stationery', 'Office stationery and supplies', NULL, 'ACTIVE', NOW(), NOW(), 1)
ON CONFLICT (tenant_id, code) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    updated_at = NOW();

-- Add some product brands for tenant1
INSERT INTO public.product_brands
  (id, tenant_id, code, name, description, status, is_active, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440250'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'BRAND001', 'TechBrand', 'Technology equipment brand', 'ACTIVE', true, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440251'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'BRAND002', 'FurnitureBrand', 'Furniture and office equipment brand', 'ACTIVE', true, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440252'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'BRAND003', 'PaperBrand', 'Paper and stationery brand', 'ACTIVE', true, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440253'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'BRAND004', 'LightBrand', 'Lighting equipment brand', 'ACTIVE', true, NOW(), NOW(), 1)
ON CONFLICT (tenant_id, code) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    status = EXCLUDED.status,
    is_active = EXCLUDED.is_active,
    updated_at = NOW();

-- Add some products for tenant1
INSERT INTO public.products
  (id, tenant_id, sku, name, description, category_id, brand_id, barcode, uom, weight, dimensions, status, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440300'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PROD001', 'Laptop Computer', 'High-performance business laptop', '550e8400-e29b-41d4-a716-446655440200', '550e8400-e29b-41d4-a716-446655440250', '1234567890123', 'PCS', 2.5, '{"length":35,"width":25,"height":2}', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440301'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PROD002', 'Office Chair', 'Ergonomic office chair', '550e8400-e29b-41d4-a716-446655440201', '550e8400-e29b-41d4-a716-446655440251', '2345678901234', 'PCS', 15.0, '{"length":60,"width":60,"height":120}', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440302'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PROD003', 'A4 Paper', 'White A4 copy paper', '550e8400-e29b-41d4-a716-446655440202', '550e8400-e29b-41d4-a716-446655440252', '3456789012345', 'REAM', 2.3, '{"length":30,"width":21,"height":5}', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440303'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PROD004', 'Desk Lamp', 'LED desk lamp', '550e8400-e29b-41d4-a716-446655440200', '550e8400-e29b-41d4-a716-446655440253', '4567890123456', 'PCS', 1.2, '{"length":30,"width":15,"height":45}', 'ACTIVE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440304'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PROD005', 'Office Desk', 'Standard office desk', '550e8400-e29b-41d4-a716-446655440201', '550e8400-e29b-41d4-a716-446655440251', '5678901234567', 'PCS', 45.0, '{"length":120,"width":60,"height":75}', 'ACTIVE', NOW(), NOW(), 1)
ON CONFLICT (tenant_id, sku) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    category_id = EXCLUDED.category_id,
    brand_id = EXCLUDED.brand_id,
    barcode = EXCLUDED.barcode,
    uom = EXCLUDED.uom,
    weight = EXCLUDED.weight,
    dimensions = EXCLUDED.dimensions,
    status = EXCLUDED.status,
    updated_at = NOW();

-- Add a warehouse for tenant1
INSERT INTO public.warehouses
  (id, tenant_id, code, name, description, address, contact_info, status, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440400'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'WH001', 'Main Warehouse', 'Primary warehouse for tenant1', '{"street":"400 Warehouse Ave","city":"Warehouse City","state":"WC","zip":"40004","country":"USA"}', '{"phone":"+1-555-1004","email":"warehouse@tenant1.com","manager":"Warehouse Manager"}', 'ACTIVE', NOW(), NOW(), 1)
ON CONFLICT (tenant_id, code) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    address = EXCLUDED.address,
    contact_info = EXCLUDED.contact_info,
    status = EXCLUDED.status,
    updated_at = NOW();

-- Add purchase orders with different statuses for tenant1
INSERT INTO public.purchase_orders
  (id, tenant_id, po_number, supplier_id, order_date, expected_delivery_date, currency, subtotal, tax_amount, total_amount, status, notes, created_by, created_at, updated_at, version)
VALUES 
  -- DRAFT status
  ('550e8400-e29b-41d4-a716-446655440500'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-001', '550e8400-e29b-41d4-a716-446655440100', '2024-01-15', '2024-01-25', 'USD', 1500.00, 150.00, 1650.00, 'DRAFT', 'Initial laptop order', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- APPROVED status
  ('550e8400-e29b-41d4-a716-446655440501'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-002', '550e8400-e29b-41d4-a716-446655440101', '2024-01-20', '2024-01-30', 'USD', 500.00, 50.00, 550.00, 'APPROVED', 'Office supplies order', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- ORDERED status (in transit)
  ('550e8400-e29b-41d4-a716-446655440502'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-003', '550e8400-e29b-41d4-a716-446655440102', '2024-01-25', '2024-02-05', 'USD', 2000.00, 200.00, 2200.00, 'ORDERED', 'Furniture order', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PARTIALLY_RECEIVED status
  ('550e8400-e29b-41d4-a716-446655440503'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-004', '550e8400-e29b-41d4-a716-446655440100', '2024-01-10', '2024-01-20', 'USD', 3000.00, 300.00, 3300.00, 'PARTIALLY_RECEIVED', 'Mixed equipment order', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- FULLY_RECEIVED status
  ('550e8400-e29b-41d4-a716-446655440504'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-005', '550e8400-e29b-41d4-a716-446655440101', '2024-01-05', '2024-01-15', 'USD', 800.00, 80.00, 880.00, 'FULLY_RECEIVED', 'Stationery order', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- CANCELLED status
  ('550e8400-e29b-41d4-a716-446655440505'::uuid, '550e8400-e29b-41d4-a716-446655440010', 'PO-2024-006', '550e8400-e29b-41d4-a716-446655440102', '2024-01-12', '2024-01-22', 'USD', 1200.00, 120.00, 1320.00, 'CANCELLED', 'Cancelled due to budget constraints', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1)
ON CONFLICT (tenant_id, po_number) DO UPDATE
SET supplier_id = EXCLUDED.supplier_id,
    order_date = EXCLUDED.order_date,
    expected_delivery_date = EXCLUDED.expected_delivery_date,
    currency = EXCLUDED.currency,
    subtotal = EXCLUDED.subtotal,
    tax_amount = EXCLUDED.tax_amount,
    total_amount = EXCLUDED.total_amount,
    status = EXCLUDED.status,
    notes = EXCLUDED.notes,
    updated_at = NOW();

-- Add purchase order lines for each purchase order
INSERT INTO public.purchase_order_lines
  (id, purchase_order_id, product_id, line_number, description, quantity_ordered, quantity_received, uom, unit_price, tax_rate, discount_rate, line_total, expected_delivery_date, notes, created_by, created_at, updated_at, version)
VALUES 
  -- PO-2024-001 lines (DRAFT)
  ('550e8400-e29b-41d4-a716-446655440600'::uuid, '550e8400-e29b-41d4-a716-446655440500', '550e8400-e29b-41d4-a716-446655440300', 1, 'Laptop Computer', 2, 0, 'PCS', 750.00, 0.10, 0.00, 1650.00, '2024-01-25', 'High-performance laptops', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PO-2024-002 lines (APPROVED)
  ('550e8400-e29b-41d4-a716-446655440601'::uuid, '550e8400-e29b-41d4-a716-446655440501', '550e8400-e29b-41d4-a716-446655440302', 1, 'A4 Paper', 20, 0, 'REAM', 25.00, 0.10, 0.00, 550.00, '2024-01-30', 'White A4 copy paper', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PO-2024-003 lines (ORDERED)
  ('550e8400-e29b-41d4-a716-446655440602'::uuid, '550e8400-e29b-41d4-a716-446655440502', '550e8400-e29b-41d4-a716-446655440301', 1, 'Office Chair', 5, 0, 'PCS', 200.00, 0.10, 0.00, 1100.00, '2024-02-05', 'Ergonomic office chairs', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440603'::uuid, '550e8400-e29b-41d4-a716-446655440502', '550e8400-e29b-41d4-a716-446655440305', 2, 'Office Desk', 2, 0, 'PCS', 500.00, 0.10, 0.00, 1100.00, '2024-02-05', 'Standard office desks', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PO-2024-004 lines (PARTIALLY_RECEIVED)
  ('550e8400-e29b-41d4-a716-446655440604'::uuid, '550e8400-e29b-41d4-a716-446655440503', '550e8400-e29b-41d4-a716-446655440300', 1, 'Laptop Computer', 3, 2, 'PCS', 800.00, 0.10, 0.00, 2640.00, '2024-01-20', 'Business laptops', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440605'::uuid, '550e8400-e29b-41d4-a716-446655440503', '550e8400-e29b-41d4-a716-446655440303', 2, 'Desk Lamp', 5, 0, 'PCS', 80.00, 0.10, 0.00, 440.00, '2024-01-20', 'LED desk lamps', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440606'::uuid, '550e8400-e29b-41d4-a716-446655440503', '550e8400-e29b-41d4-a716-446655440302', 3, 'A4 Paper', 10, 10, 'REAM', 20.00, 0.10, 0.00, 220.00, '2024-01-20', 'Copy paper', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PO-2024-005 lines (FULLY_RECEIVED)
  ('550e8400-e29b-41d4-a716-446655440607'::uuid, '550e8400-e29b-41d4-a716-446655440504', '550e8400-e29b-41d4-a716-446655440302', 1, 'A4 Paper', 30, 30, 'REAM', 25.00, 0.10, 0.00, 825.00, '2024-01-15', 'White A4 paper', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440608'::uuid, '550e8400-e29b-41d4-a716-446655440504', '550e8400-e29b-41d4-a716-446655440303', 2, 'Desk Lamp', 2, 2, 'PCS', 50.00, 0.10, 0.00, 110.00, '2024-01-15', 'LED lamps', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1),
  
  -- PO-2024-006 lines (CANCELLED)
  ('550e8400-e29b-41d4-a716-446655440609'::uuid, '550e8400-e29b-41d4-a716-446655440505', '550e8400-e29b-41d4-a716-446655440301', 1, 'Office Chair', 4, 0, 'PCS', 300.00, 0.10, 0.00, 1320.00, '2024-01-22', 'Ergonomic chairs', '550e8400-e29b-41d4-a716-446655440011', NOW(), NOW(), 1)
ON CONFLICT (purchase_order_id, line_number) DO UPDATE
SET product_id = EXCLUDED.product_id,
    description = EXCLUDED.description,
    quantity_ordered = EXCLUDED.quantity_ordered,
    quantity_received = EXCLUDED.quantity_received,
    uom = EXCLUDED.uom,
    unit_price = EXCLUDED.unit_price,
    tax_rate = EXCLUDED.tax_rate,
    discount_rate = EXCLUDED.discount_rate,
    line_total = EXCLUDED.line_total,
    expected_delivery_date = EXCLUDED.expected_delivery_date,
    notes = EXCLUDED.notes,
    updated_at = NOW();

-- Update the purchase order totals based on line items
UPDATE public.purchase_orders 
SET subtotal = (
    SELECT COALESCE(SUM(quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0))), 0)
    FROM public.purchase_order_lines 
    WHERE purchase_order_id = purchase_orders.id
),
tax_amount = (
    SELECT COALESCE(SUM(quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0)) * COALESCE(tax_rate, 0)), 0)
    FROM public.purchase_order_lines 
    WHERE purchase_order_id = purchase_orders.id
),
total_amount = (
    SELECT COALESCE(SUM(quantity_ordered * unit_price * (1 - COALESCE(discount_rate, 0)) * (1 + COALESCE(tax_rate, 0))), 0)
    FROM public.purchase_order_lines 
    WHERE purchase_order_id = purchase_orders.id
)
WHERE tenant_id = '550e8400-e29b-41d4-a716-446655440010';

-- Add some stock items for the products
INSERT INTO public.stock_items
  (id, tenant_id, product_id, warehouse_id, location_id, quantity_on_hand, quantity_available, quantity_reserved, reorder_point, max_stock_level, average_cost, last_cost, created_at, updated_at, version)
VALUES 
  ('550e8400-e29b-41d4-a716-446655440700'::uuid, '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440300', '550e8400-e29b-41d4-a716-446655440400', NULL, 5, 5, 0, 2, 20, 750.00, 750.00, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440701'::uuid, '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440301', '550e8400-e29b-41d4-a716-446655440400', NULL, 3, 3, 0, 1, 10, 200.00, 200.00, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440702'::uuid, '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440302', '550e8400-e29b-41d4-a716-446655440400', NULL, 50, 50, 0, 10, 100, 25.00, 25.00, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440703'::uuid, '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440303', '550e8400-e29b-41d4-a716-446655440400', NULL, 8, 8, 0, 2, 20, 50.00, 50.00, NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440704'::uuid, '550e8400-e29b-41d4-a716-446655440010', '550e8400-e29b-41d4-a716-446655440304', '550e8400-e29b-41d4-a716-446655440400', NULL, 2, 2, 0, 1, 5, 500.00, 500.00, NOW(), NOW(), 1)
ON CONFLICT (tenant_id, product_id, warehouse_id) DO UPDATE
SET quantity_on_hand = EXCLUDED.quantity_on_hand,
    quantity_available = EXCLUDED.quantity_available,
    quantity_reserved = EXCLUDED.quantity_reserved,
    reorder_point = EXCLUDED.reorder_point,
    max_stock_level = EXCLUDED.max_stock_level,
    average_cost = EXCLUDED.average_cost,
    last_cost = EXCLUDED.last_cost,
    updated_at = NOW();
