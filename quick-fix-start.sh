#!/bin/bash

echo "🔧 Starting Pet Adoption Platform - Fixed Port Configuration"
echo "============================================================"

PROJECT_ROOT="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
cd "$PROJECT_ROOT"

# Kill any existing processes
pkill -f spring-boot:run 2>/dev/null || true
sleep 3

echo "✅ Port Configuration:"
echo "   Service Registry: 8761"
echo "   Auth Service: 8083" 
echo "   Pet Service: 8081"
echo "   Shelter Service: 8082"
echo "   Adoption Service: 8085"
echo "   Billing Service: 8084"
echo "   API Gateway: 8080 (starts last)"
echo ""

# Start services in correct order
echo "🚀 Starting Service Registry..."
cd service-registry && nohup mvn spring-boot:run > ../logs/service-registry.log 2>&1 &
sleep 20

echo "🚀 Starting Auth Service..."
cd ../auth-service && nohup mvn spring-boot:run > ../logs/auth-service.log 2>&1 &
sleep 10

echo "🚀 Starting Pet Service..."
cd ../pet-service && nohup mvn spring-boot:run > ../logs/pet-service.log 2>&1 &
sleep 10

echo "🚀 Starting Shelter Service (port 8082)..."
cd ../shelter-service && nohup mvn spring-boot:run > ../logs/shelter-service.log 2>&1 &
sleep 10

echo "🚀 Starting Adoption Service..."
cd ../adoption-service && nohup mvn spring-boot:run > ../logs/adoption-service.log 2>&1 &
sleep 10

echo "🚀 Starting Billing Service (port 8084)..."
cd ../billing-service && nohup mvn spring-boot:run > ../logs/billing-service.log 2>&1 &
sleep 15

echo "🚀 Starting API Gateway (last)..."
cd ../api-gateway && nohup mvn spring-boot:run > ../logs/api-gateway.log 2>&1 &
sleep 20

echo ""
echo "✅ All services started! Checking status..."
sleep 10

echo ""
echo "📊 Service Status Check:"
curl -s http://localhost:8761 > /dev/null && echo "✅ Service Registry (8761): UP" || echo "❌ Service Registry (8761): DOWN"
curl -s http://localhost:8083/actuator/health > /dev/null && echo "✅ Auth Service (8083): UP" || echo "❌ Auth Service (8083): DOWN"
curl -s http://localhost:8081/health > /dev/null && echo "✅ Pet Service (8081): UP" || echo "❌ Pet Service (8081): DOWN"
curl -s http://localhost:8082/health > /dev/null && echo "✅ Shelter Service (8082): UP" || echo "❌ Shelter Service (8082): DOWN"
curl -s http://localhost:8085/health > /dev/null && echo "✅ Adoption Service (8085): UP" || echo "❌ Adoption Service (8085): DOWN"
curl -s http://localhost:8084/health > /dev/null && echo "✅ Billing Service (8084): UP" || echo "❌ Billing Service (8084): DOWN"
curl -s http://localhost:8080/actuator/health > /dev/null && echo "✅ API Gateway (8080): UP" || echo "❌ API Gateway (8080): DOWN"

echo ""
echo "🌐 Access URLs:"
echo "   Eureka Dashboard: http://localhost:8761"
echo "   API Gateway: http://localhost:8080"
echo "   Frontend: http://localhost:1573"
echo ""
echo "🧪 Test API:"
echo "   curl http://localhost:8080/api/pets"
echo "   curl http://localhost:8080/api/shelters"