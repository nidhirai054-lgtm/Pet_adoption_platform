import api from './axiosInstance'

export const getAllPets = () => api.get('/pets')
export const getPetById = id => api.get(`/pets/${id}`)
export const createPet = data => api.post('/pets', data)
export const updatePet = (id, data) => api.put(`/pets/${id}`, data)
export const deletePet = id => api.delete(`/pets/${id}`)
export const addHealthRecord = (id, data) => api.post(`/pets/${id}/health-records`, data)
export const getHealthRecords = id => api.get(`/pets/${id}/health-records`)
export const addVaccination = (id, data) => api.post(`/pets/${id}/vaccinations`, data)
export const getVaccinations = id => api.get(`/pets/${id}/vaccinations`)
