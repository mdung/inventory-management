-- =============================================================================
-- R__report_views.sql - Repeatable migration for report views and analytics
-- =============================================================================

-- Drop existing views if they exist
DROP MATERIALIZED VIEW IF EXISTS v_stock_on_hand CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_inventory_valuation CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_stock_movement_summary CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_product_performance CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_warehouse_summary CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_supplier_performance CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_customer_performance CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_purchase_summary CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_sales_summary CASCADE;
DROP MATERIALIZED VIEW IF EXISTS v_inventory_aging CASCADE;

-- =============================================================================
-- STOCK ON HAND VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_stock_on_hand AS
SELECT 
    si.tenant_id,
    si.product_id,
    p.sku,
    p.name as product_name,
    p.uom,
    p.category_id,
    pc.name as category_name,
    p.brand_id,
    pb.name as brand_name,
    si.variant_id,
    pv.variant_sku,
    pv.variant_name,
    si.warehouse_id,
    w.code as warehouse_code,
    w.name as warehouse_name,
    si.location_id,
    wl.code as location_code,
    wl.name as location_name,
    si.lot_no,
    si.serial_no,
    si.expiry_date,
    si.qty_on_hand,
    si.qty_reserved,
    si.qty_available,
    si.qty_allocated,
    si.unit_cost,
    si.total_cost,
    si.last_movement_at,
    si.status,
    p.reorder_point,
    p.min_stock,
    p.max_stock,
    CASE 
        WHEN si.qty_on_hand <= p.reorder_point THEN 'LOW_STOCK'
        WHEN si.qty_on_hand >= p.max_stock THEN 'OVERSTOCK'
        ELSE 'NORMAL'
    END as stock_status,
    CASE 
        WHEN si.expiry_date IS NOT NULL AND si.expiry_date <= CURRENT_DATE + INTERVAL '30 days' THEN 'EXPIRING_SOON'
        WHEN si.expiry_date IS NOT NULL AND si.expiry_date <= CURRENT_DATE THEN 'EXPIRED'
        ELSE 'VALID'
    END as expiry_status
FROM stock_items si
JOIN products p ON si.product_id = p.id
LEFT JOIN product_categories pc ON p.category_id = pc.id
LEFT JOIN product_brands pb ON p.brand_id = pb.id
LEFT JOIN product_variants pv ON si.variant_id = pv.id
JOIN warehouses w ON si.warehouse_id = w.id
LEFT JOIN warehouse_locations wl ON si.location_id = wl.id
WHERE si.status = 'ACTIVE';

-- Create indexes on the materialized view
CREATE INDEX idx_v_stock_on_hand_tenant_product ON v_stock_on_hand(tenant_id, product_id);
CREATE INDEX idx_v_stock_on_hand_warehouse ON v_stock_on_hand(warehouse_id);
CREATE INDEX idx_v_stock_on_hand_category ON v_stock_on_hand(category_id);
CREATE INDEX idx_v_stock_on_hand_brand ON v_stock_on_hand(brand_id);
CREATE INDEX idx_v_stock_on_hand_stock_status ON v_stock_on_hand(stock_status);
CREATE INDEX idx_v_stock_on_hand_expiry_status ON v_stock_on_hand(expiry_status);

-- =============================================================================
-- INVENTORY VALUATION VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_inventory_valuation AS
SELECT 
    si.tenant_id,
    si.product_id,
    p.sku,
    p.name as product_name,
    p.uom,
    p.category_id,
    pc.name as category_name,
    p.brand_id,
    pb.name as brand_name,
    si.warehouse_id,
    w.code as warehouse_code,
    w.name as warehouse_name,
    si.variant_id,
    pv.variant_sku,
    pv.variant_name,
    si.lot_no,
    si.serial_no,
    si.expiry_date,
    si.qty_on_hand,
    si.unit_cost,
    si.total_cost,
    p.cost_method,
    CASE 
        WHEN p.cost_method = 'FIFO' THEN si.unit_cost
        WHEN p.cost_method = 'MOVING_AVG' THEN si.unit_cost
        WHEN p.cost_method = 'STANDARD' THEN si.unit_cost
        ELSE si.unit_cost
    END as valuation_cost,
    CASE 
        WHEN p.cost_method = 'FIFO' THEN si.qty_on_hand * si.unit_cost
        WHEN p.cost_method = 'MOVING_AVG' THEN si.qty_on_hand * si.unit_cost
        WHEN p.cost_method = 'STANDARD' THEN si.qty_on_hand * si.unit_cost
        ELSE si.qty_on_hand * si.unit_cost
    END as valuation_amount
