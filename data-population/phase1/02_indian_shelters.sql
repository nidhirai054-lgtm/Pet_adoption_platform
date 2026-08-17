-- Phase 1: Indian Animal Shelters Data Population
-- 7 Major Shelters across India

INSERT INTO shelters (id, name, address, city, phone, email, description, status) VALUES
(1, 'Mumbai Animal Welfare Society', 'Andheri East, Mumbai', 'Mumbai', '+91-9876543210', 'info@maws.org', 'Leading animal welfare organization in Mumbai serving stray animals since 1995', 'ACTIVE'),
(2, 'Delhi Animal Care Trust', 'Lajpat Nagar, New Delhi', 'Delhi', '+91-9876543211', 'contact@dact.org', 'Comprehensive animal care facility with veterinary services and adoption programs', 'ACTIVE'),
(3, 'Bangalore Pet Rescue Center', 'Whitefield, Bangalore', 'Bangalore', '+91-9876543212', 'rescue@bprc.org', 'Modern facility focusing on pet rescue, rehabilitation and responsible adoption', 'ACTIVE'),
(4, 'Chennai Stray Animal Foundation', 'Adyar, Chennai', 'Chennai', '+91-9876543213', 'help@csaf.org', 'Non-profit organization dedicated to street animal welfare and community education', 'ACTIVE'),
(5, 'Pune Animal Sanctuary', 'Kothrud, Pune', 'Pune', '+91-9876543214', 'sanctuary@pas.org', 'Large capacity shelter with focus on medical care and behavioral rehabilitation', 'ACTIVE'),
(6, 'Kolkata Animal Aid Society', 'Salt Lake, Kolkata', 'Kolkata', '+91-9876543215', 'aid@kaas.org', 'Established shelter providing emergency care and long-term rehabilitation services', 'ACTIVE'),
(7, 'Hyderabad Pet Haven', 'Gachibowli, Hyderabad', 'Hyderabad', '+91-9876543216', 'haven@hph.org', 'Technology-enabled shelter with online adoption platform and community outreach', 'ACTIVE');