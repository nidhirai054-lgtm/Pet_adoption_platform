-- Phase 1: Create Indian-specific tables for pet adoption platform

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

-- Partner NGOs Table (for future phases)
CREATE TABLE IF NOT EXISTS partner_ngos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ngo_name VARCHAR(200) NOT NULL,
    registration_number VARCHAR(50) UNIQUE,
    contact_person VARCHAR(100),
    phone VARCHAR(15),
    email VARCHAR(100),
    address TEXT,
    city VARCHAR(100),
    state_code VARCHAR(2),
    specialization ENUM('RESCUE', 'MEDICAL', 'REHABILITATION', 'ADOPTION', 'EDUCATION') NOT NULL,
    partnership_status ENUM('ACTIVE', 'PENDING', 'INACTIVE') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Adoption Payments Table (for Razorpay integration)
CREATE TABLE IF NOT EXISTS adoption_payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    adoption_id BIGINT NOT NULL,
    payment_id VARCHAR(100) UNIQUE,
    razorpay_payment_id VARCHAR(100),
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'INR',
    status ENUM('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED') DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Cultural Preferences Table
CREATE TABLE IF NOT EXISTS cultural_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    region VARCHAR(50) NOT NULL,
    festival_name VARCHAR(100),
    preferred_pet_types JSON,
    seasonal_trends TEXT,
    cultural_considerations TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);