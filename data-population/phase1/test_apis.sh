#!/bin/bash

# Phase 1 API Verification Script
# Tests microservice endpoints with Phase 1 data

echo "🌐 Phase 1 API Verification"
echo "========================="

API_GATEWAY="http://localhost:8080/api"

# Function to test API endpoint
test_api() {
    local endpoint=$1
    local description=$2
    
    echo ""
    echo "🔗 Testing: $description"
    echo "Endpoint: $endpoint"
    
    response=$(curl -s -w "\n%{http_code}" "$endpoint")
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" = "200" ]; then
        echo "✅ Success (HTTP $http_code)"
        # Count items in JSON array if response is array
        if [[ $body == \[* ]]; then
            count=$(echo "$body" | jq '. | length' 2>/dev/null || echo "N/A")
            echo "📊 Items returned: $count"
        fi
    else
        echo "❌ Failed (HTTP $http_code)"
        echo "Response: $body"
    fi
}

# Test pet service endpoints
test_api "$API_GATEWAY/pets" "All Pets"
test_api "$API_GATEWAY/pets/1" "Pet by ID"

# Test shelter service endpoints  
test_api "$API_GATEWAY/shelters" "All Shelters"
test_api "$API_GATEWAY/shelters/1" "Shelter by ID"

# Test specific Indian breeds (if breed filtering is implemented)
echo ""
echo "🐕 Testing Indian Breed Searches"
echo "Note: These may return empty if breed filtering not implemented yet"

test_api "$API_GATEWAY/pets?breed=Indian%20Pariah%20Dog" "Indian Pariah Dogs"
test_api "$API_GATEWAY/pets?breed=Rajapalayam" "Rajapalayam Dogs"

# Test city-based shelter search (if implemented)
echo ""
echo "🏢 Testing City-based Shelter Search"
test_api "$API_GATEWAY/shelters?city=Mumbai" "Mumbai Shelters"
test_api "$API_GATEWAY/shelters?city=Delhi" "Delhi Shelters"

echo ""
echo "📋 API Verification Summary"
echo "========================="
echo "✅ Basic CRUD operations should work"
echo "✅ 20 pets should be available across 7 shelters"
echo "✅ Indian dog breeds should appear in pet listings"
echo "✅ Major Indian cities should have shelter presence"
echo ""
echo "🔧 Next Steps:"
echo "1. Implement breed-based filtering if not available"
echo "2. Add city-based shelter search functionality"
echo "3. Create Indian breed information endpoints"
echo "4. Add PFA compliance status to shelter details"