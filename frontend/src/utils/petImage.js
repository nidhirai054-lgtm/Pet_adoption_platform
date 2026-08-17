// Maps species/breed to working pet image URLs using The Dog API and The Cat API
// These are free, no API key needed for basic usage

const DOG_IMAGES = [
  'https://images.dog.ceo/breeds/labrador/n02099712_3853.jpg',
  'https://images.dog.ceo/breeds/golden/n02099601_3004.jpg',
  'https://images.dog.ceo/breeds/husky/n02110185_10047.jpg',
  'https://images.dog.ceo/breeds/poodle-standard/n02113799_2280.jpg',
  'https://images.dog.ceo/breeds/beagle/n02088364_11136.jpg',
  'https://images.dog.ceo/breeds/bulldog-french/n02108915_618.jpg',
  'https://images.dog.ceo/breeds/germanshepherd/n02106662_9494.jpg',
  'https://images.dog.ceo/breeds/shihtzu/n02086240_4417.jpg',
  'https://images.dog.ceo/breeds/boxer/n02108089_1.jpg',
  'https://images.dog.ceo/breeds/dachshund/dachshund-1.jpg',
]

const CAT_IMAGES = [
  'https://cdn2.thecatapi.com/images/MTY3ODIyMQ.jpg',
  'https://cdn2.thecatapi.com/images/a3q.jpg',
  'https://cdn2.thecatapi.com/images/MTk2NTY4OA.jpg',
  'https://cdn2.thecatapi.com/images/MTYwNjA2Mg.jpg',
  'https://cdn2.thecatapi.com/images/dbg.jpg',
  'https://cdn2.thecatapi.com/images/MTk4NzY5Mg.jpg',
  'https://cdn2.thecatapi.com/images/MjA1NTY3OA.jpg',
  'https://cdn2.thecatapi.com/images/bi6.jpg',
]

const BIRD_IMAGES = [
  'https://upload.wikimedia.org/wikipedia/commons/thumb/1/19/Budgerigar_male_Melopsittacus_undulatus.jpg/320px-Budgerigar_male_Melopsittacus_undulatus.jpg',
  'https://upload.wikimedia.org/wikipedia/commons/thumb/4/45/A_small_cup_of_coffee.JPG/320px-A_small_cup_of_coffee.JPG',
  'https://upload.wikimedia.org/wikipedia/commons/thumb/7/7e/Cockatiel_-_Nymphicus_hollandicus.jpg/320px-Cockatiel_-_Nymphicus_hollandicus.jpg',
]

const RABBIT_IMAGES = [
  'https://upload.wikimedia.org/wikipedia/commons/thumb/1/1f/Oryctolagus_cuniculus_Rcdo.jpg/320px-Oryctolagus_cuniculus_Rcdo.jpg',
  'https://upload.wikimedia.org/wikipedia/commons/thumb/3/3f/Bicolor_cat.jpg/320px-Bicolor_cat.jpg',
]

const OTHER_IMAGES = [
  'https://images.dog.ceo/breeds/mix/n02085620_7.jpg',
  'https://images.dog.ceo/breeds/mix/n02085620_3.jpg',
]

export function getPetImageUrl(pet) {
  // If pet has a custom imageUrl, use it
  if (pet?.imageUrl && pet.imageUrl.trim() !== '') return pet.imageUrl

  const species = pet?.species?.toLowerCase() || ''
  const seed = (pet?.id || 1) - 1

  if (species === 'dog') return DOG_IMAGES[seed % DOG_IMAGES.length]
  if (species === 'cat') return CAT_IMAGES[seed % CAT_IMAGES.length]
  if (species === 'bird') return BIRD_IMAGES[seed % BIRD_IMAGES.length]
  if (species === 'rabbit') return RABBIT_IMAGES[seed % RABBIT_IMAGES.length]
  return OTHER_IMAGES[seed % OTHER_IMAGES.length]
}
