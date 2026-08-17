# Phase 1 Data Population Strategy

## Overview
Phase 1 establishes the foundation data for the Indian pet adoption platform with focus on Indian dog breeds, major city shelters, and regulatory compliance.

## Data Sets Included

### 1. Indian Dog Breeds (10 breeds)
- **Indian Pariah Dog** - Pan-India native breed
- **Rajapalayam** - Tamil Nadu royal hound
- **Chippiparai** - Tamil Nadu sighthound
- **Kombai** - Tamil Nadu guard dog
- **Mudhol Hound** - Karnataka caravan hound
- **Rampur Greyhound** - Uttar Pradesh hunting dog
- **Kanni** - Tamil Nadu rare sighthound
- **Bakharwal Dog** - Jammu & Kashmir mountain breed
- **Gaddi Kutta** - Himachal Pradesh mastiff
- **Bully Kutta** - Punjab large mastiff

### 2. Animal Shelters (7 major cities)
- Mumbai Animal Welfare Society
- Delhi Animal Care Trust
- Bangalore Pet Rescue Center
- Chennai Stray Animal Foundation
- Pune Animal Sanctuary
- Kolkata Animal Aid Society
- Hyderabad Pet Haven

### 3. Geographic Coverage
- 10 major Indian cities across 5 regions
- Metro and non-metro classification
- State codes and PIN code mapping

### 4. PFA Compliance Framework
- 8 key compliance requirements
- Mandatory vs optional regulations
- Penalty structure for violations

### 5. Sample Pet Data
- 20 pets distributed across 7 shelters
- Mix of Indian breeds and ages
- Various adoption statuses

## Execution Instructions

### Prerequisites
- MySQL server running on localhost:3306
- Database 'pet_adoption' exists
- User 'root' with password 'root123'
- Existing shelter and pet tables from microservices

### Step 1: Create Tables
```bash
cd data-population/phase1
mysql -uroot -proot123 pet_adoption < 00_create_tables.sql
```

### Step 2: Execute Data Population
```bash
chmod +x execute_phase1.sh
./execute_phase1.sh
```

### Step 3: Verify Data
```sql
-- Check breed data
SELECT COUNT(*) as breed_count FROM indian_pet_breeds;

-- Check shelter data
SELECT COUNT(*) as shelter_count FROM shelters;

-- Check pet data
SELECT COUNT(*) as pet_count FROM pets;

-- Verify breed distribution
SELECT breed, COUNT(*) as count FROM pets GROUP BY breed;
```

## Data Validation Queries

```sql
-- Indian breeds with characteristics
SELECT breed_name, origin_state, size_category, temperament 
FROM indian_pet_breeds 
ORDER BY origin_state, breed_name;

-- Shelters by city
SELECT name, city, status 
FROM shelters 
ORDER BY city;

-- Pets by shelter
SELECT s.name as shelter_name, COUNT(p.id) as pet_count
FROM shelters s 
LEFT JOIN pets p ON s.id = p.shelter_id 
GROUP BY s.id, s.name;

-- PFA compliance requirements
SELECT requirement_type, mandatory, penalty_amount 
FROM pfa_compliance 
ORDER BY mandatory DESC, penalty_amount DESC;
```

## Integration Points

### API Endpoints to Test
- `GET /api/pets` - Should return 20 pets
- `GET /api/shelters` - Should return 7 shelters
- `GET /api/pets/breed/{breed}` - Filter by Indian breeds
- `GET /api/shelters/city/{city}` - Filter by major cities

### Frontend Verification
- Pet listing page shows Indian breed names
- Shelter directory displays all 7 locations
- Search filters work with Indian breed names
- Geographic filters show Indian cities

## Next Phase Preparation

Phase 1 data provides foundation for:
- **Phase 2**: NGO partnership integration
- **Phase 3**: Razorpay payment gateway
- **Phase 4**: Cultural features and campaigns

## Troubleshooting

### Common Issues
1. **MySQL Connection Failed**
   - Verify MySQL service is running
   - Check credentials in execute_phase1.sh
   - Ensure pet_adoption database exists

2. **Table Already Exists Errors**
   - Normal if tables exist from microservices
   - Script uses IF NOT EXISTS for safety

3. **Foreign Key Constraints**
   - Ensure shelter IDs 1-7 exist before inserting pets
   - Run shelter data before pet data

### Data Cleanup (if needed)
```sql
-- Remove Phase 1 data
DELETE FROM pets WHERE shelter_id BETWEEN 1 AND 7;
DELETE FROM shelters WHERE id BETWEEN 1 AND 7;
DELETE FROM indian_pet_breeds;
DELETE FROM indian_locations;
DELETE FROM pfa_compliance;
```

## Success Metrics
- ✅ 10 Indian dog breeds populated
- ✅ 7 shelters across major cities
- ✅ 20 sample pets ready for adoption
- ✅ PFA compliance framework established
- ✅ Geographic data for 10 major cities
- ✅ API endpoints return Indian context data