FROM stock_items si
JOIN products p ON si.product_id = p.id
LEFT JOIN product_categories pc ON p.category_id = pc.id
LEFT JOIN product_brands pb ON p.brand_id = pb.id
LEFT JOIN product_variants pv ON si.variant_id = pv.id
JOIN warehouses w ON si.warehouse_id = w.id
WHERE si.status = 'ACTIVE' AND si.qty_on_hand > 0;

-- Create indexes on the materialized view
CREATE INDEX idx_v_inventory_valuation_tenant_product ON v_inventory_valuation(tenant_id, product_id);
CREATE INDEX idx_v_inventory_valuation_warehouse ON v_inventory_valuation(warehouse_id);
CREATE INDEX idx_v_inventory_valuation_category ON v_inventory_valuation(category_id);
CREATE INDEX idx_v_inventory_valuation_cost_method ON v_inventory_valuation(cost_method);

-- =============================================================================
-- STOCK MOVEMENT SUMMARY VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_stock_movement_summary AS
SELECT 
    sm.tenant_id,
    sm.product_id,
    p.sku,
    p.name as product_name,
    sm.movement_type,
    DATE_TRUNC('day', sm.movement_date) as movement_date,
    COUNT(*) as movement_count,
    SUM(sm.quantity) as total_quantity,
    AVG(sm.unit_cost) as avg_unit_cost,
    SUM(sm.total_cost) as total_cost,
    sm.from_warehouse_id,
    wf.code as from_warehouse_code,
    wf.name as from_warehouse_name,
    sm.to_warehouse_id,
    wt.code as to_warehouse_code,
    wt.name as to_warehouse_name,
    sm.reference_type,
    COUNT(DISTINCT sm.reference_id) as unique_references
FROM stock_movements sm
JOIN products p ON sm.product_id = p.id
LEFT JOIN warehouses wf ON sm.from_warehouse_id = wf.id
LEFT JOIN warehouses wt ON sm.to_warehouse_id = wt.id
GROUP BY 
    sm.tenant_id, sm.product_id, p.sku, p.name, sm.movement_type,
    DATE_TRUNC('day', sm.movement_date), sm.from_warehouse_id, wf.code, wf.name,
    sm.to_warehouse_id, wt.code, wt.name, sm.reference_type;

-- Create indexes on the materialized view
CREATE INDEX idx_v_stock_movement_summary_tenant_product ON v_stock_movement_summary(tenant_id, product_id);
CREATE INDEX idx_v_stock_movement_summary_date ON v_stock_movement_summary(movement_date);
CREATE INDEX idx_v_stock_movement_summary_type ON v_stock_movement_summary(movement_type);

