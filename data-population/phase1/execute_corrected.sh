#!/bin/bash

# Phase 1 Data Population - Updated for actual database structure
echo "Starting Phase 1 Data Population with correct databases..."

DB_HOST="localhost"
DB_PORT="3306"
DB_USER="root"
DB_PASS="root123"

# Create Indian-specific tables in pet_pet_db (main database)
echo "Creating Indian-specific tables..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_pet_db << 'EOF'
-- Indian Pet Breeds Table
CREATE TABLE IF NOT EXISTS indian_pet_breeds (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    species ENUM('DOG', 'CAT', 'BIRD', 'OTHER') NOT NULL,
    breed_name VARCHAR(100) NOT NULL,
    origin_state VARCHAR(50) NOT NULL,
    characteristics TEXT,
    size_category ENUM('SMALL', 'MEDIUM', 'LARGE', 'EXTRA_LARGE') NOT NULL,
    temperament VARCHAR(200),
    care_requirements TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_breed_species (breed_name, species)
);

-- Indian Locations Table
CREATE TABLE IF NOT EXISTS indian_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    state_code VARCHAR(2) NOT NULL,
    state_name VARCHAR(50) NOT NULL,
    city_name VARCHAR(100) NOT NULL,
    district VARCHAR(100),
    pin_code VARCHAR(6),
    region ENUM('NORTHERN', 'SOUTHERN', 'EASTERN', 'WESTERN', 'CENTRAL', 'NORTHEASTERN') NOT NULL,
    is_metro BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_state_city (state_code, city_name),
    INDEX idx_pin_code (pin_code)
);

-- PFA Compliance Table
CREATE TABLE IF NOT EXISTS pfa_compliance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    requirement_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    mandatory BOOLEAN DEFAULT TRUE,
    penalty_amount DECIMAL(10,2),
    compliance_deadline DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
EOF

echo "✓ Tables created successfully"

# Populate Indian dog breeds
echo "Populating Indian dog breeds..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_pet_db << 'EOF'
INSERT INTO indian_pet_breeds (id, species, breed_name, origin_state, characteristics, size_category, temperament, care_requirements, created_at) VALUES
(1, 'DOG', 'Indian Pariah Dog', 'PAN_INDIA', 'Hardy, intelligent, loyal, excellent guard dog', 'MEDIUM', 'Alert, Friendly, Independent', 'Low maintenance, regular exercise, basic grooming', NOW()),
(2, 'DOG', 'Rajapalayam', 'TAMIL_NADU', 'White coat, pink nose, loyal, excellent hunter', 'LARGE', 'Loyal, Protective, Calm', 'Regular exercise, weekly grooming, socialization', NOW()),
(3, 'DOG', 'Chippiparai', 'TAMIL_NADU', 'Sighthound, lean build, excellent runner', 'MEDIUM', 'Gentle, Loyal, Active', 'High exercise needs, minimal grooming', NOW()),
(4, 'DOG', 'Kombai', 'TAMIL_NADU', 'Bear-like face, strong build, excellent guard dog', 'MEDIUM', 'Brave, Loyal, Territorial', 'Regular exercise, firm training, moderate grooming', NOW()),
(5, 'DOG', 'Mudhol Hound', 'KARNATAKA', 'Caravan hound, elegant build, excellent sight', 'LARGE', 'Gentle, Loyal, Alert', 'High exercise, minimal grooming, space needed', NOW()),
(6, 'DOG', 'Rampur Greyhound', 'UTTAR_PRADESH', 'Powerful sighthound, excellent hunter', 'LARGE', 'Calm, Loyal, Independent', 'High exercise, weekly grooming, experienced owner', NOW()),
(7, 'DOG', 'Kanni', 'TAMIL_NADU', 'Black and tan, sighthound, rare breed', 'MEDIUM', 'Gentle, Shy, Loyal', 'Moderate exercise, minimal grooming, patient training', NOW()),
(8, 'DOG', 'Bakharwal Dog', 'JAMMU_KASHMIR', 'Thick coat, mountain breed, livestock guardian', 'LARGE', 'Protective, Independent, Hardy', 'Regular grooming, space needed, cold climate suitable', NOW()),
(9, 'DOG', 'Gaddi Kutta', 'HIMACHAL_PRADESH', 'Mastiff type, thick coat, mountain guardian', 'LARGE', 'Protective, Loyal, Strong', 'Regular grooming, space needed, experienced owner', NOW()),
(10, 'DOG', 'Bully Kutta', 'PUNJAB', 'Large mastiff, powerful build, guard dog', 'EXTRA_LARGE', 'Protective, Dominant, Loyal', 'Experienced owner, regular exercise, firm training', NOW());
EOF

