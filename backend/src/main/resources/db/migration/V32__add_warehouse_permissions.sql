-- =============================================================================
-- V32__add_warehouse_permissions.sql - Add missing warehouse permissions
-- =============================================================================

-- Add warehouse permissions
INSERT INTO public.permissions
  (id, code, name, description, module, resource, action, created_at, updated_at, version)
VALUES
  ('550e8400-e29b-41d4-a716-446655440070'::uuid, 'WAREHOUSE_READ', 'Read Warehouses', 'Read warehouse information', 'WAREHOUSE', 'WAREHOUSE', 'READ', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440071'::uuid, 'WAREHOUSE_CREATE', 'Create Warehouses', 'Create warehouse information', 'WAREHOUSE', 'WAREHOUSE', 'CREATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440072'::uuid, 'WAREHOUSE_UPDATE', 'Update Warehouses', 'Update warehouse information', 'WAREHOUSE', 'WAREHOUSE', 'UPDATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440073'::uuid, 'WAREHOUSE_DELETE', 'Delete Warehouses', 'Delete warehouse information', 'WAREHOUSE', 'WAREHOUSE', 'DELETE', NOW(), NOW(), 1)
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    module      = EXCLUDED.module,
    resource    = EXCLUDED.resource,
    action      = EXCLUDED.action,
    updated_at  = NOW(),
    version     = public.permissions.version + 1;

-- Add sales permissions (also missing)
INSERT INTO public.permissions
  (id, code, name, description, module, resource, action, created_at, updated_at, version)
VALUES
  ('550e8400-e29b-41d4-a716-446655440074'::uuid, 'SALES_READ', 'Read Sales', 'Read sales information', 'SALES', 'SALES', 'READ', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440075'::uuid, 'SALES_CREATE', 'Create Sales', 'Create sales information', 'SALES', 'SALES', 'CREATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440076'::uuid, 'SALES_UPDATE', 'Update Sales', 'Update sales information', 'SALES', 'SALES', 'UPDATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440077'::uuid, 'SALES_DELETE', 'Delete Sales', 'Delete sales information', 'SALES', 'SALES', 'DELETE', NOW(), NOW(), 1)
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    module      = EXCLUDED.module,
    resource    = EXCLUDED.resource,
    action      = EXCLUDED.action,
    updated_at  = NOW(),
    version     = public.permissions.version + 1;

-- Add purchasing permissions (also missing)
INSERT INTO public.permissions
  (id, code, name, description, module, resource, action, created_at, updated_at, version)
VALUES
  ('550e8400-e29b-41d4-a716-446655440078'::uuid, 'PURCHASING_READ', 'Read Purchasing', 'Read purchasing information', 'PURCHASING', 'PURCHASING', 'READ', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440079'::uuid, 'PURCHASING_CREATE', 'Create Purchasing', 'Create purchasing information', 'PURCHASING', 'PURCHASING', 'CREATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440080'::uuid, 'PURCHASING_UPDATE', 'Update Purchasing', 'Update purchasing information', 'PURCHASING', 'PURCHASING', 'UPDATE', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440081'::uuid, 'PURCHASING_DELETE', 'Delete Purchasing', 'Delete purchasing information', 'PURCHASING', 'PURCHASING', 'DELETE', NOW(), NOW(), 1)
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    module      = EXCLUDED.module,
    resource    = EXCLUDED.resource,
    action      = EXCLUDED.action,
    updated_at  = NOW(),
    version     = public.permissions.version + 1;

-- Add reporting permissions (also missing)
INSERT INTO public.permissions
  (id, code, name, description, module, resource, action, created_at, updated_at, version)
VALUES
  ('550e8400-e29b-41d4-a716-446655440082'::uuid, 'REPORTING_READ', 'Read Reports', 'Read reporting information', 'REPORTING', 'REPORTING', 'READ', NOW(), NOW(), 1),
  ('550e8400-e29b-41d4-a716-446655440083'::uuid, 'REPORTING_CREATE', 'Create Reports', 'Create reporting information', 'REPORTING', 'REPORTING', 'CREATE', NOW(), NOW(), 1)
ON CONFLICT (code) DO UPDATE
SET name        = EXCLUDED.name,
    description = EXCLUDED.description,
    module      = EXCLUDED.module,
    resource    = EXCLUDED.resource,
    action      = EXCLUDED.action,
    updated_at  = NOW(),
    version     = public.permissions.version + 1;

-- Assign all new permissions to SUPER_ADMIN role
WITH super_role AS (
  SELECT r.id AS role_id
  FROM public.roles r
  JOIN public.tenants t ON t.id = r.tenant_id
  WHERE r.name = 'SUPER_ADMIN'
    AND t.code = 'HMS_MAIN'
),
new_permissions AS (
  SELECT code FROM (VALUES
    ('WAREHOUSE_READ'),
    ('WAREHOUSE_CREATE'),
    ('WAREHOUSE_UPDATE'),
    ('WAREHOUSE_DELETE'),
    ('SALES_READ'),
    ('SALES_CREATE'),
    ('SALES_UPDATE'),
    ('SALES_DELETE'),
    ('PURCHASING_READ'),
    ('PURCHASING_CREATE'),
    ('PURCHASING_UPDATE'),
    ('PURCHASING_DELETE'),
    ('REPORTING_READ'),
    ('REPORTING_CREATE')
  ) AS v(code)
),
to_insert AS (
  SELECT
    gen_random_uuid() AS id,
    sr.role_id,
    perm.id AS permission_id,
    now()   AS created_at,
    now()   AS updated_at,
    1       AS version
  FROM super_role sr
  JOIN new_permissions np ON TRUE
  JOIN public.permissions perm ON perm.code = np.code
)
INSERT INTO public.role_permissions (id, role_id, permission_id, created_at, updated_at, version)
SELECT i.id, i.role_id, i.permission_id, i.created_at, i.updated_at, i.version
FROM to_insert i
WHERE NOT EXISTS (
  SELECT 1 FROM public.role_permissions rp
  WHERE rp.role_id = i.role_id
    AND rp.permission_id = i.permission_id
);

