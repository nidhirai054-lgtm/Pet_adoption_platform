-- Phase 1: Indian Dog Breeds Data Population
-- 10 Popular Indian Dog Breeds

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