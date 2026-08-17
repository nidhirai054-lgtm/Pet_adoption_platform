-- Phase 1: PFA Compliance Requirements Data Population
-- Prevention of Cruelty to Animals Act compliance

INSERT INTO pfa_compliance (id, requirement_type, description, mandatory, penalty_amount, compliance_deadline, created_at) VALUES
(1, 'SHELTER_REGISTRATION', 'All animal shelters must register with local Animal Welfare Board', true, 50000, '2024-12-31', NOW()),
(2, 'VETERINARY_CARE', 'Mandatory veterinary checkup within 48 hours of animal intake', true, 25000, NULL, NOW()),
(3, 'VACCINATION_RECORD', 'Complete vaccination records must be maintained for all animals', true, 15000, NULL, NOW()),
(4, 'ADOPTION_DOCUMENTATION', 'Proper adoption agreements and follow-up documentation required', true, 20000, NULL, NOW()),
(5, 'FACILITY_STANDARDS', 'Shelter facilities must meet minimum space and hygiene standards', true, 75000, '2024-06-30', NOW()),
(6, 'STAFF_TRAINING', 'Staff must complete animal welfare training certification', false, 10000, '2024-09-30', NOW()),
(7, 'MEDICAL_RECORDS', 'Digital medical records system for tracking animal health', true, 30000, NULL, NOW()),
(8, 'STERILIZATION_PROGRAM', 'Mandatory sterilization before adoption for animals above 6 months', true, 40000, NULL, NOW());