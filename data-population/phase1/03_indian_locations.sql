-- Phase 1: Indian Geographic Locations Data Population
-- Major States and Cities

INSERT INTO indian_locations (id, state_code, state_name, city_name, district, pin_code, region, is_metro, created_at) VALUES
-- Maharashtra
(1, 'MH', 'Maharashtra', 'Mumbai', 'Mumbai Suburban', '400001', 'WESTERN', true, NOW()),
(2, 'MH', 'Maharashtra', 'Pune', 'Pune', '411001', 'WESTERN', true, NOW()),
-- Delhi
(3, 'DL', 'Delhi', 'New Delhi', 'Central Delhi', '110001', 'NORTHERN', true, NOW()),
-- Karnataka
(4, 'KA', 'Karnataka', 'Bangalore', 'Bangalore Urban', '560001', 'SOUTHERN', true, NOW()),
-- Tamil Nadu
(5, 'TN', 'Tamil Nadu', 'Chennai', 'Chennai', '600001', 'SOUTHERN', true, NOW()),
-- West Bengal
(6, 'WB', 'West Bengal', 'Kolkata', 'Kolkata', '700001', 'EASTERN', true, NOW()),
-- Telangana
(7, 'TS', 'Telangana', 'Hyderabad', 'Hyderabad', '500001', 'SOUTHERN', true, NOW()),
-- Gujarat
(8, 'GJ', 'Gujarat', 'Ahmedabad', 'Ahmedabad', '380001', 'WESTERN', false, NOW()),
-- Rajasthan
(9, 'RJ', 'Rajasthan', 'Jaipur', 'Jaipur', '302001', 'NORTHERN', false, NOW()),
-- Uttar Pradesh
(10, 'UP', 'Uttar Pradesh', 'Lucknow', 'Lucknow', '226001', 'NORTHERN', false, NOW());