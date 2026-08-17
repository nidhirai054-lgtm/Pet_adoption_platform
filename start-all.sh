#!/bin/bash

# Pet Adoption Platform - Complete Startup Script
# This script starts all backend services and frontend

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_ROOT="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
LOGS_DIR="$PROJECT_ROOT/logs"

# Service configuration (name:port:startup_delay)
declare -A SERVICES=(
    ["service-registry"]="8761:0"
    ["auth-service"]="8083:15"
    ["pet-service"]="8081:10"
    ["shelter-service"]="8082:10"
    ["adoption-service"]="8085:10"
    ["billing-service"]="8084:10"
    ["api-gateway"]="8080:30"
)

# Functions
print_banner() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║                Pet Adoption Platform Startup                ║"
    echo "║                     All Services Launcher                   ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_prerequisites() {
    log_info "Checking prerequisites..."
    
    # Check Java
    if ! command -v java &> /dev/null; then
        log_error "Java not found. Please install Java 21."
        exit 1
    fi
    
    # Check Maven
    if ! command -v mvn &> /dev/null; then
        log_error "Maven not found. Please install Maven."
        exit 1
    fi
    
    # Check MySQL
    if ! command -v mysql &> /dev/null; then
        log_error "MySQL not found. Please install MySQL."
        exit 1
    fi
    
    # Check Node.js (for frontend)
    if ! command -v node &> /dev/null; then
        log_error "Node.js not found. Please install Node.js."
        exit 1
    fi
    
    log_info "✅ All prerequisites found"
}

check_mysql() {
    log_info "Checking MySQL connection..."
    
    if mysql -uroot -proot123 -e "SELECT 1;" &> /dev/null; then
        log_info "✅ MySQL is running and accessible"
    else
        log_warn "MySQL connection failed. Attempting to start MySQL..."
        
        # Try to start MySQL
        if command -v brew &> /dev/null; then
            brew services start mysql
        elif command -v systemctl &> /dev/null; then
            sudo systemctl start mysql
        else
            log_error "Could not start MySQL. Please start it manually."
            exit 1
        fi
        
        sleep 5
        
        # Check again
        if mysql -uroot -proot123 -e "SELECT 1;" &> /dev/null; then
            log_info "✅ MySQL started successfully"
        else
            log_error "Failed to start MySQL. Please check your MySQL installation."
            exit 1
        fi
    fi
}

create_logs_directory() {
    if [ ! -d "$LOGS_DIR" ]; then
        mkdir -p "$LOGS_DIR"
        log_info "Created logs directory: $LOGS_DIR"
    fi
}

kill_existing_processes() {
    log_info "Checking for existing processes..."
    
    for service in "${!SERVICES[@]}"; do
        IFS=':' read -r port delay <<< "${SERVICES[$service]}"
        
        # Check if port is in use
        if lsof -ti:$port &> /dev/null; then
            log_warn "Port $port is in use. Killing existing process..."
            lsof -ti:$port | xargs kill -9 2>/dev/null || true
            sleep 2
        fi
    done
    
    # Kill any existing Maven processes for our services
    pkill -f "spring-boot:run" 2>/dev/null || true
    sleep 3
    
    log_info "✅ Cleaned up existing processes"
}

start_service() {
    local service_name=$1
    local port=$2
    local delay=$3
    
    log_info "Starting $service_name on port $port..."
    
    cd "$PROJECT_ROOT/$service_name"
    
    # Start service in background
    nohup mvn spring-boot:run > "$LOGS_DIR/$service_name.log" 2>&1 &
    local pid=$!
    
    # Save PID for later cleanup
    echo $pid > "$LOGS_DIR/$service_name.pid"
    
    log_info "✅ $service_name started (PID: $pid)"
    
    # Wait for startup delay
    if [ $delay -gt 0 ]; then
        log_info "Waiting ${delay}s for $service_name to initialize..."
        sleep $delay
    fi
}

wait_for_service() {
    local service_name=$1
    local port=$2
    local max_attempts=30
    local attempt=1
    
    log_info "Waiting for $service_name to be ready..."
    
    while [ $attempt -le $max_attempts ]; do
        if curl -s "http://localhost:$port/actuator/health" &> /dev/null || \
           curl -s "http://localhost:$port/health" &> /dev/null; then
            log_info "✅ $service_name is ready!"
            return 0
        fi
        
        echo -n "."
        sleep 2
        ((attempt++))
    done
    
    log_error "❌ $service_name failed to start within timeout"
    return 1
}

