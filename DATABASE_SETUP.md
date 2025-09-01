# 🏥 HMS Database Setup & Data Seeding

This document provides comprehensive instructions for setting up the PostgreSQL database for the Hospital Management System (HMS) with initial data seeding.

## 📋 Prerequisites

- **Docker** (version 20.10+)
- **Docker Compose** (version 2.0+)
- **PostgreSQL 15+** (if not using Docker)
- **Java 17+** (for running Flyway migrations)

## 🗄️ Database Configuration

### Connection Details
- **Host**: `localhost` (or `postgres` if using Docker Compose)
- **Port**: `5432`
- **Database**: `inventory_system`
- **Username**: `hms_user`
- **Password**: `hms_password`

### Environment Variables
```bash
# Linux/Mac
export POSTGRES_HOST=localhost
export POSTGRES_PORT=5432
export POSTGRES_DB=inventory_system
export POSTGRES_USER=hms_user
export POSTGRES_PASSWORD=hms_password

# Windows
set POSTGRES_HOST=localhost
set POSTGRES_PORT=5432
set POSTGRES_DB=inventory_system
set POSTGRES_USER=hms_user
set POSTGRES_PASSWORD=hms_password
```

## 🚀 Quick Start with Docker

### 1. Start Database Services
```bash
# Start PostgreSQL and Redis
docker-compose up -d postgres redis

# Check service status
docker-compose ps
```

### 2. Wait for Database Ready
```bash
# Check if PostgreSQL is ready
docker exec hms_postgres pg_isready -U hms_user -d inventory_system
```

### 3. Run Flyway Migrations
```bash
cd backend
mvn flyway:migrate
```

## 🛠️ Automated Setup Scripts

### Linux/Mac
```bash
# Make script executable
chmod +x setup-database.sh

# Run setup script
./setup-database.sh
```

### Windows
```cmd
# Run setup script
setup-database.bat
```

## 📊 Database Schema Overview

### Core Tables
1. **`tenants`** - Multi-tenancy support
2. **`users`** - User management
3. **`roles`** - Role-based access control
4. **`permissions`** - System permissions
5. **`user_roles`** - User-role assignments
6. **`role_permissions`** - Role-permission assignments

### Master Data Tables
1. **`product_categories`** - Product classification
2. **`product_brands`** - Product brands
3. **`products`** - Product master data
4. **`warehouses`** - Warehouse locations
5. **`warehouse_locations`** - Storage locations within warehouses
6. **`suppliers`** - Supplier information
7. **`customers`** - Customer information

### Inventory Tables
1. **`stock_items`** - Current stock levels
2. **`stock_movements`** - Stock movement history
3. **`stock_reservations`** - Stock reservations
4. **`barcodes`** - Product barcode information

### Transaction Tables
1. **`purchase_orders`** - Purchase order management
2. **`sales_orders`** - Sales order management
3. **`goods_receipt_notes`** - Goods receipt processing
4. **`shipping_orders`** - Shipping management

### Audit & Reporting Tables
1. **`audit_logs`** - System audit trail
2. **`report_views`** - Reporting views

## 🌱 Initial Data Seeding

### Default Tenant
- **Code**: `HMS_MAIN`
- **Name**: Hospital Management System
- **Description**: Main hospital inventory and stock management system

### Default Admin User
- **Email**: `admin@hms.com`
- **Password**: `admin123`
- **Role**: `SUPER_ADMIN`
- **Status**: `ACTIVE`

### Sample Products
1. **Surgical Masks** (MS001) - Medical Supplies
2. **Nitrile Gloves** (MS002) - Medical Supplies
3. **Paracetamol 500mg** (PH001) - Pharmaceuticals
4. **Scalpel Handle #3** (SI001) - Surgical Instruments
5. **Digital Thermometer** (LE001) - Laboratory Equipment

### Sample Warehouses
1. **Main Hospital Warehouse** (WH001) - General supplies
2. **Pharmacy Storage** (WH002) - Pharmaceutical products

### Sample Suppliers
1. **MediCorp Supplies** - Medical equipment
2. **PharmaTech Solutions** - Pharmaceutical products

## 🔄 Flyway Migration Files

### Migration Sequence
1. **V1__baseline.sql** - Core schema and tables
2. **V2__master_data.sql** - Master data tables
3. **V3__inventory_core.sql** - Inventory management tables
4. **V4__purchasing.sql** - Purchasing tables
5. **V5__sales.sql** - Sales and fulfillment tables
6. **V6__seed_data.sql** - Initial data seeding
7. **R__report_views.sql** - Reporting views

### Running Migrations
```bash
# Navigate to backend directory
cd backend

# Run all pending migrations
mvn flyway:migrate

# Check migration status
mvn flyway:info

# Validate migrations
mvn flyway:validate

# Repair migrations (if needed)
mvn flyway:repair
```

## 🧪 Testing Database Connection

### Using psql (if PostgreSQL client is installed)
```bash
psql -h localhost -U hms_user -d inventory_system
```

### Using Docker
```bash
# Connect to PostgreSQL container
docker exec -it hms_postgres psql -U hms_user -d inventory_system

# Run test queries
SELECT version();
SELECT current_database();
SELECT current_user;
```

### Using Spring Boot Application
```bash
# Set environment variables
export SPRING_PROFILES_ACTIVE=dev

# Run the application
cd backend
mvn spring-boot:run
```

## 📝 Database Maintenance

### Backup Database
```bash
# Create backup
docker exec hms_postgres pg_dump -U hms_user inventory_system > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore from backup
docker exec -i hms_postgres psql -U hms_user -d inventory_system < backup_file.sql
```

### Reset Database
```bash
# Stop services
docker-compose down

# Remove volumes
docker-compose down -v

# Start fresh
docker-compose up -d postgres redis
```

### View Logs
```bash
# PostgreSQL logs
docker-compose logs -f postgres

# Redis logs
docker-compose logs -f redis
```

## 🔧 Troubleshooting

### Common Issues

#### 1. Connection Refused
```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Check container logs
docker logs hms_postgres
```

#### 2. Authentication Failed
```bash
# Verify credentials in docker-compose.yml
# Check if user exists
docker exec hms_postgres psql -U hms_user -d inventory_system -c "\du"
```

#### 3. Migration Errors
```bash
# Check migration status
mvn flyway:info

# Validate migrations
mvn flyway:validate

# Check database schema
docker exec hms_postgres psql -U hms_user -d inventory_system -c "\dt"
```

### Performance Tuning
```sql
-- Check slow queries
SELECT query, mean_time, calls, total_time
FROM pg_stat_statements
ORDER BY mean_time DESC
LIMIT 10;

-- Check table sizes
SELECT schemaname, tablename, pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) as size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

## 📚 Additional Resources

- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Flyway Documentation](https://flywaydb.org/documentation/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot Database Configuration](https://spring.io/guides/gs/accessing-data-jpa/)

## 🆘 Support

If you encounter issues during setup:

1. Check the troubleshooting section above
2. Verify all prerequisites are met
3. Check container logs for detailed error messages
4. Ensure no other services are using ports 5432 or 6379

---

**Note**: This setup creates a development environment. For production deployment, ensure proper security measures, backup strategies, and monitoring are in place.