-- =============================================================================
-- PRODUCT PERFORMANCE VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_product_performance AS
SELECT 
    p.tenant_id,
    p.id as product_id,
    p.sku,
    p.name as product_name,
    p.category_id,
    pc.name as category_name,
    p.brand_id,
    pb.name as brand_name,
    p.uom,
    -- Stock metrics
    COALESCE(SUM(si.qty_on_hand), 0) as total_qty_on_hand,
    COALESCE(SUM(si.qty_reserved), 0) as total_qty_reserved,
    COALESCE(SUM(si.qty_available), 0) as total_qty_available,
    COALESCE(SUM(si.total_cost), 0) as total_inventory_value,
    -- Movement metrics (last 30 days)
    COALESCE(SUM(CASE WHEN sm.movement_date >= CURRENT_DATE - INTERVAL '30 days' THEN sm.quantity ELSE 0 END), 0) as qty_moved_30d,
    COALESCE(COUNT(CASE WHEN sm.movement_date >= CURRENT_DATE - INTERVAL '30 days' THEN 1 END), 0) as movements_30d,
    -- Sales metrics (last 30 days)
    COALESCE(SUM(CASE WHEN sol.created_at >= CURRENT_DATE - INTERVAL '30 days' THEN sol.quantity_ordered ELSE 0 END), 0) as qty_sold_30d,
    COALESCE(SUM(CASE WHEN sol.created_at >= CURRENT_DATE - INTERVAL '30 days' THEN sol.line_total ELSE 0 END), 0) as revenue_30d,
    -- Purchase metrics (last 30 days)
    COALESCE(SUM(CASE WHEN pol.created_at >= CURRENT_DATE - INTERVAL '30 days' THEN pol.quantity_ordered ELSE 0 END), 0) as qty_purchased_30d,
    COALESCE(SUM(CASE WHEN pol.created_at >= CURRENT_DATE - INTERVAL '30 days' THEN pol.line_total ELSE 0 END), 0) as purchase_cost_30d,
    -- Turnover calculation
    CASE 
        WHEN COALESCE(SUM(si.qty_on_hand), 0) > 0 THEN 
            COALESCE(SUM(CASE WHEN sol.created_at >= CURRENT_DATE - INTERVAL '30 days' THEN sol.quantity_ordered ELSE 0 END), 0) / COALESCE(SUM(si.qty_on_hand), 0)
        ELSE 0 
    END as turnover_rate_30d
FROM products p
LEFT JOIN product_categories pc ON p.category_id = pc.id
LEFT JOIN product_brands pb ON p.brand_id = pb.id
LEFT JOIN stock_items si ON p.id = si.product_id AND si.status = 'ACTIVE'
LEFT JOIN stock_movements sm ON p.id = sm.product_id
LEFT JOIN sales_order_lines sol ON p.id = sol.product_id
LEFT JOIN purchase_order_lines pol ON p.id = pol.product_id
WHERE p.status = 'ACTIVE'
GROUP BY p.id, p.sku, p.name, p.category_id, pc.name, p.brand_id, pb.name, p.uom;

-- Create indexes on the materialized view
CREATE INDEX idx_v_product_performance_tenant_product ON v_product_performance(tenant_id, product_id);
CREATE INDEX idx_v_product_performance_category ON v_product_performance(category_id);
CREATE INDEX idx_v_product_performance_brand ON v_product_performance(brand_id);
CREATE INDEX idx_v_product_performance_turnover ON v_product_performance(turnover_rate_30d);

-- =============================================================================
-- WAREHOUSE SUMMARY VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_warehouse_summary AS
SELECT 
    w.tenant_id,
    w.id as warehouse_id,
    w.code as warehouse_code,
    w.name as warehouse_name,
    w.status as warehouse_status,
    -- Location counts
    COUNT(DISTINCT wl.id) as total_locations,
    COUNT(DISTINCT CASE WHEN wl.status = 'ACTIVE' THEN wl.id END) as active_locations,
    -- Stock metrics
    COALESCE(SUM(si.qty_on_hand), 0) as total_qty_on_hand,
    COALESCE(SUM(si.qty_reserved), 0) as total_qty_reserved,
    COALESCE(SUM(si.qty_available), 0) as total_qty_available,
    COALESCE(SUM(si.total_cost), 0) as total_inventory_value,
    -- Product counts
    COUNT(DISTINCT si.product_id) as unique_products,
    COUNT(DISTINCT CASE WHEN si.qty_on_hand > 0 THEN si.product_id END) as active_products,
    -- Movement metrics (last 7 days)
    COALESCE(SUM(CASE WHEN sm.movement_date >= CURRENT_DATE - INTERVAL '7 days' THEN 1 ELSE 0 END), 0) as movements_7d,
    COALESCE(SUM(CASE WHEN sm.movement_date >= CURRENT_DATE - INTERVAL '7 days' THEN sm.quantity ELSE 0 END), 0) as qty_moved_7d,
    -- Utilization
    CASE 
        WHEN COUNT(DISTINCT wl.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN si.qty_on_hand > 0 THEN wl.id END)::DECIMAL / COUNT(DISTINCT wl.id) * 100
        ELSE 0 
    END as location_utilization_percent
