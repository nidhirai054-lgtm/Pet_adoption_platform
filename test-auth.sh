#!/bin/bash

echo "🔐 Testing Pet Adoption Platform Authentication"
echo "=============================================="

# Test 1: Register a new user
echo "1. Testing user registration..."
REGISTER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test123",
    "email": "test@example.com",
    "role": "ADOPTER"
  }')

echo "Register Response: $REGISTER_RESPONSE"

# Extract token from response (assuming JSON format)
TOKEN=$(echo $REGISTER_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

if [ -n "$TOKEN" ]; then
  echo "✅ Registration successful! Token: ${TOKEN:0:20}..."
  
  # Test 2: Access protected endpoint with token
  echo ""
  echo "2. Testing protected endpoint access..."
  PETS_RESPONSE=$(curl -s -X GET http://localhost:8080/api/pets \
    -H "Authorization: Bearer $TOKEN")
  
  echo "Pets Response: $PETS_RESPONSE"
  
  # Test 3: Access without token (should fail)
  echo ""
  echo "3. Testing access without token (should fail)..."
  NO_TOKEN_RESPONSE=$(curl -s -X GET http://localhost:8080/api/pets)
  
  echo "No Token Response: $NO_TOKEN_RESPONSE"
  
else
  echo "❌ Registration failed!"
  
  # Try login with existing user
  echo ""
  echo "Trying login with default credentials..."
  LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{
      "username": "admin",
      "password": "admin123"
    }')
  
  echo "Login Response: $LOGIN_RESPONSE"
fi

echo ""
echo "🏁 Authentication test completed!"