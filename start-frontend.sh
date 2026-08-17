#!/bin/bash

# Pet Adoption Platform - Frontend Startup Script
# Starts React development server

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_ROOT="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
FRONTEND_DIR="$PROJECT_ROOT/frontend"
LOGS_DIR="$PROJECT_ROOT/logs"

# Functions
print_banner() {
    echo -e "${BLUE}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║              Pet Adoption Platform Frontend                 ║"
    echo "║                Starting React Application                    ║"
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
    log_info "Checking frontend prerequisites..."
    
    # Check Node.js
    if ! command -v node &> /dev/null; then
        log_error "Node.js not found. Please install Node.js (version 16 or higher)."
        exit 1
    fi
    
    local node_version=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
    if [ "$node_version" -lt 16 ]; then
        log_error "Node.js version $node_version is too old. Please install version 16 or higher."
        exit 1
    fi
    
    # Check npm
    if ! command -v npm &> /dev/null; then
        log_error "npm not found. Please install npm."
        exit 1
    fi
    
    log_info "✅ Node.js $(node -v) and npm $(npm -v) found"
}

check_frontend_directory() {
    log_info "Checking frontend directory..."
    
    if [ ! -d "$FRONTEND_DIR" ]; then
        log_error "Frontend directory not found: $FRONTEND_DIR"
        exit 1
    fi
    
    cd "$FRONTEND_DIR"
    
    if [ ! -f "package.json" ]; then
        log_error "package.json not found in frontend directory"
        exit 1
    fi
    
    log_info "✅ Frontend directory structure is valid"
}

check_backend_services() {
    log_info "Checking backend services availability..."
    
    # Check if API Gateway is running
    if curl -s "http://localhost:8080/actuator/health" &> /dev/null; then
        log_info "✅ API Gateway is running"
    else
        log_warn "⚠️  API Gateway not detected. Frontend will work but API calls may fail."
        log_info "💡 Start backend services first: ./start-backend.sh"
    fi
    
    # Check Service Registry
    if curl -s "http://localhost:8761" &> /dev/null; then
        log_info "✅ Service Registry is accessible"
    else
        log_warn "⚠️  Service Registry not detected"
    fi
}

create_logs_directory() {
    if [ ! -d "$LOGS_DIR" ]; then
        mkdir -p "$LOGS_DIR"
        log_info "Created logs directory: $LOGS_DIR"
    fi
}

kill_existing_frontend() {
    log_info "Checking for existing frontend processes..."
    
    # Check if port 3000 is in use
    if lsof -ti:3000 &> /dev/null; then
        log_warn "Port 3000 is in use. Killing existing process..."
        lsof -ti:3000 | xargs kill -9 2>/dev/null || true
        sleep 3
    fi
    
    # Kill any existing npm start processes
    pkill -f "npm start" 2>/dev/null || true
    pkill -f "react-scripts start" 2>/dev/null || true
    
    log_info "✅ Cleaned up existing frontend processes"
}

install_dependencies() {
    log_info "Checking frontend dependencies..."
    
    cd "$FRONTEND_DIR"
    
    # Check if node_modules exists and is not empty
    if [ ! -d "node_modules" ] || [ -z "$(ls -A node_modules 2>/dev/null)" ]; then
        log_info "📦 Installing frontend dependencies..."
        npm install
        
        if [ $? -eq 0 ]; then
            log_info "✅ Dependencies installed successfully"
        else
            log_error "❌ Failed to install dependencies"
            exit 1
        fi
    else
        log_info "✅ Dependencies already installed"
        
        # Check if package.json is newer than node_modules
        if [ "package.json" -nt "node_modules" ]; then
            log_info "📦 package.json updated, reinstalling dependencies..."
            npm install
        fi
    fi
}

check_environment_variables() {
    log_info "Checking environment configuration..."
    
    cd "$FRONTEND_DIR"
    
    # Check for .env file
    if [ -f ".env" ]; then
        log_info "✅ .env file found"
        
        # Show relevant environment variables
        if grep -q "REACT_APP_API_URL" .env; then
            local api_url=$(grep "REACT_APP_API_URL" .env | cut -d'=' -f2)
            log_info "API URL configured: $api_url"
        fi
    else
        log_info "💡 No .env file found, using default configuration"
        
        # Create basic .env file
        cat > .env << EOF
# Pet Adoption Platform Frontend Configuration
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_ENV=development
GENERATE_SOURCEMAP=false
EOF
        log_info "✅ Created basic .env file"
    fi
}

