#!/bin/bash

echo "============================================================================="
echo "INVENTORY STOCK MANAGEMENT SYSTEM - STARTUP SCRIPT"
echo "============================================================================="

# Set environment variables for the current session
export POSTGRES_DB=inventory_system
export POSTGRES_USER=hms_user
export POSTGRES_PASSWORD=hms_password
export POSTGRES_HOST=localhost
export POSTGRES_PORT=5432
export SPRING_PROFILES_ACTIVE=dev

echo ""
echo "Environment variables set:"
echo "POSTGRES_DB=$POSTGRES_DB"
echo "POSTGRES_USER=$POSTGRES_USER"
echo "POSTGRES_HOST=$POSTGRES_HOST"
echo "POSTGRES_PORT=$POSTGRES_PORT"
echo "SPRING_PROFILES_ACTIVE=$SPRING_PROFILES_ACTIVE"
echo ""

# Check if PostgreSQL is running
echo "Checking PostgreSQL connection..."
echo ""

# Try to connect to PostgreSQL
if ! psql -h "$POSTGRES_HOST" -U "$POSTGRES_USER" -d "$POSTGRES_DB" -c "SELECT version();" >/dev/null 2>&1; then
    echo "ERROR: Cannot connect to PostgreSQL!"
    echo ""
    echo "Please ensure:"
    echo "1. PostgreSQL is running on port $POSTGRES_PORT"
    echo "2. Database '$POSTGRES_DB' exists"
    echo "3. User '$POSTGRES_USER' has proper permissions"
    echo ""
    echo "You can also use Docker:"
    echo "docker-compose up -d postgres"
    echo ""
    read -p "Press Enter to continue..."
    exit 1
fi

echo "PostgreSQL connection successful!"
echo ""

# Navigate to backend directory
cd backend

echo "Starting Spring Boot application..."
echo ""
echo "The application will:"
echo "1. Connect to PostgreSQL database"
echo "2. Run Flyway migrations automatically"
echo "3. Create all database tables and sample data"
echo "4. Start the REST API server"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Start the Spring Boot application
mvn spring-boot:run

