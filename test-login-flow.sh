#!/bin/bash

echo "🔍 Testing Login Flow..."
echo "========================"

# Test login
echo "1. Testing login..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser123","password":"password123"}')

echo "Login Response: $LOGIN_RESPONSE"

# Extract token
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -n "$TOKEN" ]; then
  echo "✅ Login successful! Token: ${TOKEN:0:30}..."
  
  # Test immediate API call
  echo ""
  echo "2. Testing immediate API call..."
  API_RESPONSE=$(curl -s -X GET http://localhost:8080/api/pets \
    -H "Authorization: Bearer $TOKEN")
  
  echo "API Response: $API_RESPONSE"
  
  # Test token validation
  echo ""
  echo "3. Testing token validation..."
  curl -s -X GET http://localhost:8080/api/pets \
    -H "Authorization: Bearer $TOKEN" \
    -w "HTTP Status: %{http_code}\n"
    
else
  echo "❌ Login failed!"
fi