echo "✓ Indian dog breeds populated (10 breeds)"

# Populate Indian locations
echo "Populating Indian locations..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_pet_db << 'EOF'
INSERT INTO indian_locations (id, state_code, state_name, city_name, district, pin_code, region, is_metro, created_at) VALUES
(1, 'MH', 'Maharashtra', 'Mumbai', 'Mumbai Suburban', '400001', 'WESTERN', true, NOW()),
(2, 'MH', 'Maharashtra', 'Pune', 'Pune', '411001', 'WESTERN', true, NOW()),
(3, 'DL', 'Delhi', 'New Delhi', 'Central Delhi', '110001', 'NORTHERN', true, NOW()),
(4, 'KA', 'Karnataka', 'Bangalore', 'Bangalore Urban', '560001', 'SOUTHERN', true, NOW()),
(5, 'TN', 'Tamil Nadu', 'Chennai', 'Chennai', '600001', 'SOUTHERN', true, NOW()),
(6, 'WB', 'West Bengal', 'Kolkata', 'Kolkata', '700001', 'EASTERN', true, NOW()),
(7, 'TS', 'Telangana', 'Hyderabad', 'Hyderabad', '500001', 'SOUTHERN', true, NOW()),
(8, 'GJ', 'Gujarat', 'Ahmedabad', 'Ahmedabad', '380001', 'WESTERN', false, NOW()),
(9, 'RJ', 'Rajasthan', 'Jaipur', 'Jaipur', '302001', 'NORTHERN', false, NOW()),
(10, 'UP', 'Uttar Pradesh', 'Lucknow', 'Lucknow', '226001', 'NORTHERN', false, NOW());
EOF

echo "✓ Indian locations populated (10 cities)"

# Populate PFA compliance
echo "Populating PFA compliance requirements..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_pet_db << 'EOF'
INSERT INTO pfa_compliance (id, requirement_type, description, mandatory, penalty_amount, compliance_deadline, created_at) VALUES
(1, 'SHELTER_REGISTRATION', 'All animal shelters must register with local Animal Welfare Board', true, 50000, '2024-12-31', NOW()),
(2, 'VETERINARY_CARE', 'Mandatory veterinary checkup within 48 hours of animal intake', true, 25000, NULL, NOW()),
(3, 'VACCINATION_RECORD', 'Complete vaccination records must be maintained for all animals', true, 15000, NULL, NOW()),
(4, 'ADOPTION_DOCUMENTATION', 'Proper adoption agreements and follow-up documentation required', true, 20000, NULL, NOW()),
(5, 'FACILITY_STANDARDS', 'Shelter facilities must meet minimum space and hygiene standards', true, 75000, '2024-06-30', NOW()),
(6, 'STAFF_TRAINING', 'Staff must complete animal welfare training certification', false, 10000, '2024-09-30', NOW()),
(7, 'MEDICAL_RECORDS', 'Digital medical records system for tracking animal health', true, 30000, NULL, NOW()),
(8, 'STERILIZATION_PROGRAM', 'Mandatory sterilization before adoption for animals above 6 months', true, 40000, NULL, NOW());
EOF

echo "✓ PFA compliance requirements populated (8 requirements)"

# Populate shelters in shelter database
echo "Populating Indian animal shelters..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_shelter_db << 'EOF'
INSERT INTO shelters (id, name, address, city, phone, email, description, status) VALUES
(1, 'Mumbai Animal Welfare Society', 'Andheri East, Mumbai', 'Mumbai', '+91-9876543210', 'info@maws.org', 'Leading animal welfare organization in Mumbai serving stray animals since 1995', 'ACTIVE'),
(2, 'Delhi Animal Care Trust', 'Lajpat Nagar, New Delhi', 'Delhi', '+91-9876543211', 'contact@dact.org', 'Comprehensive animal care facility with veterinary services and adoption programs', 'ACTIVE'),
(3, 'Bangalore Pet Rescue Center', 'Whitefield, Bangalore', 'Bangalore', '+91-9876543212', 'rescue@bprc.org', 'Modern facility focusing on pet rescue, rehabilitation and responsible adoption', 'ACTIVE'),
(4, 'Chennai Stray Animal Foundation', 'Adyar, Chennai', 'Chennai', '+91-9876543213', 'help@csaf.org', 'Non-profit organization dedicated to street animal welfare and community education', 'ACTIVE'),
(5, 'Pune Animal Sanctuary', 'Kothrud, Pune', 'Pune', '+91-9876543214', 'sanctuary@pas.org', 'Large capacity shelter with focus on medical care and behavioral rehabilitation', 'ACTIVE'),
(6, 'Kolkata Animal Aid Society', 'Salt Lake, Kolkata', 'Kolkata', '+91-9876543215', 'aid@kaas.org', 'Established shelter providing emergency care and long-term rehabilitation services', 'ACTIVE'),
(7, 'Hyderabad Pet Haven', 'Gachibowli, Hyderabad', 'Hyderabad', '+91-9876543216', 'haven@hph.org', 'Technology-enabled shelter with online adoption platform and community outreach', 'ACTIVE');
EOF