FROM warehouses w
LEFT JOIN warehouse_locations wl ON w.id = wl.warehouse_id
LEFT JOIN stock_items si ON w.id = si.warehouse_id AND si.status = 'ACTIVE'
LEFT JOIN stock_movements sm ON w.id IN (sm.from_warehouse_id, sm.to_warehouse_id)
GROUP BY w.id, w.code, w.name, w.status;

-- Create indexes on the materialized view
CREATE INDEX idx_v_warehouse_summary_tenant ON v_warehouse_summary(tenant_id);
CREATE INDEX idx_v_warehouse_summary_code ON v_warehouse_summary(warehouse_code);
CREATE INDEX idx_v_warehouse_summary_utilization ON v_warehouse_summary(location_utilization_percent);

-- =============================================================================
-- SUPPLIER PERFORMANCE VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_supplier_performance AS
SELECT 
    s.tenant_id,
    s.id as supplier_id,
    s.code as supplier_code,
    s.name as supplier_name,
    s.status as supplier_status,
    -- Purchase metrics (last 90 days)
    COUNT(DISTINCT po.id) as total_pos_90d,
    COALESCE(SUM(po.total_amount), 0) as total_purchase_amount_90d,
    COALESCE(SUM(pol.quantity_ordered), 0) as total_qty_ordered_90d,
    -- Delivery performance
    COUNT(DISTINCT CASE WHEN po.status = 'FULLY_RECEIVED' THEN po.id END) as completed_pos_90d,
    CASE 
        WHEN COUNT(DISTINCT po.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN po.status = 'FULLY_RECEIVED' THEN po.id END)::DECIMAL / COUNT(DISTINCT po.id) * 100
        ELSE 0 
    END as completion_rate_90d,
    -- On-time delivery
    COUNT(DISTINCT CASE WHEN po.expected_delivery_date >= po.updated_at THEN po.id END) as on_time_deliveries,
    CASE 
        WHEN COUNT(DISTINCT po.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN po.expected_delivery_date >= po.updated_at THEN po.id END)::DECIMAL / COUNT(DISTINCT po.id) * 100
        ELSE 0 
    END as on_time_delivery_rate,
    -- Average lead time (in days)
    AVG(CASE WHEN po.expected_delivery_date IS NOT NULL AND po.order_date IS NOT NULL 
        THEN (po.expected_delivery_date::date - po.order_date::date) END)::numeric AS avg_lead_time_days,
    -- Quality metrics
    COUNT(DISTINCT grl.id) as total_receipt_lines,
    COUNT(DISTINCT CASE WHEN grl.quality_status = 'ACCEPTED' THEN grl.id END) as accepted_lines,
    CASE 
        WHEN COUNT(DISTINCT grl.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN grl.quality_status = 'ACCEPTED' THEN grl.id END)::DECIMAL / COUNT(DISTINCT grl.id) * 100
        ELSE 0 
    END as quality_acceptance_rate
FROM suppliers s
LEFT JOIN purchase_orders po ON s.id = po.supplier_id 
    AND po.created_at >= CURRENT_DATE - INTERVAL '90 days'
LEFT JOIN purchase_order_lines pol ON po.id = pol.purchase_order_id
LEFT JOIN goods_receipt_lines grl ON pol.id = grl.purchase_order_line_id
GROUP BY s.id, s.code, s.name, s.status;

-- Create indexes on the materialized view
CREATE INDEX idx_v_supplier_performance_tenant ON v_supplier_performance(tenant_id);
CREATE INDEX idx_v_supplier_performance_code ON v_supplier_performance(supplier_code);
CREATE INDEX idx_v_supplier_performance_completion_rate ON v_supplier_performance(completion_rate_90d);

