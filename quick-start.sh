#!/bin/bash

echo "🚀 Starting Pet Adoption Platform with Critical Fixes..."
echo "========================================================"

# Start services in order
echo "1. Starting Service Registry..."
cd service-registry && mvn spring-boot:run > ../logs/service-registry.log 2>&1 &
echo $! > ../logs/service-registry.pid
sleep 10

echo "2. Starting Auth Service..."
cd ../auth-service && mvn spring-boot:run > ../logs/auth-service.log 2>&1 &
echo $! > ../logs/auth-service.pid
sleep 8

echo "3. Starting Shelter Service..."
cd ../shelter-service && mvn spring-boot:run > ../logs/shelter-service.log 2>&1 &
echo $! > ../logs/shelter-service.pid
sleep 8

echo "4. Starting Pet Service..."
cd ../pet-service && mvn spring-boot:run > ../logs/pet-service.log 2>&1 &
echo $! > ../logs/pet-service.pid
sleep 8

echo "5. Starting Adoption Service..."
cd ../adoption-service && mvn spring-boot:run > ../logs/adoption-service.log 2>&1 &
echo $! > ../logs/adoption-service.pid
sleep 8

echo "6. Starting API Gateway..."
cd ../api-gateway && mvn spring-boot:run > ../logs/api-gateway.log 2>&1 &
echo $! > ../logs/api-gateway.pid
sleep 5

echo ""
echo "✅ All services started!"
echo "📊 Service Status:"
echo "   - Service Registry: http://localhost:8761"
echo "   - Auth Service: http://localhost:8081"
echo "   - Shelter Service: http://localhost:8084"
echo "   - Pet Service: http://localhost:8083"
echo "   - Adoption Service: http://localhost:8082"
echo "   - API Gateway: http://localhost:8080"
echo ""
echo "🔍 Check logs in the logs/ directory"
echo "🛑 To stop: bash run.sh stop"