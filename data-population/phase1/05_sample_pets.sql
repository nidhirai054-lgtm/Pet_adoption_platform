-- Phase 1: Sample Pets Data Population
-- 20 pets across 7 shelters using Indian dog breeds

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