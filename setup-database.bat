@echo off
REM =============================================================================
REM HMS Database Setup Script for Windows
REM =============================================================================

setlocal enabledelayedexpansion

echo 🏥 Hospital Management System - Database Setup
echo ==============================================
echo.

REM Check if Docker is running
echo [INFO] Checking Docker status...
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker is not running. Please start Docker and try again.
    pause
    exit /b 1
)
echo [SUCCESS] Docker is running
echo.

REM Check if Docker Compose is available
echo [INFO] Checking Docker Compose availability...
docker-compose --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Docker Compose is not available. Please install Docker Compose and try again.
    pause
    exit /b 1
)
echo [SUCCESS] Docker Compose is available
echo.

REM Start the database services
echo [INFO] Starting database services...
if exist "docker-compose.yml" (
    docker-compose up -d postgres redis
    if %errorlevel% equ 0 (
        echo [SUCCESS] Database services started
    ) else (
        echo [ERROR] Failed to start database services
        pause
        exit /b 1
    )
) else (
    echo [ERROR] docker-compose.yml not found in current directory
    pause
    exit /b 1
)
echo.

REM Wait for database to be ready
echo [INFO] Waiting for PostgreSQL to be ready...
set /a attempts=0
set /a max_attempts=30

:wait_loop
set /a attempts+=1
docker exec hms_postgres pg_isready -U hms_user -d inventory_system >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] PostgreSQL is ready
    goto :connection_test
)

if %attempts% geq %max_attempts% (
    echo [ERROR] PostgreSQL failed to start within expected time
    pause
    exit /b 1
)

echo [INFO] Attempt %attempts%/%max_attempts% - PostgreSQL not ready yet, waiting...
timeout /t 2 /nobreak >nul
goto :wait_loop

:connection_test
REM Test database connection
echo [INFO] Testing database connection...
docker exec hms_postgres psql -U hms_user -d inventory_system -c "SELECT version();" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Database connection successful
) else (
    echo [ERROR] Database connection failed
    pause
    exit /b 1
)
echo.

REM Show database status
echo [INFO] Database Status:
echo ==================
echo.

echo Running containers:
docker ps --filter "name=hms_" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
echo.

echo Database connection details:
echo Host: localhost
echo Port: 5432
echo Database: inventory_system
echo Username: hms_user
echo Password: hms_password
echo.

echo Available databases:
docker exec hms_postgres psql -U hms_user -d inventory_system -c "\l" 2>nul || echo Could not list databases
echo.

REM Migration instructions
if exist "backend" (
    echo [INFO] Backend directory found. You can run migrations with:
    echo cd backend ^&^& mvn flyway:migrate
    echo.
    echo [WARNING] Make sure to set environment variables:
    echo set POSTGRES_HOST=localhost
    echo set POSTGRES_PORT=5432
    echo set POSTGRES_DB=inventory_system
    echo set POSTGRES_USER=hms_user
    echo set POSTGRES_PASSWORD=hms_password
) else (
    echo [WARNING] Backend directory not found. Migrations will need to be run manually.
)
echo.

echo [SUCCESS] HMS Database setup completed successfully!
echo.
echo Next steps:
echo 1. The database is ready with initial data
echo 2. Default admin user: admin@hms.com / admin123
echo 3. Run your Spring Boot application to connect to the database
echo 4. Access the database at localhost:5432
echo.
echo To stop services: docker-compose down
echo To view logs: docker-compose logs -f postgres
echo.

pause


