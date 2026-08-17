#!/bin/bash

# Pet Adoption Platform - Stop Frontend Script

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
    echo "║              Pet Adoption Platform Frontend                 ║"
    echo "║                Stopping React Application                    ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
}

stop_frontend_by_pid() {
    log_info "Stopping frontend using PID file..."
    
    local pid_file="$LOGS_DIR/frontend.pid"
    
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        
        if kill -0 "$pid" 2>/dev/null; then
            log_info "Stopping frontend (PID: $pid)..."
            kill "$pid" 2>/dev/null || true
            
            # Wait for graceful shutdown
            local count=0
            while kill -0 "$pid" 2>/dev/null && [ $count -lt 10 ]; do
                sleep 1
                ((count++))
            done
            
            # Force kill if still running
            if kill -0 "$pid" 2>/dev/null; then
                log_warn "Force killing frontend..."
                kill -9 "$pid" 2>/dev/null || true
            fi
            
            log_info "✅ Frontend stopped"
        else
            log_info "Frontend was not running"
        fi
        
        # Remove PID file
        rm -f "$pid_file"
    else
        log_info "No frontend PID file found"
    fi
}

stop_frontend_by_port() {
    log_info "Stopping processes on port 3000..."
    
    local pids=$(lsof -ti:3000 2>/dev/null || true)
    
    if [ -n "$pids" ]; then
        log_info "Killing processes on port 3000..."
        echo "$pids" | xargs kill -9 2>/dev/null || true
    fi
}

stop_npm_processes() {
    log_info "Stopping npm and React processes..."
    
    # Kill npm start processes
    pkill -f "npm start" 2>/dev/null || true
    
    # Kill react-scripts processes
    pkill -f "react-scripts start" 2>/dev/null || true
    
    # Kill any node processes running on port 3000
    pkill -f "node.*3000" 2>/dev/null || true
    
    sleep 2
}

verify_frontend_shutdown() {
    log_info "Verifying frontend is stopped..."
    
    if lsof -ti:3000 &>/dev/null; then
        log_warn "⚠️  Port 3000 is still in use"
        return 1
    else
        log_info "✅ Frontend stopped successfully"
        return 0
    fi
}

show_frontend_stop_status() {
    echo -e "\n${GREEN}🛑 Frontend Stopped!${NC}\n"
    
    echo -e "${BLUE}📊 Frontend Status:${NC}"
    echo "• React Development Server (3000): Stopped"
    echo "• npm processes: Stopped"
    echo "• Node.js processes: Stopped"
    
    echo -e "\n${BLUE}🚀 To Restart Frontend:${NC}"
    echo "• Run: ./start-frontend.sh"
    
    echo -e "\n${BLUE}📁 Logs Preserved:${NC}"
    echo "• Frontend logs: $LOGS_DIR/frontend.log"
    echo "• View logs: tail -f $LOGS_DIR/frontend.log"
    
    echo -e "\n${BLUE}🔗 Backend Status:${NC}"
    if curl -s "http://localhost:8080/actuator/health" &> /dev/null; then
        echo "• Backend services: ✅ Still running"
        echo "• API Gateway: http://localhost:8080"
    else
        echo "• Backend services: ❌ Not running"
        echo "• Start backend: ./start-backend.sh"
    fi
}

main() {
    print_banner
    
    cd "$PROJECT_ROOT"
    
    stop_frontend_by_pid
    stop_frontend_by_port
    stop_npm_processes
    verify_frontend_shutdown
    show_frontend_stop_status
    
    log_info "🛑 Frontend shutdown complete!"
}

# Handle script interruption
trap 'log_warn "Frontend stop script interrupted."; exit 1' INT TERM

# Run main function
main "$@"