-- =============================================================================
-- CUSTOMER PERFORMANCE VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_customer_performance AS
SELECT 
    c.tenant_id,
    c.id as customer_id,
    c.code as customer_code,
    c.name as customer_name,
    c.status as customer_status,
    -- Sales metrics (last 90 days)
    COUNT(DISTINCT so.id) as total_orders_90d,
    COALESCE(SUM(so.total_amount), 0) as total_sales_amount_90d,
    COALESCE(SUM(sol.quantity_ordered), 0) as total_qty_ordered_90d,
    -- Order fulfillment
    COUNT(DISTINCT CASE WHEN so.status IN ('SHIPPED', 'DELIVERED') THEN so.id END) as fulfilled_orders_90d,
    CASE 
        WHEN COUNT(DISTINCT so.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN so.status IN ('SHIPPED', 'DELIVERED') THEN so.id END)::DECIMAL / COUNT(DISTINCT so.id) * 100
        ELSE 0 
    END as fulfillment_rate_90d,
    -- On-time delivery
    COUNT(DISTINCT CASE WHEN so.promised_delivery_date >= so.updated_at THEN so.id END) as on_time_deliveries,
    CASE 
        WHEN COUNT(DISTINCT so.id) > 0 THEN 
            COUNT(DISTINCT CASE WHEN so.promised_delivery_date >= so.updated_at THEN so.id END)::DECIMAL / COUNT(DISTINCT so.id) * 100
        ELSE 0 
    END as on_time_delivery_rate,
    -- Average order value
    CASE 
        WHEN COUNT(DISTINCT so.id) > 0 THEN 
            COALESCE(SUM(so.total_amount), 0) / COUNT(DISTINCT so.id)
        ELSE 0 
    END as avg_order_value,
    -- Return metrics
    COUNT(DISTINCT cr.id) as total_returns,
    COALESCE(SUM(cr.total_amount), 0) as total_return_amount,
    CASE 
        WHEN COALESCE(SUM(so.total_amount), 0) > 0 THEN 
            COALESCE(SUM(cr.total_amount), 0) / COALESCE(SUM(so.total_amount), 0) * 100
        ELSE 0 
    END as return_rate_percent
FROM customers c
LEFT JOIN sales_orders so ON c.id = so.customer_id 
    AND so.created_at >= CURRENT_DATE - INTERVAL '90 days'
LEFT JOIN sales_order_lines sol ON so.id = sol.sales_order_id
LEFT JOIN customer_returns cr ON c.id = cr.customer_id
GROUP BY c.id, c.code, c.name, c.status;

-- Create indexes on the materialized view
CREATE INDEX idx_v_customer_performance_tenant ON v_customer_performance(tenant_id);
CREATE INDEX idx_v_customer_performance_code ON v_customer_performance(customer_code);
CREATE INDEX idx_v_customer_performance_fulfillment_rate ON v_customer_performance(fulfillment_rate_90d);

-- =============================================================================
-- PURCHASE SUMMARY VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_purchase_summary AS
SELECT 
    po.tenant_id,
    DATE_TRUNC('day', po.order_date) as order_date,
    po.supplier_id,
    s.code as supplier_code,
    s.name as supplier_name,
    po.status as po_status,
    COUNT(DISTINCT po.id) as order_count,
    COALESCE(SUM(po.total_amount), 0) as total_order_amount,
    COALESCE(SUM(pol.quantity_ordered), 0) as total_qty_ordered,
    COALESCE(SUM(pol.quantity_received), 0) as total_qty_received,
    CASE 
        WHEN COALESCE(SUM(pol.quantity_ordered), 0) > 0 THEN 
            COALESCE(SUM(pol.quantity_received), 0) / COALESCE(SUM(pol.quantity_ordered), 0) * 100
        ELSE 0 
    END as receipt_completion_rate,
    -- GRN metrics
    COUNT(DISTINCT grn.id) as grn_count,
    COALESCE(SUM(grn.total_quantity), 0) as total_qty_received_grn,
    COALESCE(SUM(grn.total_amount), 0) as total_amount_received_grn
FROM purchase_orders po
JOIN suppliers s ON po.supplier_id = s.id
LEFT JOIN purchase_order_lines pol ON po.id = pol.purchase_order_id
LEFT JOIN goods_receipt_notes grn ON po.id = grn.purchase_order_id
WHERE po.created_at >= CURRENT_DATE - INTERVAL '90 days'
GROUP BY 
    po.tenant_id, DATE_TRUNC('day', po.order_date), po.supplier_id, 
    s.code, s.name, po.status;