start_frontend() {
    log_info "🚀 Starting React development server..."
    
    cd "$FRONTEND_DIR"
    
    # Start frontend in background
    nohup npm start > "$LOGS_DIR/frontend.log" 2>&1 &
    local pid=$!
    
    # Save PID for later management
    echo $pid > "$LOGS_DIR/frontend.pid"
    
    log_info "✅ Frontend started (PID: $pid)"
    log_info "📄 Logs: $LOGS_DIR/frontend.log"
}

wait_for_frontend() {
    log_info "⏳ Waiting for frontend to be ready..."
    
    local max_attempts=60
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -s "http://localhost:3000" &> /dev/null; then
            log_info "✅ Frontend is ready and accessible!"
            return 0
        fi
        
        # Show progress every 10 seconds
        if [ $((attempt % 5)) -eq 0 ]; then
            echo -n "⏳ Still starting (${attempt}s)..."
        fi
        echo -n "."
        
        sleep 2
        ((attempt++))
    done
    
    log_error "❌ Frontend failed to start within timeout"
    log_info "💡 Check logs: tail -f $LOGS_DIR/frontend.log"
    return 1
}

test_frontend_api_connection() {
    log_info "🧪 Testing frontend API connectivity..."
    
    # Wait a bit more for the app to fully load
    sleep 5
    
    # Try to access the main page and check for any obvious errors
    local response=$(curl -s "http://localhost:3000" 2>/dev/null || echo "")
    
    if [[ "$response" == *"Pet Adoption"* ]] || [[ "$response" == *"React"* ]] || [[ "$response" != "" ]]; then
        log_info "✅ Frontend is serving content"
    else
        log_warn "⚠️  Frontend may have issues loading"
    fi
    
    # Check if backend is accessible from frontend perspective
    if curl -s "http://localhost:8080/api/pets" &> /dev/null; then
        log_info "✅ Backend API is accessible from frontend"
    else
        log_warn "⚠️  Backend API may not be accessible (this is normal if not authenticated)"
    fi
}

show_frontend_status() {
    echo -e "\n${GREEN}🎉 Frontend Started Successfully!${NC}\n"
    
    echo -e "${BLUE}📊 Frontend Status:${NC}"
    echo "┌─────────────────────┬──────┬─────────────────────────────────┬────────────┐"
    echo "│ Service             │ Port │ URL                             │ Status     │"
    echo "├─────────────────────┼──────┼─────────────────────────────────┼────────────┤"
    
    # Check frontend status
    if curl -s "http://localhost:3000" &> /dev/null; then
        status="✅ Running"
    else
        status="❌ Not Ready"
    fi
    
    printf "│ %-19s │ %-4s │ %-31s │ %-10s │\n" "React Frontend" "3000" "http://localhost:3000" "$status"
    echo "└─────────────────────┴──────┴─────────────────────────────────┴────────────┘"
    
    echo -e "\n${BLUE}🔗 Frontend URLs:${NC}"
    echo "• Main Application: http://localhost:3000"
    echo "• Development Tools: Available in browser DevTools"
    
    echo -e "\n${BLUE}🔧 Development Features:${NC}"
    echo "• Hot Reload: Enabled (changes auto-refresh)"
    echo "• Source Maps: Available for debugging"
    echo "• React DevTools: Install browser extension for enhanced debugging"
    
    echo -e "\n${BLUE}📁 Logs & Management:${NC}"
    echo "• Frontend logs: tail -f $LOGS_DIR/frontend.log"
    echo "• Stop frontend: ./stop-frontend.sh"
    echo "• Restart frontend: ./stop-frontend.sh && ./start-frontend.sh"
    
    echo -e "\n${BLUE}🧪 Testing:${NC}"
    echo "• Open browser: http://localhost:3000"
    echo "• Check console: F12 → Console tab"
    echo "• Network requests: F12 → Network tab"
    
    echo -e "\n${BLUE}🔗 Backend Integration:${NC}"
    if curl -s "http://localhost:8080/actuator/health" &> /dev/null; then
        echo "• Backend Status: ✅ Connected"
        echo "• API Gateway: http://localhost:8080"
    else
        echo "• Backend Status: ❌ Not Connected"
        echo "• Start backend: ./start-backend.sh"
    fi
}

# Main execution
main() {
    print_banner
    
    # Change to project root
    cd "$PROJECT_ROOT"
    
    # Run all checks and startup
    check_prerequisites
    check_frontend_directory
    check_backend_services
    create_logs_directory
    kill_existing_frontend
    install_dependencies
    check_environment_variables
    start_frontend
    wait_for_frontend
    test_frontend_api_connection
    show_frontend_status
    
    log_info "🚀 Frontend startup complete!"
    log_info "🌐 Open your browser and navigate to: http://localhost:3000"
}

# Handle script interruption
trap 'log_error "Frontend startup interrupted. Run ./stop-frontend.sh to clean up."; exit 1' INT TERM

# Run main function
main "$@"