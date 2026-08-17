#!/bin/bash

# Pet Adoption Platform - Stop Backend Services Script

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

PROJECT_ROOT="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
LOGS_DIR="$PROJECT_ROOT/logs"

log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_banner() {
    echo -e "${RED}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║              Pet Adoption Platform Backend                  ║"
    echo "║                Stopping All Microservices                   ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

stop_backend_services_by_pid() {
    log_info "Stopping backend services using PID files..."
    
    local services=("service-registry" "api-gateway" "auth-service" "pet-service" "shelter-service" "adoption-service" "billing-service")
    
    for service in "${services[@]}"; do
        local pid_file="$LOGS_DIR/$service.pid"
        
        if [ -f "$pid_file" ]; then
            local pid=$(cat "$pid_file")
            
            if kill -0 "$pid" 2>/dev/null; then
                log_info "Stopping $service (PID: $pid)..."
                kill "$pid" 2>/dev/null || true
                
                # Wait for graceful shutdown
                local count=0
                while kill -0 "$pid" 2>/dev/null && [ $count -lt 15 ]; do
                    sleep 1
                    ((count++))
                done
                
                # Force kill if still running
                if kill -0 "$pid" 2>/dev/null; then
                    log_warn "Force killing $service..."
                    kill -9 "$pid" 2>/dev/null || true
                fi
                
                log_info "✅ $service stopped"
            else
                log_info "$service was not running"
            fi
            
            # Remove PID file
            rm -f "$pid_file"
        fi
    done
}

stop_backend_services_by_port() {
    log_info "Stopping backend services by port..."
    
    local backend_ports=(8761 8080 8083 8081 8082 8085 8084)
    
    for port in "${backend_ports[@]}"; do
        local pids=$(lsof -ti:$port 2>/dev/null || true)
        
        if [ -n "$pids" ]; then
            log_info "Killing processes on port $port..."
            echo "$pids" | xargs kill -9 2>/dev/null || true
        fi
    done
}

stop_maven_processes() {
    log_info "Stopping Maven Spring Boot processes..."
    
    # Kill all spring-boot:run processes
    pkill -f "spring-boot:run" 2>/dev/null || true
    
    sleep 3
}

verify_backend_shutdown() {
    log_info "Verifying backend services are stopped..."
    
    local backend_ports=(8761 8080 8083 8081 8082 8085 8084)
    local running_services=0
    
    for port in "${backend_ports[@]}"; do
        if lsof -ti:$port &>/dev/null; then
            log_warn "Port $port is still in use"
            ((running_services++))
        fi
    done
    
    if [ $running_services -eq 0 ]; then
        log_info "✅ All backend services stopped successfully"
    else
        log_warn "⚠️  $running_services backend services may still be running"
    fi
}

show_backend_stop_status() {
    echo -e "\n${GREEN}🛑 Backend Services Stopped!${NC}\n"
    
    echo -e "${BLUE}📊 Backend Status:${NC}"
    echo "• Service Registry (8761): Stopped"
    echo "• API Gateway (8080): Stopped"
    echo "• Auth Service (8083): Stopped"
    echo "• Pet Service (8081): Stopped"
    echo "• Shelter Service (8082): Stopped"
    echo "• Adoption Service (8085): Stopped"
    echo "• Billing Service (8084): Stopped"
    
    echo -e "\n${BLUE}🚀 To Restart Backend:${NC}"
    echo "• Run: ./start-backend.sh"
    
    echo -e "\n${BLUE}📁 Logs Preserved:${NC}"
    echo "• Backend logs: $LOGS_DIR/*.log"
    echo "• View logs: tail -f $LOGS_DIR/service-name.log"
}

main() {
    print_banner
    
    cd "$PROJECT_ROOT"
    
    stop_backend_services_by_pid
    stop_backend_services_by_port
    stop_maven_processes
    verify_backend_shutdown
    show_backend_stop_status
    
    log_info "🛑 Backend shutdown complete!"
}

# Handle script interruption
trap 'log_warn "Backend stop script interrupted."; exit 1' INT TERM

# Run main function
main "$@"