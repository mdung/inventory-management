#!/bin/bash

# =============================================================================
# HMS Database Setup Script
# =============================================================================

set -e

echo "🏥 Hospital Management System - Database Setup"
echo "=============================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is running
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        print_error "Docker is not running. Please start Docker and try again."
        exit 1
    fi
    print_success "Docker is running"
}

# Check if Docker Compose is available
check_docker_compose() {
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose and try again."
        exit 1
    fi
    print_success "Docker Compose is available"
}

# Start the database services
start_services() {
    print_status "Starting database services..."
    
    if [ -f "docker-compose.yml" ]; then
        docker-compose up -d postgres redis
        print_success "Database services started"
    else
        print_error "docker-compose.yml not found in current directory"
        exit 1
    fi
}

# Wait for database to be ready
wait_for_database() {
    print_status "Waiting for PostgreSQL to be ready..."
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if docker exec hms_postgres pg_isready -U hms_user -d inventory_system > /dev/null 2>&1; then
            print_success "PostgreSQL is ready"
            return 0
        fi
        
        print_status "Attempt $attempt/$max_attempts - PostgreSQL not ready yet, waiting..."
        sleep 2
        attempt=$((attempt + 1))
    done
    
    print_error "PostgreSQL failed to start within expected time"
    exit 1
}

# Check database connection
test_connection() {
    print_status "Testing database connection..."
    
    if docker exec hms_postgres psql -U hms_user -d inventory_system -c "SELECT version();" > /dev/null 2>&1; then
        print_success "Database connection successful"
    else
        print_error "Database connection failed"
        exit 1
    fi
}

# Show database status
show_status() {
    print_status "Database Status:"
    echo "=================="
    
    # Show running containers
    echo "Running containers:"
    docker ps --filter "name=hms_" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
    echo ""
    
    # Show database info
    echo "Database connection details:"
    echo "Host: localhost"
    echo "Port: 5432"
    echo "Database: inventory_system"
    echo "Username: hms_user"
    echo "Password: hms_password"
    echo ""
    
    # Show available databases
    echo "Available databases:"
    docker exec hms_postgres psql -U hms_user -d inventory_system -c "\l" 2>/dev/null || echo "Could not list databases"
}

# Run Flyway migrations (if backend is available)
run_migrations() {
    if [ -d "backend" ]; then
        print_status "Backend directory found. You can run migrations with:"
        echo "cd backend && mvn flyway:migrate"
        echo ""
        print_warning "Make sure to set environment variables:"
        echo "export POSTGRES_HOST=localhost"
        echo "export POSTGRES_PORT=5432"
        echo "export POSTGRES_DB=inventory_system"
        echo "export POSTGRES_USER=hms_user"
        echo "export POSTGRES_PASSWORD=hms_password"
    else
        print_warning "Backend directory not found. Migrations will need to be run manually."
    fi
}

# Main execution
main() {
    echo ""
    print_status "Starting HMS database setup..."
    
    # Check prerequisites
    check_docker
    check_docker_compose
    
    # Start services
    start_services
    
    # Wait for database
    wait_for_database
    
    # Test connection
    test_connection
    
    # Show status
    show_status
    
    # Migration instructions
    run_migrations
    
    echo ""
    print_success "HMS Database setup completed successfully!"
    echo ""
    echo "Next steps:"
    echo "1. The database is ready with initial data"
    echo "2. Default admin user: admin@hms.com / admin123"
    echo "3. Run your Spring Boot application to connect to the database"
    echo "4. Access the database at localhost:5432"
    echo ""
    echo "To stop services: docker-compose down"
    echo "To view logs: docker-compose logs -f postgres"
}

# Run main function
main "$@"


