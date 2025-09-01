# 🚀 Quick Start Guide - Inventory Stock Management System

This guide will help you get the application running quickly with automatic database setup.

## 📋 Prerequisites

- **Java 17+** installed and configured
- **Maven 3.6+** installed and configured
- **PostgreSQL 15+** running locally or via Docker
- **Node.js 18+** (for frontend development)

## 🗄️ Database Setup Options

### Option 1: Automatic Setup (Recommended)

The application is configured to automatically set up the database when you run it. Just ensure PostgreSQL is running and the database exists.

### Option 2: Manual Setup via pgAdmin 4

If you prefer manual setup, follow the detailed guide in `DATABASE_SETUP.md`.

## 🚀 Quick Start

### Step 1: Start PostgreSQL

#### Using Docker (Easiest):
```bash
# Start PostgreSQL and Redis
docker-compose up -d postgres redis

# Check if services are running
docker-compose ps
```

#### Using Local PostgreSQL:
- Ensure PostgreSQL is running on port 5432
- Create database `inventory_system`
- Create user `hms_user` with password `hms_password`

### Step 2: Run the Application

#### Windows:
```bash
# Double-click the file or run in command prompt
start-app.bat
```

#### Linux/Mac:
```bash
# Make script executable (first time only)
chmod +x start-app.sh

# Run the startup script
./start-app.sh
```

#### Manual Command:
```bash
cd backend
mvn spring-boot:run
```

## 🔧 What Happens Automatically

When you run the application:

1. **Spring Boot starts** and connects to PostgreSQL
2. **Flyway migrations run** automatically:
   - Creates all database tables
   - Inserts sample data
   - Sets up reporting views
3. **Application becomes ready** with full database schema
4. **REST API starts** on `http://localhost:8080/api`

## 📊 Database Schema Created

The application automatically creates:

- **Core Tables**: `tenants`, `users`, `roles`, `permissions`
- **Master Data**: `products`, `categories`, `brands`, `suppliers`, `customers`
- **Inventory**: `stock_items`, `stock_movements`, `warehouses`
- **Transactions**: `purchase_orders`, `sales_orders`, `goods_receipt_notes`
- **Reporting**: Materialized views for analytics

## 🌱 Sample Data Included

- **Default Tenant**: HMS_MAIN
- **Admin User**: `admin@hms.com` / `admin123`
- **Sample Products**: Surgical masks, gloves, pharmaceuticals, instruments
- **Sample Warehouses**: Main hospital warehouse, pharmacy storage
- **Sample Suppliers**: MediCorp, PharmaTech, SurgicalPro

## 🔍 Verify Setup

### Check Application Health:
```bash
curl http://localhost:8080/api/actuator/health
```

### Check Database Tables:
```bash
# Connect to PostgreSQL
psql -h localhost -U hms_user -d inventory_system

# List tables
\dt

# Check sample data
SELECT * FROM products LIMIT 5;
```

### Access Swagger UI:
Open `http://localhost:8080/api/swagger-ui.html` in your browser

## 🛠️ Configuration Files

- **`env.local`** - Environment variables
- **`application-dev.yml`** - Development profile configuration
- **`start-app.bat`** / **`start-app.sh`** - Startup scripts

## 🔧 Environment Variables

Key variables you can customize:

```bash
POSTGRES_DB=inventory_system
POSTGRES_USER=hms_user
POSTGRES_PASSWORD=hms_password
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
SPRING_PROFILES_ACTIVE=dev
```

## 🚨 Troubleshooting

### Common Issues:

#### 1. Connection Refused
```bash
# Check if PostgreSQL is running
docker ps | grep postgres
# or
pg_ctl status
```

#### 2. Authentication Failed
```bash
# Verify user exists and has permissions
psql -h localhost -U postgres -c "\du"
```

#### 3. Database Doesn't Exist
```bash
# Create database
createdb -h localhost -U postgres inventory_system
```

#### 4. Migration Errors
```bash
# Check migration status
cd backend
mvn flyway:info
```

### Reset Database:
```bash
# Stop application
docker-compose down

# Remove volumes (Docker)
docker-compose down -v

# Start fresh
docker-compose up -d postgres
```

## 📚 Next Steps

After successful setup:

1. **Explore the API** via Swagger UI
2. **Test endpoints** with sample data
3. **Start frontend development** (see `FRONTEND_INTEGRATION_SUMMARY.md`)
4. **Customize configuration** for your needs

## 🆘 Getting Help

- Check the **troubleshooting section** above
- Review **detailed documentation** in project files
- Check **application logs** in `logs/` directory
- Verify **PostgreSQL logs** for database issues

## 🎯 Success Indicators

Your setup is successful when:

✅ Application starts without errors  
✅ Database tables are created  
✅ Sample data is inserted  
✅ API responds on `http://localhost:8080/api`  
✅ Health endpoint shows `UP` status  
✅ Swagger UI is accessible  

---

**Happy coding! 🚀**

The application is now configured to automatically handle database setup when you run it. Just ensure PostgreSQL is running and execute the startup script!

