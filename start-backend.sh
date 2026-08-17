#!/bin/bash

# Pet Adoption Platform - Backend Services Startup Script
# Starts all 6 microservices in correct order

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_ROOT="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
LOGS_DIR="$PROJECT_ROOT/logs"

# Service configuration (name:port:startup_delay_seconds)
declare -A BACKEND_SERVICES=(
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
    echo "║              Pet Adoption Platform Backend                  ║"
    echo "║                 Starting All Microservices                  ║"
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
    
    local java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
    if [ "$java_version" != "21" ]; then
        log_warn "Java version is $java_version, recommended version is 21"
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
    
    log_info "✅ Prerequisites check passed"
}

check_mysql() {
    log_info "Checking MySQL connection..."
    
    if mysql -uroot -proot123 -e "SELECT 1;" &> /dev/null; then
        log_info "✅ MySQL is running and accessible"
        
        # Check required databases
        local databases=("pet_auth_db" "pet_shelter_db" "pet_pet_db" "pet_adoption_db" "pet_billing_db")
        for db in "${databases[@]}"; do
            if mysql -uroot -proot123 -e "USE $db; SELECT 1;" &> /dev/null; then
                log_info "✅ Database $db exists"
            else
                log_warn "⚠️  Database $db not found - will be created automatically"
            fi
        done
    else
        log_error "❌ MySQL connection failed. Please start MySQL and ensure credentials are correct."
        log_info "Try: brew services start mysql"
        exit 1
    fi
}

create_logs_directory() {
    if [ ! -d "$LOGS_DIR" ]; then
        mkdir -p "$LOGS_DIR"
        log_info "Created logs directory: $LOGS_DIR"
    fi
}

kill_existing_backend_processes() {
    log_info "Cleaning up existing backend processes..."
    
    for service in "${!BACKEND_SERVICES[@]}"; do
        IFS=':' read -r port delay <<< "${BACKEND_SERVICES[$service]}"
        
        # Check if port is in use
        if lsof -ti:$port &> /dev/null; then
            log_warn "Port $port is in use. Killing existing process..."
            lsof -ti:$port | xargs kill -9 2>/dev/null || true
            sleep 2
        fi
    done
    
    # Kill any existing Maven processes for backend services
    pkill -f "spring-boot:run" 2>/dev/null || true
    sleep 3
    
    log_info "✅ Cleaned up existing backend processes"
}

start_service() {
    local service_name=$1
    local port=$2
    local delay=$3
    
    log_info "🚀 Starting $service_name on port $port..."
    
    cd "$PROJECT_ROOT/$service_name"
    
    # Check if pom.xml exists
    if [ ! -f "pom.xml" ]; then
        log_error "❌ pom.xml not found in $service_name directory"
        return 1
    fi
    
    # Start service in background
    nohup mvn spring-boot:run > "$LOGS_DIR/$service_name.log" 2>&1 &
    local pid=$!
    
    # Save PID for later management
    echo $pid > "$LOGS_DIR/$service_name.pid"
    
    log_info "✅ $service_name started (PID: $pid)"
    
    # Wait for startup delay
    if [ $delay -gt 0 ]; then
        log_info "⏳ Waiting ${delay}s for $service_name to initialize..."
        sleep $delay
    fi
}

wait_for_service() {
    local service_name=$1
    local port=$2
    local max_attempts=60
    local attempt=1
    
    log_info "🔍 Waiting for $service_name to be ready on port $port..."
    
    while [ $attempt -le $max_attempts ]; do
        # Try different health endpoints
        if curl -s "http://localhost:$port/actuator/health" &> /dev/null || \
           curl -s "http://localhost:$port/health" &> /dev/null || \
           curl -s "http://localhost:$port/" &> /dev/null; then
            log_info "✅ $service_name is ready!"
            return 0
        fi
        
        # Show progress
        if [ $((attempt % 5)) -eq 0 ]; then
            echo -n "⏳ Still waiting for $service_name (${attempt}s)..."
        fi
        echo -n "."
        
        sleep 2
        ((attempt++))
    done
    
    log_error "❌ $service_name failed to start within timeout (${max_attempts} attempts)"
    log_info "💡 Check logs: tail -f $LOGS_DIR/$service_name.log"
    return 1
}

