@echo off
echo =============================================================================
echo INVENTORY STOCK MANAGEMENT SYSTEM - STARTUP SCRIPT
echo =============================================================================

REM Set environment variables for the current session
set POSTGRES_DB=inventory_system
set POSTGRES_USER=hms_user
set POSTGRES_PASSWORD=hms_password
set POSTGRES_HOST=localhost
set POSTGRES_PORT=5432
set SPRING_PROFILES_ACTIVE=dev

echo.
echo Environment variables set:
echo POSTGRES_DB=%POSTGRES_DB%
echo POSTGRES_USER=%POSTGRES_USER%
echo POSTGRES_HOST=%POSTGRES_HOST%
echo POSTGRES_PORT=%POSTGRES_PORT%
echo SPRING_PROFILES_ACTIVE=%SPRING_PROFILES_ACTIVE%
echo.

REM Check if PostgreSQL is running
echo Checking PostgreSQL connection...
echo.

REM Try to connect to PostgreSQL
psql -h %POSTGRES_HOST% -U %POSTGRES_USER% -d %POSTGRES_DB% -c "SELECT version();" >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Cannot connect to PostgreSQL!
    echo.
    echo Please ensure:
    echo 1. PostgreSQL is running on port %POSTGRES_PORT%
    echo 2. Database '%POSTGRES_DB%' exists
    echo 3. User '%POSTGRES_USER%' has proper permissions
    echo.
    echo You can also use Docker:
    echo docker-compose up -d postgres
    echo.
    pause
    exit /b 1
)

echo PostgreSQL connection successful!
echo.

REM Navigate to backend directory
cd backend

echo Starting Spring Boot application...
echo.
echo The application will:
echo 1. Connect to PostgreSQL database
echo 2. Run Flyway migrations automatically
echo 3. Create all database tables and sample data
echo 4. Start the REST API server
echo.
echo Press Ctrl+C to stop the application
echo.

REM Start the Spring Boot application
mvn spring-boot:run

pause