-- Create indexes on the materialized view
CREATE INDEX idx_v_purchase_summary_tenant_date ON v_purchase_summary(tenant_id, order_date);
CREATE INDEX idx_v_purchase_summary_supplier ON v_purchase_summary(supplier_id);
CREATE INDEX idx_v_purchase_summary_status ON v_purchase_summary(po_status);

-- =============================================================================
-- SALES SUMMARY VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_sales_summary AS
SELECT 
    so.tenant_id,
    DATE_TRUNC('day', so.order_date) as order_date,
    so.customer_id,
    c.code as customer_code,
    c.name as customer_name,
    so.status as so_status,
    COUNT(DISTINCT so.id) as order_count,
    COALESCE(SUM(so.total_amount), 0) as total_order_amount,
    COALESCE(SUM(sol.quantity_ordered), 0) as total_qty_ordered,
    COALESCE(SUM(sol.quantity_allocated), 0) as total_qty_allocated,
    COALESCE(SUM(sol.quantity_picked), 0) as total_qty_picked,
    COALESCE(SUM(sol.quantity_shipped), 0) as total_qty_shipped,
    -- Fulfillment metrics
    CASE 
        WHEN COALESCE(SUM(sol.quantity_ordered), 0) > 0 THEN 
            COALESCE(SUM(sol.quantity_shipped), 0) / COALESCE(SUM(sol.quantity_ordered), 0) * 100
        ELSE 0 
    END as fulfillment_rate,
    -- Pick metrics
    COUNT(DISTINCT pt.id) as pick_task_count,
    COUNT(DISTINCT po.id) as pack_operation_count,
    COUNT(DISTINCT sh.id) as shipment_count
FROM sales_orders so
JOIN customers c ON so.customer_id = c.id
LEFT JOIN sales_order_lines sol ON so.id = sol.sales_order_id
-- Pick tasks are linked via pick_task_lines -> sales_order_lines
LEFT JOIN pick_task_lines ptl ON ptl.sales_order_line_id = sol.id
LEFT JOIN pick_tasks pt ON pt.id = ptl.pick_task_id
LEFT JOIN pack_operations po ON so.id = po.sales_order_id
LEFT JOIN shipping sh ON so.id = sh.sales_order_id
WHERE so.created_at >= CURRENT_DATE - INTERVAL '90 days'
GROUP BY 
    so.tenant_id, DATE_TRUNC('day', so.order_date), so.customer_id, 
    c.code, c.name, so.status;

-- Create indexes on the materialized view
CREATE INDEX idx_v_sales_summary_tenant_date ON v_sales_summary(tenant_id, order_date);
CREATE INDEX idx_v_sales_summary_customer ON v_sales_summary(customer_id);
CREATE INDEX idx_v_sales_summary_status ON v_sales_summary(so_status);

-- =============================================================================
-- INVENTORY AGING VIEW
-- =============================================================================

CREATE MATERIALIZED VIEW v_inventory_aging AS
SELECT 
    si.tenant_id,
    si.product_id,
    p.sku,
    p.name as product_name,
    p.category_id,
    pc.name as category_name,
    si.warehouse_id,
    w.code as warehouse_code,
    w.name as warehouse_name,
    si.lot_no,
    si.serial_no,
    si.expiry_date,
    si.qty_on_hand,
    si.unit_cost,
    si.total_cost,
    -- Aging buckets
    CASE 
        WHEN si.last_movement_at IS NULL THEN 'NO_MOVEMENT'
        WHEN si.last_movement_at >= CURRENT_DATE - INTERVAL '30 days' THEN '0-30_DAYS'
        WHEN si.last_movement_at >= CURRENT_DATE - INTERVAL '60 days' THEN '31-60_DAYS'
        WHEN si.last_movement_at >= CURRENT_DATE - INTERVAL '90 days' THEN '61-90_DAYS'
        WHEN si.last_movement_at >= CURRENT_DATE - INTERVAL '180 days' THEN '91-180_DAYS'
        ELSE 'OVER_180_DAYS'
    END as aging_bucket,
    -- Days since last movement
    CASE 
        WHEN si.last_movement_at IS NULL THEN NULL
        ELSE (CURRENT_DATE::date - si.last_movement_at::date)
    END AS days_since_last_movement,
    -- Expiry aging
    CASE 
        WHEN si.expiry_date IS NULL THEN NULL
        WHEN si.expiry_date <= CURRENT_DATE THEN 'EXPIRED'
        WHEN si.expiry_date <= CURRENT_DATE + INTERVAL '30 days' THEN 'EXPIRING_30_DAYS'
        WHEN si.expiry_date <= CURRENT_DATE + INTERVAL '60 days' THEN 'EXPIRING_60_DAYS'
        WHEN si.expiry_date <= CURRENT_DATE + INTERVAL '90 days' THEN 'EXPIRING_90_DAYS'
        ELSE 'VALID_OVER_90_DAYS'
    END as expiry_aging,
    -- Days until expiry
    CASE 
        WHEN si.expiry_date IS NULL THEN NULL
        ELSE (si.expiry_date::date - CURRENT_DATE::date)
    END AS days_until_expiry
