#!/bin/bash

# Phase 1 Data Population Execution Script
# Populates Indian pet adoption platform with foundation data

echo "Starting Phase 1 Data Population..."

# Database connection parameters
DB_HOST="localhost"
DB_PORT="3306"
DB_NAME="pet_adoption"
DB_USER="root"
DB_PASS="root123"

# Function to execute SQL file
execute_sql() {
    local sql_file=$1
    local description=$2
    
    echo "Executing: $description"
    mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS $DB_NAME < "$sql_file"
    
    if [ $? -eq 0 ]; then
        echo "✓ Successfully executed: $sql_file"
    else
        echo "✗ Failed to execute: $sql_file"
        exit 1
    fi
}

# Create tables if they don't exist (assuming they're already created by services)
echo "Checking database connection..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS -e "USE $DB_NAME; SELECT 1;" > /dev/null 2>&1

if [ $? -ne 0 ]; then
    echo "✗ Database connection failed. Please ensure MySQL is running and credentials are correct."
    exit 1
fi

echo "✓ Database connection successful"

# Execute SQL files in order
execute_sql "01_indian_dog_breeds.sql" "Indian Dog Breeds (10 breeds)"
execute_sql "02_indian_shelters.sql" "Indian Animal Shelters (7 shelters)"
execute_sql "03_indian_locations.sql" "Indian Geographic Locations (10 major cities)"
execute_sql "04_pfa_compliance.sql" "PFA Compliance Requirements (8 requirements)"
execute_sql "05_sample_pets.sql" "Sample Pets Data (20 pets)"

echo ""
echo "🎉 Phase 1 Data Population Completed Successfully!"
echo ""
echo "Summary:"
echo "- 10 Indian dog breeds populated"
echo "- 7 animal shelters across major cities"
echo "- 10 geographic locations (major metros)"
echo "- 8 PFA compliance requirements"
echo "- 20 sample pets ready for adoption"
echo ""
echo "Next Steps:"
echo "1. Verify data through application APIs"
echo "2. Test shelter and pet listing functionality"
echo "3. Proceed with Phase 2 (NGO partnerships)"