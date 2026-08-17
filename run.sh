#!/bin/bash

PROJECT_DIR="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
export MAVEN_OPTS="-Xmx512m -Xms256m"

start_service() {
    local name=$1
    local dir=$2
    echo "Starting $name..."
    cd "$dir"
    mvn spring-boot:run > "$PROJECT_DIR/logs/$name.log" 2>&1 &
    echo $! > "$PROJECT_DIR/logs/$name.pid"

    # Wait until "Started" appears in log
    for i in {1..60}; do
        sleep 2
        if grep -q "Started" "$PROJECT_DIR/logs/$name.log" 2>/dev/null; then
            echo "$name is UP ✅"
            return 0
        fi
        if grep -q "APPLICATION FAILED" "$PROJECT_DIR/logs/$name.log" 2>/dev/null; then
            echo "$name FAILED TO START ❌ — check logs/$name.log"
            return 1
        fi
    done
    echo "$name timed out ⚠️"
}

stop_all() {
    echo "Stopping all services..."
    for pid_file in "$PROJECT_DIR/logs/"*.pid; do
        pid=$(cat "$pid_file")
        kill "$pid" 2>/dev/null && echo "Stopped PID $pid"
        rm -f "$pid_file"
    done
    echo "All services stopped."
}

mkdir -p "$PROJECT_DIR/logs"

case "$1" in
    stop)
        stop_all
        ;;
    restart)
        stop_all
        sleep 2
        for port in 8761 8080 8081 8082 8083 8084 8085 8086; do
            lsof -ti:$port | xargs kill -9 2>/dev/null
        done
        sleep 1
        ;;
    *)
        echo "==============================="
        echo " Pet Adoption Platform Startup"
        echo "==============================="
        # Kill any processes already on these ports
        for port in 8761 8080 8081 8082 8083 8084 8085 8086; do
            lsof -ti:$port | xargs kill -9 2>/dev/null
        done
        sleep 1
        start_service "service-registry"  "$PROJECT_DIR/service-registry"  || exit 1
        start_service "auth-service"      "$PROJECT_DIR/auth-service"      || exit 1
        start_service "shelter-service"   "$PROJECT_DIR/shelter-service"   || exit 1
        start_service "pet-service"       "$PROJECT_DIR/pet-service"       || exit 1
        start_service "adoption-service"  "$PROJECT_DIR/adoption-service"  || exit 1
        start_service "billing-service"   "$PROJECT_DIR/billing-service"   || exit 1
        start_service "notification-service" "$PROJECT_DIR/notification-service" || exit 1
        start_service "api-gateway"       "$PROJECT_DIR/api-gateway"       || exit 1
        echo ""
        echo "==============================="
        echo " All services are running! ✅"
        echo " Eureka Dashboard: http://localhost:8761"
        echo " API Gateway:      http://localhost:8080"
        echo " Auth Service:     http://localhost:8081"
        echo " Shelter Service:  http://localhost:8082"
        echo " Pet Service:      http://localhost:8083"
        echo " Billing Service:  http://localhost:8084"
        echo " Adoption Service: http://localhost:8085"
        echo " Notification Service: http://localhost:8086"
        echo " Frontend:         http://localhost:5173"
        echo "==============================="
        echo ""
        echo "Starting frontend..."
        cd "$PROJECT_DIR/frontend" && npm run dev &
        echo "To stop all services run: ./run.sh stop"
        ;;
esac