start_backend_services() {
    log_info "Starting backend services..."
    
    # Start services in order
    local service_order=("service-registry" "auth-service" "pet-service" "shelter-service" "adoption-service" "billing-service" "api-gateway")
    
    for service in "${service_order[@]}"; do
        IFS=':' read -r port delay <<< "${SERVICES[$service]}"
        start_service "$service" "$port" "$delay"
    done
    
    log_info "All backend services started. Waiting for readiness..."
    
    # Wait for all services to be ready
    for service in "${service_order[@]}"; do
        IFS=':' read -r port delay <<< "${SERVICES[$service]}"
        wait_for_service "$service" "$port"
    done
}

start_frontend() {
    log_info "Starting frontend..."
    
    cd "$PROJECT_ROOT/frontend"
    
    # Install dependencies if node_modules doesn't exist
    if [ ! -d "node_modules" ]; then
        log_info "Installing frontend dependencies..."
        npm install
    fi
    
    # Start frontend in background
    nohup npm start > "$LOGS_DIR/frontend.log" 2>&1 &
    local pid=$!
    
    echo $pid > "$LOGS_DIR/frontend.pid"
    log_info "✅ Frontend started (PID: $pid)"
    
    # Wait for frontend to be ready
    log_info "Waiting for frontend to be ready..."
    local attempt=1
    while [ $attempt -le 30 ]; do
        if curl -s "http://localhost:3000" &> /dev/null; then
            log_info "✅ Frontend is ready!"
            break
        fi
        echo -n "."
        sleep 2
        ((attempt++))
    done
}

check_service_registry() {
    log_info "Checking service registration..."
    
    sleep 10  # Give services time to register
    
    local registered_services=$(curl -s "http://localhost:8761/eureka/apps" | grep -o "<name>[^<]*</name>" | wc -l)
    
    if [ "$registered_services" -ge 6 ]; then
        log_info "✅ All services registered with Eureka ($registered_services services)"
    else
        log_warn "⚠️  Only $registered_services services registered. Some services may still be starting."
    fi
}

show_status() {
    echo -e "\n${GREEN}🎉 Pet Adoption Platform Started Successfully!${NC}\n"
    
    echo -e "${BLUE}📊 Service Status:${NC}"
    echo "┌─────────────────────┬──────┬─────────────────────────────────┐"
    echo "│ Service             │ Port │ URL                             │"
    echo "├─────────────────────┼──────┼─────────────────────────────────┤"
    echo "│ Service Registry    │ 8761 │ http://localhost:8761           │"
    echo "│ API Gateway         │ 8080 │ http://localhost:8080           │"
    echo "│ Auth Service        │ 8083 │ http://localhost:8083           │"
    echo "│ Pet Service         │ 8081 │ http://localhost:8081           │"
    echo "│ Shelter Service     │ 8082 │ http://localhost:8082           │"
    echo "│ Adoption Service    │ 8085 │ http://localhost:8085           │"
    echo "│ Billing Service     │ 8084 │ http://localhost:8084           │"
    echo "│ Frontend            │ 3000 │ http://localhost:3000           │"
    echo "└─────────────────────┴──────┴─────────────────────────────────┘"
    
    echo -e "\n${BLUE}🔗 Quick Links:${NC}"
    echo "• Frontend Application: http://localhost:3000"
    echo "• Eureka Dashboard: http://localhost:8761"
    echo "• API Gateway: http://localhost:8080/api"
    echo "• Swagger UI (Pet Service): http://localhost:8081/swagger-ui.html"
    echo "• Swagger UI (Billing Service): http://localhost:8084/swagger-ui.html"
    
    echo -e "\n${BLUE}📁 Logs Location:${NC}"
    echo "• All service logs: $LOGS_DIR/"
    echo "• View logs: tail -f $LOGS_DIR/service-name.log"
    
    echo -e "\n${BLUE}🛑 To Stop All Services:${NC}"
    echo "• Run: ./stop-all.sh"
    echo "• Or manually: pkill -f spring-boot:run && pkill -f 'npm start'"
}

# Main execution
main() {
    print_banner
    
    # Change to project root
    cd "$PROJECT_ROOT"
    
    # Run all checks and startup
    check_prerequisites
    check_mysql
    create_logs_directory
    kill_existing_processes
    start_backend_services
    start_frontend
    check_service_registry
    show_status
    
    log_info "🚀 Startup complete! All services are running."
}

# Handle script interruption
trap 'log_error "Script interrupted. You may need to run ./stop-all.sh to clean up."; exit 1' INT TERM

# Run main function
main "$@"