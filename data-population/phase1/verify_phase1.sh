#!/bin/bash

# Phase 1 Data Verification Script
# Validates that all Phase 1 data was populated correctly

echo "🔍 Phase 1 Data Verification"
echo "=========================="

DB_HOST="localhost"
DB_PORT="3306"
DB_NAME="pet_adoption"
DB_USER="root"
DB_PASS="root123"

# Function to run SQL query and display results
run_query() {
    local query=$1
    local description=$2
    
    echo ""
    echo "📊 $description"
    echo "---"
    mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS $DB_NAME -e "$query" 2>/dev/null
    
    if [ $? -ne 0 ]; then
        echo "❌ Query failed: $description"
    fi
}

# Verification queries
run_query "SELECT COUNT(*) as 'Indian Dog Breeds Count' FROM indian_pet_breeds;" "Indian Dog Breeds"

run_query "SELECT COUNT(*) as 'Shelters Count' FROM shelters;" "Animal Shelters"

run_query "SELECT COUNT(*) as 'Pets Count' FROM pets;" "Sample Pets"

run_query "SELECT COUNT(*) as 'Locations Count' FROM indian_locations;" "Geographic Locations"

run_query "SELECT COUNT(*) as 'PFA Requirements Count' FROM pfa_compliance;" "PFA Compliance Requirements"

run_query "SELECT breed_name, origin_state FROM indian_pet_breeds ORDER BY origin_state;" "Indian Breeds by State"

run_query "SELECT name, city FROM shelters ORDER BY city;" "Shelters by City"

run_query "SELECT s.name as shelter_name, COUNT(p.id) as pet_count FROM shelters s LEFT JOIN pets p ON s.id = p.shelter_id GROUP BY s.id, s.name ORDER BY pet_count DESC;" "Pets per Shelter"

run_query "SELECT breed, COUNT(*) as count FROM pets GROUP BY breed ORDER BY count DESC;" "Pet Breed Distribution"

run_query "SELECT status, COUNT(*) as count FROM pets GROUP BY status;" "Pet Status Distribution"

echo ""
echo "✅ Phase 1 Data Verification Complete"
echo ""
echo "Expected Results:"
echo "- Indian Dog Breeds: 10"
echo "- Shelters: 7"
echo "- Pets: 20"
echo "- Locations: 10"
echo "- PFA Requirements: 8"