echo "✓ Indian animal shelters populated (7 shelters)"

# Populate sample pets
echo "Populating sample pets with Indian breeds..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS pet_pet_db << 'EOF'
INSERT INTO pets (id, name, species, breed, age, description, status, shelter_id) VALUES
-- Mumbai Animal Welfare Society (ID: 1)
(1, 'Raja', 'DOG', 'Indian Pariah Dog', 3, 'Friendly and intelligent street rescue, great with children', 'AVAILABLE', 1),
(2, 'Priya', 'DOG', 'Rajapalayam', 2, 'Beautiful white coat, loyal companion, needs experienced owner', 'AVAILABLE', 1),
(3, 'Moti', 'DOG', 'Indian Pariah Dog', 5, 'Senior dog, calm temperament, perfect for quiet homes', 'AVAILABLE', 1),

-- Delhi Animal Care Trust (ID: 2)
(4, 'Simba', 'DOG', 'Chippiparai', 1, 'Young energetic sighthound, loves running and playing', 'AVAILABLE', 2),
(5, 'Kala', 'DOG', 'Kombai', 4, 'Strong guardian dog, protective but gentle with family', 'AVAILABLE', 2),
(6, 'Buddy', 'DOG', 'Indian Pariah Dog', 2, 'Rescued puppy, fully vaccinated and ready for adoption', 'AVAILABLE', 2),

-- Bangalore Pet Rescue Center (ID: 3)
(7, 'Arjun', 'DOG', 'Mudhol Hound', 3, 'Elegant sighthound, needs space to run and exercise', 'AVAILABLE', 3),
(8, 'Lakshmi', 'DOG', 'Kanni', 2, 'Rare breed, gentle nature, needs patient and loving family', 'AVAILABLE', 3),
(9, 'Tiger', 'DOG', 'Indian Pariah Dog', 1, 'Playful puppy, great with other dogs and children', 'AVAILABLE', 3),

-- Chennai Stray Animal Foundation (ID: 4)
(10, 'Ravi', 'DOG', 'Chippiparai', 4, 'Mature sighthound, calm and well-trained', 'AVAILABLE', 4),
(11, 'Meera', 'DOG', 'Rajapalayam', 3, 'Loyal female, excellent guard dog qualities', 'AVAILABLE', 4),
(12, 'Chotu', 'DOG', 'Indian Pariah Dog', 6, 'Senior rescue, very gentle and house-trained', 'AVAILABLE', 4),

-- Pune Animal Sanctuary (ID: 5)
(13, 'Vikram', 'DOG', 'Rampur Greyhound', 2, 'Powerful sighthound, needs experienced handler', 'UNDER_TREATMENT', 5),
(14, 'Sita', 'DOG', 'Bakharwal Dog', 3, 'Mountain breed, thick coat, great for cooler climates', 'AVAILABLE', 5),
(15, 'Rocky', 'DOG', 'Indian Pariah Dog', 2, 'Active and friendly, loves outdoor activities', 'AVAILABLE', 5),

-- Kolkata Animal Aid Society (ID: 6)
(16, 'Babu', 'DOG', 'Gaddi Kutta', 4, 'Large mountain dog, protective and loyal', 'AVAILABLE', 6),
(17, 'Rani', 'DOG', 'Kanni', 1, 'Young female, shy but very loving once comfortable', 'AVAILABLE', 6),
(18, 'Hero', 'DOG', 'Indian Pariah Dog', 3, 'Street smart rescue, excellent watchdog', 'AVAILABLE', 6),

-- Hyderabad Pet Haven (ID: 7)
(19, 'Sheru', 'DOG', 'Bully Kutta', 5, 'Large mastiff, needs experienced owner and space', 'AVAILABLE', 7),
(20, 'Ganga', 'DOG', 'Kombai', 2, 'Young female, protective instincts, good with training', 'AVAILABLE', 7);
EOF

echo "✓ Sample pets populated (20 pets with Indian breeds)"

echo ""
echo "🎉 Phase 1 Data Population Completed Successfully!"
echo ""
echo "Summary:"
echo "- 10 Indian dog breeds populated"
echo "- 7 animal shelters across major cities"
echo "- 10 geographic locations (major metros)"
echo "- 8 PFA compliance requirements"
echo "- 20 sample pets ready for adoption"