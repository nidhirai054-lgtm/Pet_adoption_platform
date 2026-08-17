#!/bin/bash

# Pet Adoption Platform - Stop All Services Script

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
    echo "║                Pet Adoption Platform Shutdown               ║"
    echo "║                    Stopping All Services                    ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

stop_services_by_pid() {
    log_info "Stopping services using PID files..."
    
    local services=("service-registry" "api-gateway" "auth-service" "pet-service" "shelter-service" "adoption-service" "billing-service" "frontend")
    
    for service in "${services[@]}"; do
        local pid_file="$LOGS_DIR/$service.pid"
        
        if [ -f "$pid_file" ]; then
            local pid=$(cat "$pid_file")
            
            if kill -0 "$pid" 2>/dev/null; then
                log_info "Stopping $service (PID: $pid)..."
                kill "$pid" 2>/dev/null || true
                
                # Wait for graceful shutdown
                local count=0
                while kill -0 "$pid" 2>/dev/null && [ $count -lt 10 ]; do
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

stop_services_by_port() {
    log_info "Stopping services by port..."
    
    local ports=(8761 8080 8083 8081 8082 8085 8084 3000)
    
    for port in "${ports[@]}"; do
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
    
    # Kill npm start processes
    pkill -f "npm start" 2>/dev/null || true
    
    sleep 2
}

cleanup_logs() {
    log_info "Cleaning up log files..."
    
    if [ -d "$LOGS_DIR" ]; then
        # Archive old logs
        local timestamp=$(date +"%Y%m%d_%H%M%S")
        local archive_dir="$LOGS_DIR/archive_$timestamp"
        
        if ls "$LOGS_DIR"/*.log 1> /dev/null 2>&1; then
            mkdir -p "$archive_dir"
            mv "$LOGS_DIR"/*.log "$archive_dir/" 2>/dev/null || true
            log_info "Logs archived to: $archive_dir"
        fi
        
        # Remove PID files
        rm -f "$LOGS_DIR"/*.pid 2>/dev/null || true
    fi
}

verify_shutdown() {
    log_info "Verifying all services are stopped..."
    
    local ports=(8761 8080 8083 8081 8082 8085 8084 3000)
    local running_services=0
    
    for port in "${ports[@]}"; do
        if lsof -ti:$port &>/dev/null; then
            log_warn "Port $port is still in use"
            ((running_services++))
        fi
    done
    
    if [ $running_services -eq 0 ]; then
        log_info "✅ All services stopped successfully"
    else
        log_warn "⚠️  $running_services services may still be running"
    fi
}

show_final_status() {
    echo -e "\n${GREEN}🛑 Pet Adoption Platform Shutdown Complete!${NC}\n"
    
    echo -e "${BLUE}📊 Final Status:${NC}"
    echo "• All backend services stopped"
    echo "• Frontend application stopped"
    echo "• Log files archived"
    echo "• PID files cleaned up"
    
    echo -e "\n${BLUE}🚀 To Start Again:${NC}"
    echo "• Run: ./start-all.sh"
    
    echo -e "\n${BLUE}📁 Logs Location:${NC}"
    echo "• Archived logs: $LOGS_DIR/archive_*/"
}

main() {
    print_banner
    
    cd "$PROJECT_ROOT"
    
    stop_services_by_pid
    stop_services_by_port
    stop_maven_processes
    cleanup_logs
    verify_shutdown
    show_final_status
    
    log_info "🛑 Shutdown complete!"
}

# Handle script interruption
trap 'log_warn "Stop script interrupted."; exit 1' INT TERM

# Run main function
main "$@"