FROM stock_items si
JOIN products p ON si.product_id = p.id
LEFT JOIN product_categories pc ON p.category_id = pc.id
JOIN warehouses w ON si.warehouse_id = w.id
WHERE si.status = 'ACTIVE' AND si.qty_on_hand > 0;

-- Create indexes on the materialized view
CREATE INDEX idx_v_inventory_aging_tenant_product ON v_inventory_aging(tenant_id, product_id);
CREATE INDEX idx_v_inventory_aging_warehouse ON v_inventory_aging(warehouse_id);
CREATE INDEX idx_v_inventory_aging_bucket ON v_inventory_aging(aging_bucket);
CREATE INDEX idx_v_inventory_aging_expiry ON v_inventory_aging(expiry_aging);
CREATE INDEX idx_v_inventory_aging_days_movement ON v_inventory_aging(days_since_last_movement);

-- =============================================================================
-- REFRESH FUNCTION
-- =============================================================================

-- Function to refresh all materialized views
CREATE OR REPLACE FUNCTION refresh_all_report_views()
RETURNS VOID AS $$
BEGIN
    REFRESH MATERIALIZED VIEW v_stock_on_hand;
    REFRESH MATERIALIZED VIEW v_inventory_valuation;
    REFRESH MATERIALIZED VIEW v_stock_movement_summary;
    REFRESH MATERIALIZED VIEW v_product_performance;
    REFRESH MATERIALIZED VIEW v_warehouse_summary;
    REFRESH MATERIALIZED VIEW v_supplier_performance;
    REFRESH MATERIALIZED VIEW v_customer_performance;
    REFRESH MATERIALIZED VIEW v_purchase_summary;
    REFRESH MATERIALIZED VIEW v_sales_summary;
    REFRESH MATERIALIZED VIEW v_inventory_aging;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- COMMENTS
-- =============================================================================

COMMENT ON MATERIALIZED VIEW v_stock_on_hand IS 'Current stock levels with product and location details';
COMMENT ON MATERIALIZED VIEW v_inventory_valuation IS 'Inventory valuation by product and costing method';
COMMENT ON MATERIALIZED VIEW v_stock_movement_summary IS 'Daily stock movement summaries';
COMMENT ON MATERIALIZED VIEW v_product_performance IS 'Product performance metrics including turnover and sales';
COMMENT ON MATERIALIZED VIEW v_warehouse_summary IS 'Warehouse utilization and performance metrics';
COMMENT ON MATERIALIZED VIEW v_supplier_performance IS 'Supplier performance metrics including delivery and quality';
COMMENT ON MATERIALIZED VIEW v_customer_performance IS 'Customer performance metrics including fulfillment and returns';
COMMENT ON MATERIALIZED VIEW v_purchase_summary IS 'Daily purchase order and receipt summaries';
COMMENT ON MATERIALIZED VIEW v_sales_summary IS 'Daily sales order and fulfillment summaries';
COMMENT ON MATERIALIZED VIEW v_inventory_aging IS 'Inventory aging analysis by movement and expiry';

COMMENT ON FUNCTION refresh_all_report_views() IS 'Refresh all materialized views for reporting'; 