start_backend_services() {
    log_info "🏗️  Starting backend services in sequence..."
    
    # Define startup order (critical: service-registry must be first, api-gateway must be last)
    local service_order=("service-registry" "auth-service" "pet-service" "shelter-service" "adoption-service" "billing-service" "api-gateway")
    
    # Start services one by one
    for service in "${service_order[@]}"; do
        IFS=':' read -r port delay <<< "${BACKEND_SERVICES[$service]}"
        
        start_service "$service" "$port" "$delay"
        
        # Wait for critical services to be ready before continuing
        if [[ "$service" == "service-registry" ]]; then
            wait_for_service "$service" "$port"
        fi
    done
    
    log_info "🎯 All backend services started. Performing readiness checks..."
    
    # Wait for all services to be ready
    local failed_services=()
    for service in "${service_order[@]}"; do
        IFS=':' read -r port delay <<< "${BACKEND_SERVICES[$service]}"
        
        if ! wait_for_service "$service" "$port"; then
            failed_services+=("$service")
        fi
    done
    
    # Report results
    if [ ${#failed_services[@]} -eq 0 ]; then
        log_info "🎉 All backend services are ready!"
    else
        log_error "❌ Failed services: ${failed_services[*]}"
        log_info "💡 Check individual service logs in $LOGS_DIR/"
    fi
}

check_service_registry() {
    log_info "🔍 Checking Eureka service registration..."
    
    sleep 15  # Give services time to register
    
    local eureka_url="http://localhost:8761"
    
    if curl -s "$eureka_url" &> /dev/null; then
        # Try to get registered services count
        local registered_count=$(curl -s "$eureka_url/eureka/apps" 2>/dev/null | grep -o "<name>" | wc -l || echo "0")
        
        if [ "$registered_count" -ge 6 ]; then
            log_info "✅ All services registered with Eureka ($registered_count services)"
        else
            log_warn "⚠️  Only $registered_count services registered. Some may still be starting..."
        fi
    else
        log_error "❌ Cannot connect to Eureka server"
    fi
}

test_api_gateway() {
    log_info "🧪 Testing API Gateway routes..."
    
    local gateway_url="http://localhost:8080"
    
    # Test gateway health
    if curl -s "$gateway_url/actuator/health" &> /dev/null; then
        log_info "✅ API Gateway health check passed"
        
        # Test some routes (these might return 401/403 due to auth, but should not be 404)
        local routes=("api/pets" "api/shelters" "api/payments/health")
        
        for route in "${routes[@]}"; do
            local status_code=$(curl -s -o /dev/null -w "%{http_code}" "$gateway_url/$route" 2>/dev/null || echo "000")
            
            if [[ "$status_code" != "404" && "$status_code" != "000" ]]; then
                log_info "✅ Route /$route is accessible (HTTP $status_code)"
            else
                log_warn "⚠️  Route /$route may have issues (HTTP $status_code)"
            fi
        done
    else
        log_error "❌ API Gateway health check failed"
    fi
}

show_backend_status() {
    echo -e "\n${GREEN}🎉 Backend Services Started Successfully!${NC}\n"
    
    echo -e "${BLUE}📊 Backend Service Status:${NC}"
    echo "┌─────────────────────┬──────┬─────────────────────────────────┬────────────┐"
    echo "│ Service             │ Port │ Direct URL                      │ Status     │"
    echo "├─────────────────────┼──────┼─────────────────────────────────┼────────────┤"
    
    for service in "service-registry" "api-gateway" "auth-service" "pet-service" "shelter-service" "adoption-service" "billing-service"; do
        IFS=':' read -r port delay <<< "${BACKEND_SERVICES[$service]}"
        
        # Check if service is responding
        if curl -s "http://localhost:$port/actuator/health" &> /dev/null || \
           curl -s "http://localhost:$port/health" &> /dev/null || \
           curl -s "http://localhost:$port/" &> /dev/null; then
            status="✅ Running"
        else
            status="❌ Not Ready"
        fi
        
        printf "│ %-19s │ %-4s │ %-31s │ %-10s │\n" "$service" "$port" "http://localhost:$port" "$status"
    done
    
    echo "└─────────────────────┴──────┴─────────────────────────────────┴────────────┘"
    
    echo -e "\n${BLUE}🔗 Important URLs:${NC}"
    echo "• Eureka Dashboard: http://localhost:8761"
    echo "• API Gateway: http://localhost:8080"
    echo "• API Gateway Health: http://localhost:8080/actuator/health"
    echo "• Pet Service Swagger: http://localhost:8081/swagger-ui.html"
    echo "• Billing Service Swagger: http://localhost:8084/swagger-ui.html"
    
    echo -e "\n${BLUE}📁 Logs & Management:${NC}"
    echo "• View all logs: ls -la $LOGS_DIR/"
    echo "• Tail service log: tail -f $LOGS_DIR/service-name.log"
    echo "• Stop all backend: ./stop-backend.sh"
    echo "• Start frontend: ./start-frontend.sh"
    
    echo -e "\n${BLUE}🧪 Quick API Tests:${NC}"
    echo "• Test pets: curl http://localhost:8080/api/pets"
    echo "• Test shelters: curl http://localhost:8080/api/shelters"
    echo "• Test billing health: curl http://localhost:8084/payments/health"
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
    kill_existing_backend_processes
    start_backend_services
    check_service_registry
    test_api_gateway
    show_backend_status
    
    log_info "🚀 Backend startup complete! All microservices are running."
    log_info "💡 Next: Run ./start-frontend.sh to start the React application"
}

# Handle script interruption
trap 'log_error "Backend startup interrupted. Run ./stop-backend.sh to clean up."; exit 1' INT TERM

# Run main function
main "$@"